<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.sql.Connection, java.util.Vector, exception.ImpotException, batiment.Quartier, batiment.Commune, connexion.Connexion" %>
<%
    Vector<Quartier> quartiers = new Vector<Quartier>();
    Vector<Commune> communes = new Vector<Commune>();
    String erreur = null;
    try (Connection conn = Connexion.getConnection()) {
        quartiers = Quartier.getAll(conn);
        communes = Commune.getAll(conn);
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
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Calcul Periode</title>
</head>
<body>

    <h3>Selectionnez une periode</h3>

    <% if (erreur != null) { %>
        <p style="color:red"><b>Erreur : <%= erreur %></b></p>
    <% } %>

    <form action="enregistrer.jsp" method="post">

        <p>
            <label for="debut">Date de debut</label><br>
            <input type="date" name="debut" id="debut">
        </p>

        <p>
            <label for="fin">Date de fin</label><br>
            <input type="date" name="fin" id="fin">
        </p>

        <p>
            <label for="quartier">Quartier (pour Valider)</label><br>
            <select name="quartier" id="quartier">
                <option value="">Tous</option>
                <% for (Quartier q : quartiers) { %>
                    <option value="<%= q.getId() %>"><%= q.getNom() %></option>
                <% } %>
            </select>
        </p>

        <p>
            <label for="commune">Commune (pour Valider)</label><br>
            <select name="commune" id="commune">
                <option value="">Toutes</option>
                <% for (Commune c : communes) { %>
                    <option value="<%= c.getId() %>"><%= c.getNom() %></option>
                <% } %>
            </select>
        </p>

        <p>
            <button type="submit" name="action" value="calculer">Calculer</button>
            <button type="submit" name="action" value="valider">Valider</button>
        </p>

    </form>
</body>
</html>