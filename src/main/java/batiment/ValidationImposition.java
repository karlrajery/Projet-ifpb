package batiment;

import exception.ImpotException;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import java.util.Vector;

// Gère les tables imposition_valide et imposition_invalide.
// Règles : on ne supprime jamais de ligne ; une imposition déjà valide n'est plus modifiée par la validation ;
// une imposition est "valide" si elle est dans imposition_valide et pas dans imposition_invalide.
public class ValidationImposition {
    private String id;
    private String idImposition;
    private String dateValidation;

    public String getId() {
        return this.id;
    }

    public String getIdImposition() {
        return this.idImposition;
    }

    public String getDateValidation() {
        return this.dateValidation;
    }

    public void setId(String id) {
        this.id = id;
    }

    public void setIdImposition(String idImposition) {
        this.idImposition = idImposition;
    }

    public void setDateValidation(String dateValidation) {
        this.dateValidation = dateValidation;
    }

    // ---------- Vérification des tables valide / invalide ----------

    private static boolean existe(Connection conn, String table, String idImposition) throws SQLException {
        String sql = "select count(*) from " + table + " where id_imposition = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, idImposition);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1) > 0;
            }
        }
    }

    public static boolean estValide(Connection conn, String idImposition) throws SQLException {
        return existe(conn, "imposition_valide", idImposition);
    }

    public static boolean estInvalide(Connection conn, String idImposition) throws SQLException {
        return existe(conn, "imposition_invalide", idImposition);
    }

    // ---------- Écriture (insertions uniquement) ----------

    public static void marquerValide(Connection conn, String idImposition) throws SQLException {
        String sql = "insert into imposition_valide(id_imposition_valide, id_imposition, date_validation) "
                + "values ('VAL' || seq_imposition_valide.nextval, ?, sysdate)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, idImposition);
            ps.executeUpdate();
        }
    }

    public static void marquerInvalide(Connection conn, String idImposition) throws SQLException {
        String sql = "insert into imposition_invalide(id_imposition_invalide, id_imposition, date_invalidation) "
                + "values ('INV' || seq_imposition_invalide.nextval, ?, sysdate)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, idImposition);
            ps.executeUpdate();
        }
    }

    // ---------- Validation d'une période ----------

    // idsChoisis == null : tous les bâtiments sont validés.
    // Sinon : les bâtiments choisis sont validés, les autres deviennent invalides.
    // Une imposition déjà valide n'est pas touchée.
    // Retourne {nombre validées, nombre invalidées}.
    public static int[] valider(Connection conn, Batiment[] batiments, Date debut, Date fin, String[] idsChoisis) throws ImpotException {
        if (conn == null) {
            throw new ImpotException("Connexion nulle : opération impossible");
        }
        Set<String> choisis = null;
        if (idsChoisis != null) {
            choisis = new HashSet<String>(Arrays.asList(idsChoisis));
        }
        int nbValides = 0;
        int nbInvalides = 0;
        boolean autoCommit = true;
        try {
            autoCommit = conn.getAutoCommit();
            conn.setAutoCommit(false);
            for (Batiment b : batiments) {
                Imposition courante = Imposition.getCourante(conn, b.getId(), debut, fin);
                if (courante == null || estValide(conn, courante.getId())) {
                    continue;
                }
                if (choisis == null || choisis.contains(b.getId())) {
                    marquerValide(conn, courante.getId());
                    nbValides++;
                } else {
                    marquerInvalide(conn, courante.getId());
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

    // ---------- Listes affichées ----------

    public static Vector<Imposition> getValides(Connection conn, Date debut, Date fin) throws ImpotException {
        String sql = "select i.id_imposition, i.id_batiment, i.impot, i.debut, i.fin, "
                + "to_char(v.date_validation, 'DD/MM/YYYY HH24:MI') as date_statut "
                + "from imposition i join imposition_valide v on v.id_imposition = i.id_imposition "
                + "where i.debut = ? and i.fin = ? "
                + "and not exists (select 1 from imposition_invalide x where x.id_imposition = i.id_imposition) "
                + "order by i.id_batiment";
        return lister(conn, sql, debut, fin);
    }

    public static Vector<Imposition> getInvalides(Connection conn, Date debut, Date fin) throws ImpotException {
        String sql = "select i.id_imposition, i.id_batiment, i.impot, i.debut, i.fin, "
                + "to_char(x.date_invalidation, 'DD/MM/YYYY HH24:MI') as date_statut "
                + "from imposition i join imposition_invalide x on x.id_imposition = i.id_imposition "
                + "where i.debut = ? and i.fin = ? "
                + "order by i.id_batiment, i.id_imposition";
        return lister(conn, sql, debut, fin);
    }

    private static Vector<Imposition> lister(Connection conn, String sql, Date debut, Date fin) throws ImpotException {
        if (conn == null) {
            throw new ImpotException("Connexion nulle : opération impossible");
        }
        Vector<Imposition> liste = new Vector<Imposition>();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDate(1, debut);
            ps.setDate(2, fin);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Imposition imposition = Imposition.depuis(rs);
                    imposition.setDateStatut(rs.getString("date_statut"));
                    liste.add(imposition);
                }
            }
        } catch (SQLException e) {
            throw new ImpotException("Lecture des impositions impossible : " + e.getMessage(), null, e);
        }
        return liste;
    }

    // ---------- Gestion de la transaction ----------

    static void annuler(Connection conn) {
        try {
            conn.rollback();
        } catch (SQLException e) {
            System.err.println("Annulation (rollback) impossible : " + e.getMessage());
        }
    }

    static void restaurerAutoCommit(Connection conn, boolean autoCommit) {
        try {
            conn.setAutoCommit(autoCommit);
        } catch (SQLException e) {
            System.err.println("Restauration de l'autoCommit impossible : " + e.getMessage());
        }
    }
}