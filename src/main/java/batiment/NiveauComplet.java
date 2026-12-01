package batiment;

import exception.ImpotException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Vector;

public class NiveauComplet extends Niveau {
    private double coeffRevetement;
    private double coeffNiveau;
    private double pu;

    public double getCoeffRevetement() {
        return this.coeffRevetement;
    }
    public double getCoeffNiveau() {
        return this.coeffNiveau;
    }
    public double getPu() {
        return this.pu;
    }

    public void setCoeffRevetement(double coeffRevetement) throws ImpotException {
        if (coeffRevetement < 0) {
            throw new ImpotException("Le coefficient du revêtement ne peut pas être négatif !", this);
        }
        this.coeffRevetement = coeffRevetement;
    }
    public void setCoeffNiveau(double coeffNiveau) throws ImpotException {
        if (coeffNiveau < 0) {
            throw new ImpotException("Le coefficient du niveau ne peut pas être négatif !", this);
        }
        this.coeffNiveau = coeffNiveau;
    }
    public void setPu(double pu) throws ImpotException {
        if (pu < 0) {
            throw new ImpotException("Le PU ne peut pas être négatif !", this);
        }
        this.pu = pu;
    }

    public NiveauComplet() {
    }

    public NiveauComplet(int niveau, double surface, String typeRevetement, String idRevetement, Batiment batiment,
            double coeffRevetement, double coeffNiveau, double pu) throws ImpotException {
        super(niveau, surface, typeRevetement, idRevetement, batiment);
        this.setCoeffRevetement(coeffRevetement);
        this.setCoeffNiveau(coeffNiveau);
        this.setPu(pu);
    }

    public double calculerImpot() {
        return this.coeffRevetement * this.pu * this.getSurface() * this.coeffNiveau;
    }

    public static NiveauComplet[] getAll(Connection conn, Batiment batiment, java.sql.Date date) throws ImpotException {
        if (conn == null) {
            throw new ImpotException("Connexion nulle : impossible de lire les niveaux");
        }
        if (batiment == null || batiment.getId() == null) {
            throw new ImpotException("Bâtiment invalide : impossible de lire ses niveaux", batiment);
        }
        if (date == null) {
            throw new ImpotException("La date est obligatoire pour choisir le PU", batiment);
        }
        String sql = "select num_niveau, surface, id_type_revetement, revetement, "
                + "coeff_revetement, coeff_niveau, pu "
                + "from v_niveau_complet "
                + "where id_batiment = ? and pu_debut <= sysdate and (pu_fin is null or pu_fin >= trunc(sysdate)) "
                // + "where id_batiment = ? and pu_debut <= début and (pu_fin is null or pu_fin >= début) " 
                + "order by num_niveau";
        Vector<NiveauComplet> liste = new Vector<NiveauComplet>();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, batiment.getId());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    NiveauComplet n = new NiveauComplet();
                    n.setNiveau(rs.getInt("num_niveau"));
                    n.setSurface(rs.getDouble("surface"));
                    n.setIdRevetement(rs.getString("id_type_revetement"));
                    n.setTypeRevetement(rs.getString("revetement"));    
                    n.setCoeffRevetement(rs.getDouble("coeff_revetement"));
                    n.setCoeffNiveau(rs.getDouble("coeff_niveau"));
                    n.setPu(rs.getDouble("pu"));
                    n.setBatiment(batiment);
                    liste.add(n);
                }
            }
        } catch (SQLException e) {
            throw new ImpotException("Lecture des niveaux impossible pour le bâtiment " + batiment.getId()
                    + " : " + e.getMessage(), batiment, e);
        }
        if (liste.isEmpty()) {
            throw new ImpotException("Aucun niveau calculable pour le bâtiment " + batiment.getId()
                    + " au " + date + " : vérifiez ses niveaux et les PU", batiment);
        }
        return liste.toArray(new NiveauComplet[0]);
    }

    public static NiveauComplet getUn(Connection conn, Batiment batiment, int numNiveau, java.sql.Date date) throws ImpotException {
        for (NiveauComplet n : getAll(conn, batiment, date)) {
            if (n.getNiveau() == numNiveau) {
                return n;
            }
        }
        throw new ImpotException("Le niveau " + numNiveau + " n'existe pas pour le bâtiment " + batiment.getId(), batiment);
    }
}