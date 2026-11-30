package batiment;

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
    public void setId(String id) {
        this.id = id;
    }
    public String getIdBatiment() {
        return this.idBatiment;
    }
    public void setIdBatiment(String idBatiment) {
        this.idBatiment = idBatiment;
    }
    public double getImpot() {
        return this.impot;
    }
    public void setImpot(double impot) {
        this.impot = impot;
    }
    public Date getDebut() {
        return this.debut;
    }
    public void setDebut(Date debut) {
        this.debut = debut;
    }
    public Date getFin() {
        return this.fin;
    }
    public void setFin(Date fin) {
        this.fin = fin;
    }

    public Imposition() {
    }

    private static Imposition depuisResultSet(ResultSet rs) throws SQLException {
        Imposition i = new Imposition();
        i.setId(rs.getString("id_imposition"));
        i.setIdBatiment(rs.getString("id_batiment"));
        i.setImpot(rs.getDouble("impot"));
        i.setDebut(rs.getDate("debut"));
        i.setFin(rs.getDate("fin"));
        return i;
    }

    private static Vector<Imposition> lirePeriode(Connection conn, String sql, Date debut, Date fin, String idZone) throws SQLException {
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

    private static boolean contientId(Vector<Imposition> liste, String id) {
        for (Imposition i : liste) {
            if (i.getId().equals(id)) {
                return true;
            }
        }
        return false;
    }

    private static String sousRequeteZone(String idQuartier, String idCommune) {
        if (idQuartier != null && !idQuartier.isEmpty()) {
            return "select id_batiment from batiment where id_quartier = ?";
        }
        if (idCommune != null && !idCommune.isEmpty()) {
            return "select b.id_batiment from batiment b "
                    + "join quartier q on q.id_quartier = b.id_quartier "
                    + "where q.id_commune = ?";
        }
        return null;
    }

    private static String identifiantZone(String idQuartier, String idCommune) {
        if (idQuartier != null && !idQuartier.isEmpty()) {
            return idQuartier;
        }
        if (idCommune != null && !idCommune.isEmpty()) {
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

    public static Vector<Imposition> getAllImpositions(Connection conn) throws SQLException {
        Vector<Imposition> liste = new Vector<Imposition>();
        String sql = "select id_imposition, id_batiment, impot, debut, fin "
                + "from imposition order by debut desc, id_batiment";
        try (PreparedStatement ps = conn.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                liste.add(depuisResultSet(rs));
            }
        }
        return liste;
    }

    // public static Vector<Imposition> getAllImpositionsValide(Connection conn) throws SQLException {
    //     Vector<Imposition> liste = new Vector<Imposition>();
    //     String sql = "select id_imposition, id_batiment, impot, debut, fin "
    //             + "from imposition_valide order by debut desc, id_batiment";
    //     try (PreparedStatement ps = conn.prepareStatement(sql);
    //             ResultSet rs = ps.executeQuery()) {
    //         while (rs.next()) {
    //             liste.add(depuisResultSet(rs));
    //         }
    //     }
    //     return liste;
    // }

    // public static Vector<Imposition> getAllImpositionsInvalide(Connection conn) throws SQLException {
    //     Vector<Imposition> liste = new Vector<Imposition>();
    //     String sql = "select id_imposition, id_batiment, impot, debut, fin "
    //             + "from imposition_invalide order by debut desc, id_batiment";
    //     try (PreparedStatement ps = conn.prepareStatement(sql);
    //             ResultSet rs = ps.executeQuery()) {
    //         while (rs.next()) {
    //             liste.add(depuisResultSet(rs));
    //         }
    //     }
    //     return liste;
    // }

    private static Vector<Imposition> getDernieres(Connection conn, Date debut, Date fin, String sousRequete, String idZone) throws SQLException {
        String sql = "select i.id_imposition, i.id_batiment, i.impot, i.debut, i.fin "
                + "from imposition i "
                + "where i.debut = ? and i.fin = ?"
                + filtre("i", sousRequete)
                + " and to_number(substr(i.id_imposition, 4)) = ("
                + "select max(to_number(substr(j.id_imposition, 4))) from imposition j "
                + "where j.id_batiment = i.id_batiment and j.debut = i.debut and j.fin = i.fin) "
                + "order by i.id_batiment";
        return lirePeriode(conn, sql, debut, fin, idZone);
    }

    private static Vector<Imposition> getValides(Connection conn, Date debut, Date fin, String sousRequete, String idZone) throws SQLException {
        String sql = "select v.id_imposition, v.id_batiment, v.impot, v.debut, v.fin "
                + "from imposition_valide v "
                + "where v.debut = ? and v.fin = ?"
                + filtre("v", sousRequete);
        return lirePeriode(conn, sql, debut, fin, idZone);
    }

    private static void inserer(Connection conn, String table,String colonne, Imposition i) throws SQLException {
        String sql = "insert into " + table + "("+ colonne + ",id_imposition) "
                + "values (?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, i.getId());
            ps.setString(2, i.getIdBatiment());
            ps.setDouble(3, i.getImpot());
            ps.setDate(4, i.getDebut());
            ps.setDate(5, i.getFin());
            ps.executeUpdate();
        }
    }

    private static void supprimerValide(Connection conn, Imposition i) throws SQLException {
        String sql = "delete from imposition_valide where id_imposition = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, i.getId());
            ps.executeUpdate();
        }
    }

    private static void passerEnInvalide(Connection conn, Imposition i) throws SQLException {
        inserer(conn, "imposition_invalide","id_imposition_invalide", i);
        supprimerValide(conn, i);
    }

    public static void insertionImposition(Connection conn, Batiment[] batiments, Date debut, Date fin) throws SQLException {
        String sql = "insert into imposition(id_imposition, id_batiment, impot, debut, fin) "
                + "values ('IMP' || seq_imposition.nextval, ?, ?, ?, ?)";
        boolean autoCommit = conn.getAutoCommit();
        try {
            conn.setAutoCommit(false);
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                for (Batiment bat : batiments) {
                    ps.setString(1, bat.getId());
                    ps.setDouble(2, bat.calculerImpot());
                    ps.setDate(3, debut);
                    ps.setDate(4, fin);
                    ps.addBatch();
                }
                ps.executeBatch();
                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        } finally {
            conn.setAutoCommit(autoCommit);
        }
    }

    public static int validerImpositions(Connection conn, Date debut, Date fin, String idQuartier, String idCommune) throws SQLException {
        String sousRequete = sousRequeteZone(idQuartier, idCommune);
        String idZone = identifiantZone(idQuartier, idCommune);

        boolean autoCommit = conn.getAutoCommit();
        try {
            conn.setAutoCommit(false);

            Vector<Imposition> dernieres = getDernieres(conn, debut, fin, sousRequete, idZone);
            if (dernieres.isEmpty()) {
                return 0;
            }
            Vector<Imposition> valides = getValides(conn, debut, fin, sousRequete, idZone);

            for (Imposition v : valides) {
                if (!contientId(dernieres, v.getId())) {
                    passerEnInvalide(conn, v);
                }
            }
            for (Imposition d : dernieres) {
                if (!contientId(valides, d.getId())) {
                    inserer(conn, "imposition_valide","id_imposition_valide", d);
                }
            }
            conn.commit();
            return dernieres.size();
        } catch (SQLException e) {
            conn.rollback();
            throw e;
        } finally {
            conn.setAutoCommit(autoCommit);
        }
    }
}