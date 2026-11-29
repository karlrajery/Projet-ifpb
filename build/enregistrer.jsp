<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.sql.Connection, java.time.LocalDate, java.time.format.DateTimeParseException, batiment.*, connexion.Connexion" %>
<%
    String action = request.getParameter("action");
    String debut = request.getParameter("debut");
    String fin = request.getParameter("fin");
    String quartier = request.getParameter("quartier");
    String commune = request.getParameter("commune");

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

    String message = null;
    Batiment[] batiments;
    try (Connection conn = Connexion.getConnection()) {
        batiments = Batiment.getAllBatiments(conn, dateDebut);

        if ("calculer".equals(action)) {
            Imposition.insertionImposition(conn, batiments, dateDebut, dateFin);
            message = "Impositions calculées et enregistrées";
        } else if ("valider".equals(action)) {
            int nb = Imposition.validerImpositions(conn, dateDebut, dateFin, quartier, commune);
            if (nb == 0) {
                message = "Aucune imposition calculée pour cette période et cette zone : cliquez d'abord sur Calculer";
            } else {
                message = nb + " impositions validées";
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
        <% if (message != null) { %>
            <div class="alert alert-info"><%= message %></div>
        <% } %>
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