package batiment;

import exception.ImpotException;
import generalisation.Generalisation;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class Pu extends Generalisation {
    private double prix;
    private Date debut;
    private Date fin;

    public double getPrix() {
        return this.prix;
    }
    public Date getDebut() {
        return this.debut;
    }
    public Date getFin() {
        return this.fin;
    }

    public Pu(String id, double prix, Date debut, Date fin) throws ImpotException {
        if (prix < 0) {
            throw new ImpotException("Le PU ne peut pas être négatif !", this);
        }
        this.setNomTable("pu");
        this.setNomSeq("seq_pu");
        this.setDebutPk("PU");
        this.setId(id);
        this.prix = prix;
        this.debut = debut;
        this.fin = fin;
    }

    public static Pu getCourant(Connection conn) throws ImpotException {
        String sql = "select id_pu, pu, debut, fin from pu where fin is null";
        try (PreparedStatement ps = conn.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return new Pu(rs.getString("id_pu"), rs.getDouble("pu"), rs.getDate("debut"), rs.getDate("fin"));
            }
            return null;
        } catch (SQLException e) {
            throw new ImpotException("Lecture du PU en cours impossible : " + e.getMessage(), null, e);
        }
    }

    public void modifier(Connection conn, Date debutNouveau, double prixNouveau) throws ImpotException {
        if (this.fin != null) {
            throw new ImpotException("Ce PU a déjà une date de fin : seul le PU en cours peut être modifié", this);
        }
        if (prixNouveau < 0) {
            throw new ImpotException("Le PU ne peut pas être négatif !", this);
        }
        if (debutNouveau == null || !debutNouveau.after(this.debut)) {
            throw new ImpotException("La date doit être après le début du PU en cours (" + this.debut + ")", this);
        }
        Date veille = Date.valueOf(debutNouveau.toLocalDate().minusDays(1));

        String terminer = "update pu set fin = ? where id_pu = ? and fin is null";
        String ajouter = "insert into pu(id_pu, pu, debut, fin) values ('PU' || seq_pu.nextval, ?, ?, null)";
        boolean autoCommit = true;
        try {
            autoCommit = conn.getAutoCommit();
            conn.setAutoCommit(false);
            try (PreparedStatement ps = conn.prepareStatement(terminer)) {
                ps.setDate(1, veille);
                ps.setString(2, this.getId());
                if (ps.executeUpdate() == 0) {
                    throw new ImpotException("Ce PU n'est plus le PU en cours", this);
                }
            }
            try (PreparedStatement ps = conn.prepareStatement(ajouter)) {
                ps.setDouble(1, prixNouveau);
                ps.setDate(2, debutNouveau);
                ps.executeUpdate();
            }
            conn.commit();
            this.fin = veille;
        } catch (SQLException e) {
            ValidationImposition.annuler(conn);
            throw new ImpotException("Modification du PU impossible : " + e.getMessage(), this, e);
        } catch (ImpotException e) {
            ValidationImposition.annuler(conn);
            throw e;
        } finally {
            ValidationImposition.restaurerAutoCommit(conn, autoCommit);
        }
    }

    public String toString() {
        return "Pu : { id = " + this.getId() + " , prix = " + this.prix + " , debut = " + this.debut + " , fin = " + this.fin + " }";
    }
}