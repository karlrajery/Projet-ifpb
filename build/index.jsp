<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.sql.Connection, java.util.Vector, java.time.LocalDate, java.time.format.DateTimeParseException, exception.ImpotException, batiment.*, connexion.Connexion" %>
<%
    Vector<Quartier> quartiers = new Vector<Quartier>();
    Vector<Commune> communes = new Vector<Commune>();
    String erreur = null;
    String message = null;

    String debut = request.getParameter("debut");
    String fin = request.getParameter("fin");
    String commune = request.getParameter("commune");
    boolean calcul = "calculer".equals(request.getParameter("action"));
    Batiment[] batiments = new Batiment[0];
    double total = 0.0;

    try (Connection conn = Connexion.getConnection()) {
        quartiers = Quartier.getAll(conn);
        communes = Commune.getAll(conn);

        if (calcul) {
            if (debut == null || debut.isEmpty()) {
                throw new ImpotException("La date de début est obligatoire");
            }
            LocalDate ldd;
            LocalDate ldf;
            try {
                ldd = LocalDate.parse(debut);
                if (fin == null || fin.isEmpty()) {
                    ldf = Imposition.finPeriode(ldd);
                } else {
                    ldf = LocalDate.parse(fin);
                    Imposition.verifierTroisMois(ldd, ldf);
                }
            } catch (DateTimeParseException e) {
                throw new ImpotException("Date invalide : format attendu AAAA-MM-JJ", debut, e);
            }
            java.sql.Date dateDebut = java.sql.Date.valueOf(ldd);
            java.sql.Date dateFin = java.sql.Date.valueOf(ldf);

            batiments = Batiment.getAllBatiments(conn, dateDebut, null, commune);
            total = Batiment.calculerImpotTous(batiments);
            Imposition.insertionImposition(conn, batiments, dateDebut, dateFin);
            message = "Impositions calculées et enregistrées du " + ldd + " au " + ldf;
            debut = ldd.toString();
            fin = ldf.toString();
        }
    } catch (ImpotException e) {
        erreur = e.getMessage();
        calcul = false;
    } catch (Exception e) {
        erreur = "Erreur inattendue : " + e.getMessage();
        calcul = false;
    }
    if (debut == null) debut = "";
    if (fin == null) fin = "";
    if (commune == null) commune = "";
%>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Calcul Periode</title>
</head>
<body>

    <p><a href="affichage.jsp">Voir l'affichage des bâtiments</a></p>
    <p><a href="ficheBatiment.jsp">Voir l'affichage des bâtiments fiche</a></p>
    <p><a href="ficheBatimentNiveau.jsp">Voir l'affichage des bâtiments + niveau</a></p>

    <h3>Selectionnez une periode</h3>

    <% if (erreur != null) { %>
        <p style="color:red"><b>Erreur : <%= erreur %></b></p>
    <% } %>

    <form action="index.jsp" method="post">

        <p>
            <label for="debut">Date de debut</label><br>
            <input type="date" name="debut" id="debut" value="<%= debut %>">
        </p>

        <p>
            <label for="fin">Date de fin </label><br>
            <input type="date" name="fin" id="fin" value="<%= fin %>">
        </p>


        <p>
            <label for="commune">Commune</label><br>
            <select name="commune" id="commune">
                <option value="">Toutes</option>
                <% for (Commune c : communes) { %>
                    <option value="<%= c.getId() %>"<%= c.getId().equals(commune) ? " selected" : "" %>><%= c.getNom() %></option>
                <% } %>
            </select>
        </p>

        <p>
            <button type="submit" name="action" value="calculer">Calculer</button>
            <button type="submit" name="action" value="valider" formaction="enregistrer.jsp">Valider</button>
        </p>

    </form>

    <% if (message != null) { %>
        <p><b><%= message %></b></p>
    <% } %>

    <% if (calcul) { %>
        <h4>Impôts calculés</h4>
        <form action="enregistrer.jsp" method="post">
            <input type="hidden" name="debut" value="<%= debut %>">
            <input type="hidden" name="fin" value="<%= fin %>">
            <input type="hidden" name="commune" value="<%= commune %>">
            <table border="1" cellpadding="5">
                <tr>
                    <th>Bâtiment</th><th>Impôt</th>
                </tr>
                <% for (Batiment b : batiments) { %>
                    <tr>
                        <td><%= b.getNom() %></td><td><%= b.calculerImpot() %></td>
                    </tr>
                <% } %>
                <tr><th>Total</th><th><%= total %></th></tr>
            </table>
            <p><button type="submit" name="action" value="valider">Valider</button></p>
        </form>
    <% } %>

    <script>
        function deuxChiffres(nombre) {
            if (nombre < 10) {
                return "0" + nombre;
            }
            return String(nombre);
        }

        function calculerPeriode() {
            var champDebut = document.getElementById("debut");
            var champFin = document.getElementById("fin");
            if (champDebut.value === "") {
                champFin.value = "";
                return;
            }
            var morceaux = champDebut.value.split("-");
            var annee = parseInt(morceaux[0], 10);
            var mois = parseInt(morceaux[1], 10);
            var jour = parseInt(morceaux[2], 10);

            var dernierJourCible = new Date(annee, mois + 3, 0).getDate();
            if (jour > dernierJourCible) {
                jour = dernierJourCible;
            }
            var fin = new Date(annee, mois - 1 + 3, jour - 1);

            champFin.value = fin.getFullYear() + "-" + deuxChiffres(fin.getMonth() + 1) + "-" + deuxChiffres(fin.getDate());
        }

        document.getElementById("debut").addEventListener("change", calculerPeriode);
        calculerPeriode();
    </script>
</body>
</html>