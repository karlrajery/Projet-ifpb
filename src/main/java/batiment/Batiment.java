package batiment;

import exception.ImpotException;
import mapping.ClassMere;
import mapping.Mapping;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class Batiment extends ClassMere {
    private String nom;
    private String adresse;
    private int nombreNiveau;
    private String idQuartier;
    private double impot;

    // l'impôt est calculé, ce n'est pas une colonne de la table batiment
    @Override
    protected List<String> champsIgnores() {
        return List.of("impot");
    }

    public int getNombreNiveau() {
        return this.nombreNiveau;
    }
    public void setNombreNiveau(int nombreNiveau) {
        this.nombreNiveau = nombreNiveau;
    }
    public String getIdQuartier() {
        return this.idQuartier;
    }
    public void setIdQuartier(String idQuartier) {
        this.idQuartier = idQuartier;
    }
    public Batiment() {
        super("batiment", "seq_batiment", "B","Niveau", "id_batiment");
    }

    public Batiment(String id, String nom, String adresse) throws ImpotException {
        this();
        this.setId(id);
        this.setNom(nom);
        this.setAdresse(adresse);
    }

    public Batiment(String id, String nom, String adresse, int nombreNiveau, String idQuartier) throws ImpotException {
        this();
        this.setId(id);
        this.setNom(nom);
        this.setAdresse(adresse);
        this.setNombreNiveau(nombreNiveau);
        this.setIdQuartier(idQuartier);
    }


    public String getNom() {
        return this.nom;
    }

    public String getAdresse() {
        return this.adresse;
    }

    public void setNom(String nom) throws ImpotException {
        if (nom == null || nom.isBlank()) {
            throw new ImpotException("Le nom du bâtiment null ou vide est invalide !", this);
        }
        this.nom = nom;
    }

    public void setAdresse(String adresse) throws ImpotException {
        if (adresse == null || adresse.isBlank()) {
            throw new ImpotException("L'adresse du bâtiment null ou vide est invalide !", this);
        }
        this.adresse = adresse;
    }

    // Impôt du bâtiment : somme sur ses niveaux de coeff_revetement * pu * surface * coeff_niveau (vue v_niveau_complet)
    public void chargerImpot(Connection conn, java.sql.Date date) throws ImpotException {
        if (date == null) {
            throw new ImpotException("La date est obligatoire pour choisir le PU", this);
        }
        String sql = "select nb_niveau, impot from v_batiment_impot where id_batiment = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, this.getId());
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    throw new ImpotException("Aucun niveau calculable pour le bâtiment " + this.getId()
                            + " au " + date + " : vérifiez ses niveaux et les PU", this);
                }
                this.impot = rs.getDouble("impot");
            }
        } catch (SQLException e) {
            throw new ImpotException("Calcul de l'impôt impossible pour le bâtiment " + this.getId()
                    + " : " + e.getMessage(), this, e);
        }
    }

    public double calculerImpot() {
        return this.impot;
    }

    public double calculerImpot(Connection conn, java.sql.Date date) throws ImpotException {
        this.chargerImpot(conn, date);
        return this.calculerImpot();
    }

    public static double calculerImpotTous(Batiment[] batiments) throws ImpotException {
        if (batiments == null) {
            throw new ImpotException("La liste des bâtiments ne peut pas être null !");
        }
        double total = 0.0;
        for (Batiment b : batiments) {
            total += b.calculerImpot();
        }
        return total;
    }

    public static Batiment[] getAllBatiments(Connection conn, java.sql.Date date) throws ImpotException {
        return getAllBatiments(conn, date, null, null);
    }

    public static Batiment[] getAllBatiments(Connection conn, java.sql.Date date, String idQuartier, String idCommune) throws ImpotException {
        if (conn == null) {
            throw new ImpotException("Connexion nulle : impossible de lire les bâtiments");
        }
        if (date == null) {
            throw new ImpotException("La date est obligatoire pour calculer les impôts");
        }
        String sql = "select id_batiment, nom_batiment, adresse_batiment from v_batiment_zone";
        String param = null;
        if (idQuartier != null && !idQuartier.isEmpty()) {
            sql += " where id_quartier = ?";
            param = idQuartier;
        } else if (idCommune != null && !idCommune.isEmpty()) {
            sql += " where id_commune = ?";
            param = idCommune;
        }
        sql += " order by id_batiment";
        List<Batiment> liste = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            if (param != null) {
                ps.setString(1, param);
            }
            try (ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Batiment b = new Batiment();
                b.setId(rs.getString("id_batiment"));
                b.setNom(rs.getString("nom_batiment"));
                b.setAdresse(rs.getString("adresse_batiment"));
                liste.add(b);
            }
            }
        } catch (SQLException e) {
            throw new ImpotException("Lecture des bâtiments impossible : " + e.getMessage(), null, e);
        }
        for (Batiment b : liste) {
            b.chargerImpot(conn, date);
        }
        return liste.toArray(new Batiment[0]);
    }

    public static Batiment[] getAllBatimentsAvecFind(Connection conn, java.sql.Date date, String idQuartier, String idCommune) throws ImpotException {
        if (conn == null) {
            throw new ImpotException("Connexion nulle : impossible de lire les bâtiments");
        }
        if (date == null) {
            throw new ImpotException("La date est obligatoire pour calculer les impôts");
        }
        String sql = "select id_batiment from v_batiment_zone";
        String param = null;
        if (idQuartier != null && !idQuartier.isEmpty()) {
            sql += " where id_quartier = ?";
            param = idQuartier;
        } else if (idCommune != null && !idCommune.isEmpty()) {
            sql += " where id_commune = ?";
            param = idCommune;
        }
        sql += " order by id_batiment";
        List<Batiment> liste = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            if (param != null) {
                ps.setString(1, param);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Batiment b = new Batiment();
                    b.setId(rs.getString(1));
                    b.find(conn);
                    liste.add(b);
                }
            }
        } catch (SQLException e) {
            throw new ImpotException("Lecture des bâtiments impossible : " + e.getMessage(), null, e);
        }
        for (Batiment b : liste) {
            b.chargerImpot(conn, date);
        }
        return liste.toArray(new Batiment[0]);
    }





    public String toString() {
        return "Batiment : { id = " + this.getId() + " , nom = " + this.nom + " }";
    }
}
