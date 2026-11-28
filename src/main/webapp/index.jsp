<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Calcul Periode</title>
    <link rel="stylesheet" href="bootstrap/css/bootstrap.min.css">
    <link rel="stylesheet" href="bootstrap/font/bootstrap-icons.css">
</head>
<body class="bg-light"> <!-- Fond gris clair pour faire ressortir la carte -->

    <div class="container mt-5">
        <div class="row justify-content-center">
            <div class="col-md-6">
                
                <!-- La carte (Card) -->
                <div class="card shadow-sm">
                    <div class="card-body">
                        <h5 class="card-title mb-4 text-center">Selectionnez une periode</h5>
                        
                        <form action="" method="get">
                            
                            <!-- Champ Date début -->
                            <div class="mb-3">
                                <label for="debut" class="form-label">Date de debut</label>
                                <input type="date" class="form-control" name="debut" id="debut">
                            </div>

                            <!-- Champ Date fin -->
                            <div class="mb-3">
                                <label for="fin" class="form-label">Date de fin</label>
                                <input type="date" class="form-control" name="fin" id="fin">
                            </div>

                            <!-- Boutons -->
                            <div class="d-grid gap-2 d-md-flex justify-content-md-end mt-4">
                                <button type="button" class="btn btn-outline-secondary">Calculer</button>
                                <button type="button" class="btn btn-primary">Valider</button>
                            </div>

                        </form>
                    </div>
                </div>

            </div>
        </div>
    </div>

</body>
</html>