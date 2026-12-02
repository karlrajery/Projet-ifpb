package batiment;

import exception.ImpotException;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;

public class Imposition {
    private String id;
    private String idBatiment;
    private double impot;
    private Date debut;
    private Date fin;
    private String dateStatut;

    public String getId() {
        return this.id;
    }
    public String getIdBatiment() {
        return this.idBatiment;
    }
    public double getImpot() {
        return this.impot;
    }
    public Date getDebut() {
        return this.debut;
    }
    public Date getFin() {
        return this.fin;
    }
    public String getDateStatut() {
        return this.dateStatut;
    }
    public void setDateStatut(String dateStatut) {
        this.dateStatut = dateStatut;
    }

    public void setId(String id) throws ImpotException {
        if (id == null || id.isBlank()) {
            throw new ImpotException("L'identifiant de l'imposition null ou vide est invalide !", this);
        }
        this.id = id;
    }
    public void setIdBatiment(String idBatiment) throws ImpotException {
        if (idBatiment == null || idBatiment.isBlank()) {
            throw new ImpotException("L'identifiant du bâtiment null ou vide est invalide !", this);
        }
        this.idBatiment = idBatiment;
    }
    public void setImpot(double impot) throws ImpotException {
        if (impot < 0) {
            throw new ImpotException("L'impôt ne peut pas être négatif !", this);
        }
        this.impot = impot;
    }
    public void setDebut(Date debut) throws ImpotException {
        if (debut == null) {
            throw new ImpotException("La date de début ne peut pas être null !", this);
        }
        this.debut = debut;
    }
    public void setFin(Date fin) throws ImpotException {
        if (fin == null) {
            throw new ImpotException("La date de fin ne peut pas être null !", this);
        }
        if (this.debut != null && fin.before(this.debut)) {
            throw new ImpotException("La date de fin doit être après la date de début !", this);
        }
        this.fin = fin;
    }

    public Imposition() {
    }

    public Imposition(String id, String idBatiment, double impot, Date debut, Date fin) throws ImpotException {
        this.setId(id);
        this.setIdBatiment(idBatiment);
        this.setImpot(impot);
        this.setDebut(debut);
        this.setFin(fin);
    }

    public Imposition(String id, String idBatiment, double impot, Date debut) throws ImpotException {
        this.setId(id);
        this.setIdBatiment(idBatiment);
        this.setImpot(impot);
        this.setDebut(debut);
    }

    public Imposition( String idBatiment, double impot, Date debut, Date fin) throws ImpotException {
        this.setIdBatiment(idBatiment);
        this.setImpot(impot);
        this.setDebut(debut);
        this.setFin(fin);
    }

    // ---------- Période : un trimestre complet (jan-mars, avr-juin, juil-sept, oct-déc) ----------

    public static LocalDate debutTrimestre(LocalDate date) {
        int premierMois = ((date.getMonthValue() - 1) / 3) * 3 + 1;
        return LocalDate.of(date.getYear(), premierMois, 1);
    }

    public static LocalDate finTrimestre(LocalDate date) {
        return debutTrimestre(date).plusMonths(3).minusDays(1);
    }

    // Fin d'une période de 3 mois exactement : 01/01 -> 31/03, 15/02 -> 14/05
    public static LocalDate finPeriode(LocalDate debut) {
        return debut.plusMonths(3).minusDays(1);
    }

    // Si une date de fin est saisie, la période doit durer exactement 3 mois
    public static void verifierTroisMois(LocalDate debut, LocalDate fin) throws ImpotException {
        LocalDate attendue = finPeriode(debut);
        if (!fin.equals(attendue)) {
            throw new ImpotException("La période doit durer exactement 3 mois : pour le " + debut
                    + ", la date de fin attendue est le " + attendue);
        }
    }

    // ---------- Lecture ----------

    // Transforme la ligne courante du ResultSet en Imposition
    public static Imposition depuis(ResultSet rs) throws SQLException, ImpotException {
        return new Imposition(rs.getString("id_imposition"), rs.getString("id_batiment"),
                rs.getDouble("impot"), rs.getDate("debut"), rs.getDate("fin"));
    }

    // L'imposition "en cours" d'un bâtiment pour la période : celle qui n'est pas invalide.
    // Elle est soit en attente, soit valide. Retourne null s'il n'y en a pas.
    public static Imposition getCourante(Connection conn, String idBatiment, Date debut, Date fin) throws SQLException, ImpotException {
        String sql = "select id_imposition, id_batiment, impot, debut, fin from imposition i "
                + "where i.id_batiment = ? and i.debut = ? and i.fin = ? "
                + "and not exists (select 1 from imposition_invalide x where x.id_imposition = i.id_imposition)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, idBatiment);
            ps.setDate(2, debut);
            ps.setDate(3, fin);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return depuis(rs);
                }
                return null;
            }
        }
    }

    // ---------- Calcul : on ne supprime jamais, l'ancienne imposition devient invalide ----------

    public static void insertionImposition(Connection conn, Batiment[] batiments, Date debut, Date fin) throws ImpotException {
        if (conn == null) {
            throw new ImpotException("Connexion nulle : opération impossible");
        }
        if (batiments == null || batiments.length == 0) {
            throw new ImpotException("Aucun bâtiment à calculer");
        }
        String sql = "insert into imposition(id_imposition, id_batiment, impot, debut, fin) "
                + "values ('IMP' || seq_imposition.nextval, ?, ?, ?, ?)";
        boolean autoCommit = true;
        try {
            autoCommit = conn.getAutoCommit();
            conn.setAutoCommit(false);
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                for (Batiment b : batiments) {
                    // 1. l'ancienne imposition de la même période (valide ou en attente) devient invalide
                    Imposition ancienne = getCourante(conn, b.getId(), debut, fin);
                    if (ancienne != null) {
                        ValidationImposition.marquerInvalide(conn, ancienne.getId());
                    }
                    // 2. la nouvelle imposition est enregistrée (en attente de validation)
                    ps.setString(1, b.getId());
                    ps.setDouble(2, b.calculerImpot());
                    ps.setDate(3, debut);
                    ps.setDate(4, fin);
                    ps.executeUpdate();
                }
            }
            conn.commit();
        } catch (SQLException e) {
            ValidationImposition.annuler(conn);
            throw new ImpotException("Enregistrement des impositions impossible : " + e.getMessage(), null, e);
        } catch (ImpotException e) {
            ValidationImposition.annuler(conn);
            throw e;
        } finally {
            ValidationImposition.restaurerAutoCommit(conn, autoCommit);
        }
    }
}