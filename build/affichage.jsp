<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.sql.Connection, exception.ImpotException, batiment.Batiment, mapping.Mapping, connexion.Connexion" %>
<%
    String id = request.getParameter("id");
    String erreur = null;
    Mapping[] batiments = new Mapping[0];
    String detail = "";

    try (Connection conn = Connexion.getConnection()) {
        batiments = new Batiment().findAll(conn);
        if (id != null && !id.isBlank()) {
            Batiment b = new Batiment();
            b.setId(id);
            b.find(conn, true);
            detail = b.genererHtmlAffichage();
        }
    } catch (ImpotException e) {
        erreur = e.getMessage();
    } catch (Exception e) {
        erreur = e.getMessage();
    }
%>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <title>Affichage des bâtiments</title>
</head>
<body>
    <h1>Affichage d'un bâtiment</h1>
    <p><a href="index.jsp">Retour au calcul des impôts</a></p>

    <% if (erreur != null) { %>
        <p style="color:red;"><%= erreur %></p>
    <% } %>

    <h3>Choisir un bâtiment</h3>
    <ul>
        <% for (Mapping m : batiments) { Batiment b = (Batiment) m; %>
            <li><a href="affichage.jsp?id=<%= b.getId() %>"><%= b.getId() %> - <%= b.getNom() %></a></li>
        <% } %>
    </ul>

    <%= detail %>
</body>
</html>
