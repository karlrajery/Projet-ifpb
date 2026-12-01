package batiment;

import exception.ImpotException;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Vector;

public class Imposition {
    private String id;
    private String idBatiment;
    private double impot;
    private Date debut;
    private Date fin;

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

    private static void verifierConnexion(Connection conn) throws ImpotException {
        if (conn == null) {
            throw new ImpotException("Connexion nulle : opération impossible");
        }
    }

    private static void verifierPeriode(Date debut, Date fin) throws ImpotException {
        if (debut == null || fin == null) {
            throw new ImpotException("Les dates de début et de fin sont obligatoires");
        }
        if (fin.before(debut)) {
            throw new ImpotException("La date de fin doit être après la date de début");
        }
    }

    private static boolean estVide(String valeur) {
        return valeur == null || valeur.isEmpty();
    }

    private static void annuler(Connection conn) {
        try {
            conn.rollback();
        } catch (SQLException e) {
            System.err.println("Annulation (rollback) impossible : " + e.getMessage());
        }
    }

    private static void restaurerAutoCommit(Connection conn, boolean autoCommit) {
        try {
            conn.setAutoCommit(autoCommit);
        } catch (SQLException e) {
            System.err.println("Restauration de l'autoCommit impossible : " + e.getMessage());
        }
    }

    private static Imposition depuisResultSet(ResultSet rs) throws SQLException, ImpotException {
        Imposition i = new Imposition();
        i.setId(rs.getString("id_imposition"));
        i.setIdBatiment(rs.getString("id_batiment"));
        i.setImpot(rs.getDouble("impot"));
        i.setDebut(rs.getDate("debut"));
        i.setFin(rs.getDate("fin"));
        return i;
    }

    private static Vector<Imposition> lirePeriode(Connection conn, String sql, Date debut, Date fin, String idZone) throws SQLException, ImpotException {
        Vector<Imposition> liste = new Vector<Imposition>();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDate(1, debut);
            ps.setDate(2, fin);
            if (idZone != null) {
                ps.setString(3, idZone);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    liste.add(depuisResultSet(rs));
                }
            }
        }
        return liste;
    }

    private static String sousRequeteZone(String idQuartier, String idCommune) {
        if (!estVide(idQuartier)) {
            return "select id_batiment from batiment where id_quartier = ?";
        }
        if (!estVide(idCommune)) {
            return "select b.id_batiment from batiment b "
                    + "join quartier q on q.id_quartier = b.id_quartier "
                    + "where q.id_commune = ?";
        }
        return null;
    }

    private static String identifiantZone(String idQuartier, String idCommune) {
        if (!estVide(idQuartier)) {
            return idQuartier;
        }
        if (!estVide(idCommune)) {
            return idCommune;
        }
        return null;
    }

    private static String filtre(String alias, String sousRequete) {
        if (sousRequete == null) {
            return "";
        }
        return " and " + alias + ".id_batiment in (" + sousRequete + ")";
    }

    private static boolean existe(Connection conn, String table, String colonne, String id) throws SQLException {
        String sql = "select count(*) from " + table + " where " + colonne + " = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1) > 0;
            }
        }
    }

    private static void verifierZone(Connection conn, String idQuartier, String idCommune) throws SQLException, ImpotException {
        if (!estVide(idQuartier) && !existe(conn, "quartier", "id_quartier", idQuartier)) {
            throw new ImpotException("Quartier introuvable", idQuartier);
        }
        if (!estVide(idCommune) && !existe(conn, "commune", "id_commune", idCommune)) {
            throw new ImpotException("Commune introuvable", idCommune);
        }
    }

    public static Vector<Imposition> getAllImpositions(Connection conn) throws ImpotException {
        verifierConnexion(conn);
        Vector<Imposition> liste = new Vector<Imposition>();
        String sql = "select id_imposition, id_batiment, impot, debut, fin "
                + "from imposition order by debut desc, id_batiment";
        try (PreparedStatement ps = conn.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                liste.add(depuisResultSet(rs));
            }
        } catch (SQLException e) {
            throw new ImpotException("Lecture des impositions impossible : " + e.getMessage(), null, e);
        }
        return liste;
    }

    private static Vector<Imposition> getAllLiees(Connection conn, String table, Date debut, Date fin) throws ImpotException {
        verifierConnexion(conn);
        verifierPeriode(debut, fin);
        String sql = "select i.id_imposition, i.id_batiment, i.impot, i.debut, i.fin "
                + "from imposition i "
                + "join " + table + " t on t.id_imposition = i.id_imposition "
                + "where i.debut = ? and i.fin = ? "
                + "order by i.id_batiment, i.id_imposition";
        try {
            return lirePeriode(conn, sql, debut, fin, null);
        } catch (SQLException e) {
            throw new ImpotException("Lecture des impositions (" + table + ") impossible : " + e.getMessage(), null, e);
        }
    }

    public static Vector<Imposition> getAllImpositionsValide(Connection conn, Date debut, Date fin) throws ImpotException {
        return getAllLiees(conn, "imposition_valide", debut, fin);
    }

    public static Vector<Imposition> getAllImpositionsInvalide(Connection conn, Date debut, Date fin) throws ImpotException {
        return getAllLiees(conn, "imposition_invalide", debut, fin);
    }

    private static Vector<Imposition> getNonInvalides(Connection conn, Date debut, Date fin, String sousRequete, String idZone) throws SQLException, ImpotException {
        String sql = "select i.id_imposition, i.id_batiment, i.impot, i.debut, i.fin "
                + "from imposition i "
                + "where i.debut = ? and i.fin = ?"
                + filtre("i", sousRequete)
                + " and not exists (select 1 from imposition_invalide x "
                + "where x.id_imposition = i.id_imposition) "
                + "order by i.id_batiment";
        return lirePeriode(conn, sql, debut, fin, idZone);
    }

    private static boolean estValide(Connection conn, String idImposition) throws SQLException {
        return existe(conn, "imposition_valide", "id_imposition", idImposition);
    }

    private static void lier(Connection conn, String table, String colonne, String sequence, String prefixe, String idImposition) throws SQLException {
        String sql = "insert into " + table + "(" + colonne + ", id_imposition) "
                + "values ('" + prefixe + "' || " + sequence + ".nextval, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, idImposition);
            ps.executeUpdate();
        }
    }

    private static void marquerValide(Connection conn, String idImposition) throws SQLException {
        lier(conn, "imposition_valide", "id_imposition_valide", "seq_imposition_valide", "VAL", idImposition);
    }

    private static void marquerInvalide(Connection conn, String idImposition) throws SQLException {
        lier(conn, "imposition_invalide", "id_imposition_invalide", "seq_imposition_invalide", "INV", idImposition);
    }

    private static void supprimerValide(Connection conn, String idImposition) throws SQLException {
        String sql = "delete from imposition_valide where id_imposition = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, idImposition);
            ps.executeUpdate();
        }
    }

    private static void invaliderAnciennes(Connection conn, Date debut, Date fin, String idQuartier, String idCommune) throws SQLException, ImpotException {
        Vector<Imposition> anciennes = getNonInvalides(conn, debut, fin, sousRequeteZone(idQuartier, idCommune), identifiantZone(idQuartier, idCommune));
        for (Imposition a : anciennes) {
            supprimerValide(conn, a.getId());
            marquerInvalide(conn, a.getId());
        }
    }

    public static void insertionImposition(Connection conn, Batiment[] batiments, Date debut, Date fin, String idQuartier, String idCommune) throws ImpotException {
        verifierConnexion(conn);
        verifierPeriode(debut, fin);
        if (batiments == null || batiments.length == 0) {
            throw new ImpotException("Aucun bâtiment à calculer");
        }
        String sql = "insert into imposition(id_imposition, id_batiment, impot, debut, fin) "
                + "values ('IMP' || seq_imposition.nextval, ?, ?, ?, ?)";
        boolean autoCommit = true;
        try {
            autoCommit = conn.getAutoCommit();
            conn.setAutoCommit(false);
            invaliderAnciennes(conn, debut, fin, idQuartier, idCommune);
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                for (Batiment bat : batiments) {
                    ps.setString(1, bat.getId());
                    ps.setDouble(2, bat.calculerImpot());
                    ps.setDate(3, debut);
                    ps.setDate(4, fin);
                    ps.addBatch();
                }
                ps.executeBatch();
            }
            conn.commit();
        } catch (SQLException e) {
            annuler(conn);
            throw new ImpotException("Enregistrement des impositions impossible : " + e.getMessage(), null, e);
        } catch (ImpotException e) {
            annuler(conn);
            throw e;
        } finally {
            restaurerAutoCommit(conn, autoCommit);
        }
    }

    public static int validerImpositions(Connection conn, Date debut, Date fin, String idQuartier, String idCommune) throws ImpotException {
        return validerImpositions(conn, debut, fin, idQuartier, idCommune, null)[0];
    }

    // idBatiments == null : toute la zone est validée.
    // Sinon : les bâtiments cochés sont validés, les autres de la zone deviennent invalides.
    // Retourne {nombre validées, nombre invalidées}.
    public static int[] validerImpositions(Connection conn, Date debut, Date fin, String idQuartier, String idCommune, String[] idBatiments) throws ImpotException {
        verifierConnexion(conn);
        verifierPeriode(debut, fin);
        String sousRequete = sousRequeteZone(idQuartier, idCommune);
        String idZone = identifiantZone(idQuartier, idCommune);

        boolean autoCommit = true;
        try {
            autoCommit = conn.getAutoCommit();
            conn.setAutoCommit(false);

            verifierZone(conn, idQuartier, idCommune);
            Vector<Imposition> valables = getNonInvalides(conn, debut, fin, sousRequete, idZone);
            if (valables.isEmpty()) {
                return new int[] { 0, 0 };
            }
            java.util.Set<String> choisis = idBatiments == null ? null
                    : new java.util.HashSet<String>(java.util.Arrays.asList(idBatiments));
            int nbValides = 0;
            int nbInvalides = 0;
            for (Imposition v : valables) {
                if (choisis == null || choisis.contains(v.getIdBatiment())) {
                    if (!estValide(conn, v.getId())) {
                        marquerValide(conn, v.getId());
                    }
                    nbValides++;
                } else {
                    supprimerValide(conn, v.getId());
                    marquerInvalide(conn, v.getId());
                    nbInvalides++;
                }
            }
            conn.commit();
            return new int[] { nbValides, nbInvalides };
        } catch (SQLException e) {
            annuler(conn);
            throw new ImpotException("Validation des impositions impossible : " + e.getMessage(), null, e);
        } catch (ImpotException e) {
            annuler(conn);
            throw e;
        } finally {
            restaurerAutoCommit(conn, autoCommit);
        }
    }

    public String toString() {
        return "Imposition : { id = " + this.id + " , batiment = " + this.idBatiment + " , impot = " + this.impot + " }";
    }
}