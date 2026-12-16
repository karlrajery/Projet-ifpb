<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.sql.Connection, exception.ImpotException, batiment.Batiment, batiment.Niveau, mapping.ClassFille, connexion.Connexion" %>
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
    Batiment b = new Batiment();
    ClassFille[] niveaux = new ClassFille[0];

    if (id == null || id.isBlank()) {
        erreur = "Aucun bâtiment choisi : ouvrez cette page depuis la fiche d'un bâtiment";
    } else {
        try (Connection conn = Connexion.getConnection()) {
            b.setId(id);
            b.find(conn, true);
            niveaux = b.getFilles();
        } catch (ImpotException e) {
            erreur = e.getMessage();
        } catch (Exception e) {
            erreur = e.getMessage();
        }
    }
%>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <title>Niveaux du bâtiment</title>
</head>
<body>
    <h1>Niveaux du bâtiment</h1>
    <p>
        <a href="ficheBatiment.jsp<% if (id != null) { %>?id=<%= h(id) %><% } %>">Retour à la fiche Bâtiment</a>
        | <a href="index.jsp">Calcul des impôts</a>
    </p>

    <% if (erreur != null) { %>
        <p style="color:red;"><%= h(erreur) %></p>
    <% } else { %>
        <h3><%= h(b.getId()) %> - <%= h(b.getNom()) %> (<%= h(b.getAdresse()) %>)</h3>

        <% if (niveaux.length == 0) { %>
            <p>Ce bâtiment n'a aucun niveau enregistré.</p>
        <% } else { %>
            <ul>
                <% for (ClassFille f : niveaux) { Niveau n = (Niveau) f; %>
                    <li>
                        Niveau <%= n.getNiveau() %> :
                        surface <%= n.getSurface() %> m²,
                        revêtement <%= h(n.getIdRevetement()) %>
                    </li>
                <% } %>
            </ul>
            <p><%= niveaux.length %> niveau(x)</p>
        <% } %>
    <% } %>
</body>
</html>
