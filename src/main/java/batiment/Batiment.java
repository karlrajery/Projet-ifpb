package batiment;

import exception.ImpotException;
import mapping.Mapping;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class Batiment extends Mapping {
    private String nom;
    private String adresse;
    private int nombreNiveau;
    private String idQuartier;
    private Niveau[] niveaux;
    private NiveauComplet[] niveau;

    protected List<String> champsIgnores() {
        return List.of("niveau");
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
    public Niveau[] getNiveaux() {
        return this.niveaux;
    }

    public Batiment() {
        super("batiment", "seq_batiment", "B");
    }

    public String getNom() {
        return this.nom;
    }

    public String getAdresse() {
        return this.adresse;
    }

    public NiveauComplet[] getNiveau() {
        return this.niveau;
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

    public void setNiveau(NiveauComplet[] niveau) throws ImpotException {
        if (niveau == null) {
            throw new ImpotException("La liste des niveaux ne peut pas être null !", this);
        }
        this.niveau = niveau;
    }

    public void chargerNiveaux(Connection conn, java.sql.Date date) throws ImpotException {
        this.niveau = NiveauComplet.getAll(conn, this, date);
    }

    public double calculerImpot() {
        double total = 0.0;
        if (this.niveau == null) {
            return total;
        }
        for (NiveauComplet n : this.niveau) {
            total += n.calculerImpot();
        }
        return total;
    }

    public double calculerImpot(Connection conn, java.sql.Date date) throws ImpotException {
        this.chargerNiveaux(conn, date);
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
        String sql = "select b.id_batiment, b.nom_batiment, b.adresse_batiment from batiment b";
        String param = null;
        if (idQuartier != null && !idQuartier.isEmpty()) {
            sql += " where b.id_quartier = ?";
            param = idQuartier;
        } else if (idCommune != null && !idCommune.isEmpty()) {
            sql += " join quartier q on q.id_quartier = b.id_quartier where q.id_commune = ?";
            param = idCommune;
        }
        sql += " order by b.id_batiment";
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
            b.chargerNiveaux(conn, date);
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
        String sql = "select b.id_batiment from batiment b";
        String param = null;
        if (idQuartier != null && !idQuartier.isEmpty()) {
            sql += " where b.id_quartier = ?";
            param = idQuartier;
        } else if (idCommune != null && !idCommune.isEmpty()) {
            sql += " join quartier q on q.id_quartier = b.id_quartier where q.id_commune = ?";
            param = idCommune;
        }
        sql += " order by b.id_batiment";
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
            b.chargerNiveaux(conn, date);
        }
        return liste.toArray(new Batiment[0]);
    }

    public Niveau[] RemplirNiveaux(Connection conn) throws ImpotException {
        if (conn == null) {
            throw new ImpotException("Connexion nulle : impossible de lire les niveaux");
        }
        String sql = "select id_niveau, id_batiment, niveau, surface from niveau where id_batiment = ? order by niveau";
        List<Niveau> liste = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, this.getId());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Niveau n = new Niveau();
                    n.setId(rs.getString("id_niveau"));
                    n.setIdBatiment(rs.getString("id_batiment"));
                    n.setNiveau(rs.getInt("niveau"));
                    n.setSurface(rs.getDouble("surface"));
                    liste.add(n);
                }
            }
        } catch (SQLException e) {
            throw new ImpotException("Lecture des niveaux impossible : " + e.getMessage(), null, e);
        }
        this.niveaux = liste.toArray(new Niveau[0]);
        return this.niveaux;
    }

    public String toString() {
        return "Batiment : { id = " + this.getId() + " , nom = " + this.nom + " }";
    }
}