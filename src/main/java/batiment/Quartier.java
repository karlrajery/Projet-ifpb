package batiment;

import exception.ImpotException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Vector;

public class Quartier {
    private String id;
    private String nom;
    private Vector<double[]> points = new Vector<double[]>();

    public String getId() {
        return id;
    }
    public String getNom() {
        return nom;
    }
    public Vector<double[]> getPoints() {
        return points;
    }

    public void setId(String id) throws ImpotException {
        if(id == null || id.isBlank()){
            throw new ImpotException("L'identifiant null ou vide est invalide !", this);
        }
        this.id = id;
    }
    public void setNom(String nom) throws ImpotException {
        if(nom == null || nom.isBlank()){
            throw new ImpotException("Le nom du quartier null ou vide est invalide !", this);
        }
        this.nom = nom;
    }

    public Quartier(){}

    public Quartier(String id,String nom) throws ImpotException {
        this.setId(id);
        this.setNom(nom);
    }

    public void ajouterPoint(double latitude, double longitude) throws ImpotException {
        if(latitude < -90 || latitude > 90){
            throw new ImpotException("La latitude doit être comprise entre -90 et 90 !", this);
        }
        if(longitude < -180 || longitude > 180){
            throw new ImpotException("La longitude doit être comprise entre -180 et 180 !", this);
        }
        this.points.add(new double[]{ latitude, longitude });
    }

    public boolean contient(double latitude, double longitude) {
        int n = this.points.size();
        if(n < 3){
            return false;
        }
        boolean dedans = false;
        for(int i = 0, j = n - 1; i < n; j = i++){
            double yi = this.points.get(i)[0], xi = this.points.get(i)[1];
            double yj = this.points.get(j)[0], xj = this.points.get(j)[1];
            if(((yi > latitude) != (yj > latitude))
                && (longitude < (xj - xi) * (latitude - yi) / (yj - yi) + xi)){
                dedans = !dedans;
            }
        }
        return dedans;
    }

    public static Vector<Quartier> getAll(Connection conn) throws ImpotException {
        if (conn == null) {
            throw new ImpotException("Connexion nulle : impossible de lire les quartiers");
        }
        Vector<Quartier> liste = new Vector<Quartier>();
        String sql = "select id_quartier, nom_quartier from quartier order by nom_quartier";
        try (PreparedStatement ps = conn.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                liste.add(new Quartier(rs.getString("id_quartier"), rs.getString("nom_quartier")));
            }
        } catch (SQLException e) {
            throw new ImpotException("Lecture des quartiers impossible : " + e.getMessage(), null, e);
        }
        return liste;
    }

    public String toString() {
        return "Quartier : { id = " + this.id + " , nom = " + this.nom + " , points = " + this.points.size() + " }";
    }
}