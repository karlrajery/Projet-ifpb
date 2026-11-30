<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.sql.Connection, java.util.Vector, batiment.Quartier, batiment.Commune, connexion.Connexion" %>
<%
    Vector<Quartier> quartiers;
    Vector<Commune> communes;
    try (Connection conn = Connexion.getConnection()) {
        quartiers = Quartier.getAll(conn);
        communes = Commune.getAll(conn);
    }
%>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Calcul Periode</title>
    <link rel="stylesheet" href="bootstrap/css/bootstrap.min.css">
    <link rel="stylesheet" href="bootstrap/font/bootstrap-icons.css">
</head>
<body class="bg-light">

    <div class="container mt-5">
        <div class="row justify-content-center">
            <div class="col-md-6">

                <div class="card shadow-sm">
                    <div class="card-body">
                        <h5 class="card-title mb-4 text-center">Selectionnez une periode</h5>

                        <form action="enregistrer.jsp" method="post">

                            <div class="mb-3">
                                <label for="debut" class="form-label">Date de debut</label>
                                <input type="date" class="form-control" name="debut" id="debut">
                            </div>

                            <div class="mb-3">
                                <label for="fin" class="form-label">Date de fin</label>
                                <input type="date" class="form-control" name="fin" id="fin">
                            </div>

                            <div class="mb-3">
                                <label for="quartier" class="form-label">Quartier (pour Valider)</label>
                                <select class="form-select" name="quartier" id="quartier">
                                    <option value="">Tous</option>
                                    <% for (Quartier q : quartiers) { %>
                                        <option value="<%= q.getId() %>"><%= q.getNom() %></option>
                                    <% } %>
                                </select>
                            </div>

                            <div class="mb-3">
                                <label for="commune" class="form-label">Commune (pour Valider)</label>
                                <select class="form-select" name="commune" id="commune">
                                    <option value="">Toutes</option>
                                    <% for (Commune c : communes) { %>
                                        <option value="<%= c.getId() %>"><%= c.getNom() %></option>
                                    <% } %>
                                </select>
                            </div>

                            <div class="d-grid gap-2 d-md-flex justify-content-md-end mt-4">
                                <button type="submit" name="action" value="calculer" class="btn btn-outline-secondary">Calculer</button>
                                <button type="submit" name="action" value="valider" class="btn btn-primary">Valider</button>
                            </div>

                        </form>
                    </div>
                </div>

            </div>
        </div>
    </div>
</body>
</html>