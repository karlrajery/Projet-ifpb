<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.sql.Connection, exception.ImpotException, batiment.Batiment, mapping.Mapping, connexion.Connexion" %>
<%!
    // Protège le texte venant de la base avant de l'écrire dans la page
    static String h(String s) {
        if (s == null) {
            return "";
        }
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;");
    }
%>
<%
    String id = request.getParameter("id");
    String erreur = null;
    Mapping[] batiments = new Mapping[0];
    String fiche = "";

    try (Connection conn = Connexion.getConnection()) {
        batiments = new Batiment().findAll(conn);
        if (id != null && !id.isBlank()) {
            Batiment b = new Batiment();
            b.setId(id);
            b.find(conn);
            fiche = b.genererHtmlAffichage();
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
    <title>Fiche Bâtiment</title>
</head>
<body>
    <h1>Fiche Bâtiment</h1>
    <p><a href="index.jsp">Retour au calcul des impôts</a></p>

    <% if (erreur != null) { %>
        <p style="color:red;"><%= h(erreur) %></p>
    <% } %>

    <h3>Choisir un bâtiment</h3>
    <ul>
        <% for (Mapping m : batiments) { Batiment b = (Batiment) m; %>
            <li><a href="ficheBatiment.jsp?id=<%= h(b.getId()) %>"><%= h(b.getId()) %> - <%= h(b.getNom()) %></a></li>
        <% } %>
    </ul>

    <% if (!fiche.isEmpty()) { %>
        <%= fiche %>
        <p><a href="ficheBatimentNiveau.jsp?id=<%= h(id) %>">Voir les niveaux de ce bâtiment</a></p>
    <% } %>
</body>
</html>
