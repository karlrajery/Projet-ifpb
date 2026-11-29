package main.java.batiment;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class Batiment {
    private String id;
    private String nom;
    private String adresse;
    private double longitude;
    private double latitude;
    private Niveau[] niveau;

    public String getId() {
        return this.id;
    }

    public String getNom() {
        return this.nom;
    }

    public String getAdresse() {
        return this.adresse;
    }

    public double getLongitude() {
        return this.longitude;
    }

    public double getLatitude() {
        return this.latitude;
    }

    public Niveau[] getNiveau() {
        return this.niveau;
    }

    public void setId(String id) {
        this.id = id;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public void setAdresse(String adresse) {
        this.adresse = adresse;
    }

    public void setLongitude(double longitude) {
        this.longitude = longitude;
    }

    public void setLatitude(double latitude) {
        this.latitude = latitude;
    }

    public void setNiveau(Niveau[] niveau) {
        this.niveau = niveau;
    }

    public double calculerImpot() {
        double total = 0.0;
        if (this.niveau == null) {
            return total;
        }
        for (Niveau n : this.niveau) {
            total += n.calculerImpot();
        }
        return total;
    }

    public static Batiment[] getAllBatiments(Connection conn, java.sql.Date date) throws SQLException {
        String sql = "select id_batiment, nom_batiment, adresse_batiment from batiment order by id_batiment";
        List<Batiment> liste = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Batiment b = new Batiment();
                b.setId(rs.getString("id_batiment"));
                b.setNom(rs.getString("nom_batiment"));
                b.setAdresse(rs.getString("adresse_batiment"));
                liste.add(b);
            }
        }
        for (Batiment b : liste) {
            b.setNiveau(Niveau.getAllNiveaux(conn, b, date));
        }
        return liste.toArray(new Batiment[0]);
    }
}