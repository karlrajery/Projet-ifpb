<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.sql.*, java.time.LocalDate, java.time.format.DateTimeParseException, main.java.batiment.*, main.java.connexion.Connexion" %>
<%
    String action = request.getParameter("action");
    String debut = request.getParameter("debut");
    String fin = request.getParameter("fin");

    if (debut == null || debut.isEmpty()) {
        out.print("Date debut obligatoire");
        return;
    }

    LocalDate ldd;
    LocalDate ldf;
    try {
        ldd = LocalDate.parse(debut);
        if (fin == null || fin.isEmpty()) {
            ldf = ldd.plusMonths(3);
        } else {
            ldf = LocalDate.parse(fin);
        }
    } catch (DateTimeParseException e) {
        out.print("Date invalide");
        return;
    }

    if (ldf.isBefore(ldd)) {
        out.print("La date fin doit etre apres la date debut");
        return;
    }

    java.sql.Date dateDebut = java.sql.Date.valueOf(ldd);
    java.sql.Date dateFin = java.sql.Date.valueOf(ldf);

    String sqlCalculer = "insert into imposition(id_imposition, id_batiment, impot, debut, fin) "
    + "values ('IMP' || seq_imposition.nextval, ?, ?, ?, ?)";

    Batiment[] batiments;
    try (Connection conn = Connexion.getConnection()) {
        batiments = Batiment.getAllBatiments(conn, dateDebut);

        if ("calculer".equals(action)) {
            conn.setAutoCommit(false);
            try (PreparedStatement ps = conn.prepareStatement(sqlCalculer)) {
                for (Batiment bat : batiments) {
                    ps.setString(1, bat.getId());
                    ps.setDouble(2, bat.calculerImpot());
                    ps.setDate(3, dateDebut);
                    ps.setDate(4, dateFin);
                    ps.addBatch();
                }
                ps.executeBatch();
                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        }
    }
%>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <title>Impôts</title>
    <link rel="stylesheet" href="bootstrap/css/bootstrap.min.css">
</head>
<body class="bg-light">
    <div class="container mt-5">
        <h5 class="mb-3">Période du <%= ldd %> au <%= ldf %></h5>
        <table class="table table-striped">
            <tr><th>Bâtiment</th><th>Impôt</th></tr>
            <% for (Batiment b : batiments) { %>
                <tr><td><%= b.getNom() %></td><td><%= b.calculerImpot() %></td></tr>
            <% } %>
        </table>
        <a href="index.jsp" class="btn btn-outline-secondary">Retour</a>
    </div>
</body>
</html>