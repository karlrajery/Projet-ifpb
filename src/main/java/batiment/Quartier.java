package batiment;

import exception.ImpotException;
import generalisation.Generalisation;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Vector;

public class Quartier extends Generalisation {
    private String nom;
    private String idCommune;

    public String getIdCommune() {
        return idCommune;
    }
    public void setIdCommune(String idCommune) {
        this.idCommune = idCommune;
    }
    public String getNom() {
        return nom;
    }

    public void setNom(String nom) throws ImpotException {
        if(nom == null || nom.isBlank()){
            throw new ImpotException("Le nom du quartier null ou vide est invalide !", this);
        }
        this.nom = nom;
    }

    public Quartier(){
        super("quartier", "seq_quartier", "Q");
    }

    public Quartier(String id,String nom) throws ImpotException {
        this();
        this.setId(id);
        this.setNom(nom);
    }

    public static Vector<Quartier> getAllAvecFind(Connection conn) throws ImpotException {
        if (conn == null) {
            throw new ImpotException("Connexion nulle : impossible de lire les quartiers");
        }
        Vector<Quartier> liste = new Vector<Quartier>();
        String sql = "select id_quartier from quartier order by nom_quartier";
        try (PreparedStatement ps = conn.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Quartier ligne = new Quartier();
                ligne.setId(rs.getString(1));
                ligne.find(conn);
                liste.add(ligne);
            }
        } catch (SQLException e) {
            throw new ImpotException("Lecture des quartiers impossible : " + e.getMessage(), null, e);
        }
        return liste;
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

}