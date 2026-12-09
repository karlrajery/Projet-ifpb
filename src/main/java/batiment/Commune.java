package batiment;

import exception.ImpotException;
import generalisation.Generalisation;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Vector;

public class Commune extends Generalisation {
    private String nom;

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) throws ImpotException {
        if(nom == null || nom.isBlank()){
            throw new ImpotException("Le nom de la commune null ou vide est invalide !", this);
        }
        this.nom = nom;
    }

    public Commune(){
        super("commune", "seq_commune", "C");
    }

    public Commune(String id,String nom) throws ImpotException {
        this();
        this.setId(id);
        this.setNom(nom);
    }

    public static Vector<Commune> getAllAvecFind(Connection conn) throws ImpotException {
        if (conn == null) {
            throw new ImpotException("Connexion nulle : impossible de lire les communes");
        }
        Vector<Commune> liste = new Vector<Commune>();
        String sql = "select id_commune from commune order by nom_commune";
        try (PreparedStatement ps = conn.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Commune ligne = new Commune();
                ligne.setId(rs.getString(1));
                ligne.find(conn);
                liste.add(ligne);
            }
        } catch (SQLException e) {
            throw new ImpotException("Lecture des communes impossible : " + e.getMessage(), null, e);
        }
        return liste;
    }

    public static Vector<Commune> getAll(Connection conn) throws ImpotException {
        if (conn == null) {
            throw new ImpotException("Connexion nulle : impossible de lire les communes");
        }
        Vector<Commune> liste = new Vector<Commune>();
        String sql = "select id_commune, nom_commune from commune order by nom_commune";
        try (PreparedStatement ps = conn.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                liste.add(new Commune(rs.getString("id_commune"), rs.getString("nom_commune")));
            }
        } catch (SQLException e) {
            throw new ImpotException("Lecture des communes impossible : " + e.getMessage(), null, e);
        }
        return liste;
    }

    public String toString() {
        return "Commune : { id = " + this.getId() + " , nom = " + this.nom + " }";
    }
}