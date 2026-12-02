<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.sql.Connection, java.util.Vector, java.time.LocalDate, java.time.format.DateTimeParseException, exception.ImpotException, batiment.*, connexion.Connexion" %>
<%
    String action = request.getParameter("action");
    String debut = request.getParameter("debut");
    String fin = request.getParameter("fin");
    // String quartier = request.getParameter("quartier");
    String quartier = null;
    String commune = request.getParameter("commune");

    String message = null;
    String erreur = null;
    LocalDate ldd = null;
    LocalDate ldf = null;
    Batiment[] batiments = new Batiment[0];
    Vector<Imposition> valides = new Vector<Imposition>();
    Vector<Imposition> invalides = new Vector<Imposition>();
    double total = 0.0;

    try {
        if (debut == null || debut.isEmpty()) {
            throw new ImpotException("La date de début est obligatoire");
        }
        try {
            ldd = LocalDate.parse(debut);
            if (fin == null || fin.isEmpty()) {
                // Pas de date de fin : 3 mois exactement à partir de la date saisie
                ldf = Imposition.finPeriode(ldd);
            } else {
                // Date de fin saisie : elle doit faire exactement 3 mois
                ldf = LocalDate.parse(fin);
                Imposition.verifierTroisMois(ldd, ldf);
            }
        } catch (DateTimeParseException e) {
            throw new ImpotException("Date invalide : format attendu AAAA-MM-JJ", debut, e);
        }

        java.sql.Date dateDebut = java.sql.Date.valueOf(ldd);
        java.sql.Date dateFin = java.sql.Date.valueOf(ldf);

        try (Connection conn = Connexion.getConnection()) {
            batiments = Batiment.getAllBatiments(conn, dateDebut, quartier, commune);
            total = Batiment.calculerImpotTous(batiments);

            if ("calculer".equals(action)) {
                Imposition.insertionImposition(conn, batiments, dateDebut, dateFin);
                message = "Impositions calculées et enregistrées";
            } else if ("valider".equals(action)) {
                String[] choisis = request.getParameter("selection") != null
                        ? (request.getParameterValues("batiment") == null ? new String[0] : request.getParameterValues("batiment"))
                        : null;
                int[] nb = ValidationImposition.valider(conn, batiments, dateDebut, dateFin, choisis);
                if (nb[0] == 0 && nb[1] == 0) {
                    message = "Rien à valider : calculez d'abord, ou tout est déjà validé";
                } else {
                    message = nb[0] + " impositions validées, " + nb[1] + " invalidées";
                }
            }

            valides = ValidationImposition.getValides(conn, dateDebut, dateFin);
            invalides = ValidationImposition.getInvalides(conn, dateDebut, dateFin);
        }
    } catch (ImpotException e) {
        erreur = e.getMessage();
    } catch (Exception e) {
        erreur = "Erreur inattendue : " + e.getMessage();
    }
%>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <title>Impôts</title>
</head>
<body>
    <% if (ldd != null && ldf != null) { %>
        <h3>Période du <%= ldd %> au <%= ldf %></h3>
    <% } %>

    <% if (erreur != null) { %>
        <p style="color:red"><b>Erreur : <%= erreur %></b></p>
    <% } %>

    <% if (message != null) { %>
        <p><b><%= message %></b></p>
    <% } %>

    <% if (erreur == null) { %>
        <h4>Impôts calculés</h4>
        <form action="enregistrer.jsp" method="post">
            <input type="hidden" name="debut" value="<%= debut == null ? "" : debut %>">
            <input type="hidden" name="fin" value="<%= ldf %>">
            <input type="hidden" name="quartier" value="<%= quartier == null ? "" : quartier %>">
            <input type="hidden" name="commune" value="<%= commune == null ? "" : commune %>">
            <%-- <input type="hidden" name="selection" value="1"> --%>
            <table border="1" cellpadding="5">
                <tr>
                    <%-- <th><input type="checkbox" checked onclick="for (var c of document.getElementsByName('batiment')) c.checked = this.checked;"></th> --%>
                    <th>Bâtiment</th><th>Impôt</th>
                </tr>
                <% for (Batiment b : batiments) { %>
                    <tr>
                        <%-- <td><input type="checkbox" name="batiment" value="<%= b.getId() %>" checked></td> --%>
                        <td><%= b.getNom() %></td><td><%= b.calculerImpot() %></td>
                    </tr>
                <% } %>
                <tr><%-- <th></th> --%><th>Total</th><th><%= total %></th></tr>
            </table>
            <p><button type="submit" name="action" value="valider">Valider</button></p>
        </form>

        <h4>Impositions valides</h4>
        <table border="1" cellpadding="5">
            <tr><th>Imposition</th><th>Bâtiment</th><th>Impôt</th><th>Début</th><th>Fin</th><th>Date de validation</th></tr>
            <% for (Imposition i : valides) { %>
                <tr>
                    <td><%= i.getId() %></td>
                    <td><%= i.getIdBatiment() %></td>
                    <td><%= i.getImpot() %></td>
                    <td><%= i.getDebut() %></td>
                    <td><%= i.getFin() %></td>
                    <td><%= i.getDateStatut() %></td>
                </tr>
            <% } %>
        </table>

        <h4>Impositions invalides</h4>
        <table border="1" cellpadding="5">
            <tr><th>Imposition</th><th>Bâtiment</th><th>Impôt</th><th>Début</th><th>Fin</th><th>Date d'invalidation</th></tr>
            <% for (Imposition i : invalides) { %>
                <tr>
                    <td><%= i.getId() %></td>
                    <td><%= i.getIdBatiment() %></td>
                    <td><%= i.getImpot() %></td>
                    <td><%= i.getDebut() %></td>
                    <td><%= i.getFin() %></td>
                    <td><%= i.getDateStatut() %></td>
                </tr>
            <% } %>
        </table>
    <% } %>

    <p><a href="index.jsp">Retour</a></p>
</body>
</html>