package mapping;

import exception.ImpotException;
import java.lang.reflect.Array;
import java.lang.reflect.Field;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class Mapping {
    private String id;
    private String nomTable;
    private String nomSeq;
    private String debutPk;
    private String nomclasseFille = null;
    private String nomIdTableFille = null ;
    private Mapping[] filles = null;


    public String getNomclasseFille() {
        return nomclasseFille;
    }

    public void setNomclasseFille(String nomclasseFille) {
        this.nomclasseFille = nomclasseFille;
    }

    public String getNomIdTableFille() {
        return nomIdTableFille;
    }

    public void setNomIdTableFille(String nomIdTableFille) {
        this.nomIdTableFille = nomIdTableFille;
    }

    public Mapping[] getFilles() {
        return filles;
    }

    public void setFilles(Mapping[] filles) {
        this.filles = filles;
    }

    public Mapping() {
    }

    public Mapping(String nomTable, String nomSeq, String debutPk) {
        this.nomTable = nomTable;
        this.nomSeq = nomSeq;
        this.debutPk = debutPk;
    }

    public Mapping(String nomTable, String nomSeq, String debutPk, String nomclasseFille, String nomIdTableFille) {
        this.nomTable = nomTable;
        this.nomSeq = nomSeq;
        this.debutPk = debutPk;
        this.nomclasseFille = nomclasseFille;
        this.nomIdTableFille = nomIdTableFille;
    }

    public String getId() {
        return this.id;
    }
    public String getNomTable() {
        return this.nomTable;
    }
    public String getNomSeq() {
        return this.nomSeq;
    }
    public String getDebutPk() {
        return this.debutPk;
    }

    public void setId(String id) throws ImpotException {
        if (id == null || id.isBlank()) {
            throw new ImpotException("L'identifiant null ou vide est invalide !", this);
        }
        this.id = id;
    }
    public void setNomTable(String nomTable) {
        this.nomTable = nomTable;
    }
    public void setNomSeq(String nomSeq) {
        this.nomSeq = nomSeq;
    }
    public void setDebutPk(String debutPk) {
        this.debutPk = debutPk;
    }

    protected List<String> champsIgnores() {
        return List.of();
    }

    public int getNextvalSeq(Connection conn) throws ImpotException {
        String sql = "select " + this.nomSeq + ".nextval from dual";
        try (PreparedStatement ps = conn.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            rs.next();
            return rs.getInt(1);
        } catch (SQLException e) {
            throw new ImpotException("Séquence : " + e.getMessage(), this, e);
        }
    }

    public void construirePk(Connection conn) throws ImpotException {
        this.setId(this.debutPk + this.getNextvalSeq(conn));
    }

        public void update(Connection conn) throws ImpotException {
        List<Object> valeurs = this.valeurs();
        String sql = "select * from " + this.nomTable + " where 1 = 0";
        try (PreparedStatement ps = conn.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            ResultSetMetaData colonnes = rs.getMetaData();
            this.verifier(colonnes);
            sql = "update " + this.nomTable + " set ";
            for (int i = 2; i <= colonnes.getColumnCount(); i++) {
                if (i > 2) {
                    sql += ", ";
                }
                sql += colonnes.getColumnName(i) + " = ?";
            }
        } catch (SQLException e) {
            throw new ImpotException("Update : " + e.getMessage(), this, e);
        }
        sql += " where " + this.colonnePk() + " = ?";
        valeurs.add(this.id);
        if (this.executer(conn, sql, valeurs) == 0) {
            throw new ImpotException("Aucune ligne à modifier pour l'id " + this.id, this);
        }
    }

    public void remove(Connection conn) throws ImpotException {
        if (this.nomTable.startsWith("imposition")) {
            throw new ImpotException("Une imposition n'est jamais supprimée", this);
        }
        String sql = "delete from " + this.nomTable + " where " + this.colonnePk() + " = ?";
        this.executer(conn, sql, List.of(this.id));
    }

    public void find(Connection conn, boolean tabFind) throws ImpotException {
        String sql = "select * from " + this.nomTable + " where " + this.colonnePk() + " = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, this.id);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    throw new ImpotException("Aucune ligne pour l'id " + this.id, this);
                }
                this.remplir(rs);
            }
            if (tabFind) {
                this.completerFilles(conn);
            }
        } catch (SQLException | ReflectiveOperationException e) {
            throw new ImpotException("Find : " + e.getMessage(), this, e);
        }
    }

    public static Mapping[] findAll(Mapping map, Connection conn) throws ImpotException {
        String sql = "select * from " + map.nomTable + " order by " + map.colonnePk();
        List<Object> liste = new ArrayList<Object>();
        try (PreparedStatement ps = conn.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Mapping ligne = map.getClass().getDeclaredConstructor().newInstance();
                ligne.remplir(rs);
                liste.add(ligne);
            }
        } catch (SQLException | ReflectiveOperationException e) {
            throw new ImpotException("FindAll : " + e.getMessage(), map, e);
        }
        return liste.toArray((Mapping[]) Array.newInstance(map.getClass(), 0));
    }

    private void findTableau(Connection conn, Field champ) throws ImpotException, SQLException, ReflectiveOperationException {
        Class<?> type = champ.getType().getComponentType();
        Mapping modele = (Mapping) type.getDeclaredConstructor().newInstance();
        String sql = "select * from " + modele.nomTable + " where " + this.colonnePk() + " = ?";
        List<Object> lignes = new ArrayList<Object>();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, this.id);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Mapping ligne = (Mapping) type.getDeclaredConstructor().newInstance();
                    ligne.remplir(rs);
                    lignes.add(ligne);
                }
            }
        }
        champ.set(this, lignes.toArray((Object[]) Array.newInstance(type, 0)));
    }

    private List<Field> champs(boolean enfants) {
        List<Field> liste = new ArrayList<Field>();
        for (Field f : this.getClass().getDeclaredFields()) {
            if (this.champsIgnores().contains(f.getName())) {
                continue;
            }
            boolean estEnfant = f.getType().isArray() && Mapping.class.isAssignableFrom(f.getType().getComponentType());
            if (enfants && estEnfant) {
                f.setAccessible(true);
                liste.add(f);
            }
            if (!enfants && this.prim(f.getType())) {
                f.setAccessible(true);
                liste.add(f);
            }
        }
        return liste;
    }

    public void inserer(Connection conn) throws ImpotException {
        if (this.id == null) {
            this.construirePk(conn);
        }
        List<Object> valeurs = this.valeurs();
        String sql = "insert into " + this.nomTable + " values (?";
        for (int i = 0; i < valeurs.size(); i++) {
            sql += ", ?";
        }
        sql += ")";
        valeurs.add(0, this.id);
        this.executer(conn, sql, valeurs);
    }

    public void find(Connection conn) throws ImpotException {
        this.find(conn, false);
    }

    private void remplir(ResultSet rs) throws ImpotException, SQLException, ReflectiveOperationException {
        this.verifier(rs.getMetaData());
        this.id = rs.getString(1);
        int i = 2;
        for (Field champ : this.champs(false)) {
            if (champ.getType() == int.class) {
                champ.set(this, rs.getInt(i));
            } else if (champ.getType() == double.class) {
                champ.set(this, rs.getDouble(i));
            } else if (champ.getType() == java.sql.Date.class) {
                champ.set(this, rs.getDate(i));
            } else {
                champ.set(this, rs.getObject(i));
            }
            i++;
        }
    }

    private boolean prim(Class<?> type){
        return type.isPrimitive() || type == String.class || type == Boolean.class || Number.class.isAssignableFrom(type) || java.util.Date.class.isAssignableFrom(type);
    }

    private List<Object> valeurs() throws ImpotException {
        List<Object> valeurs = new ArrayList<Object>();
        try {
            for (Field champ : this.champs(false)) {
                valeurs.add(champ.get(this));
            }
        } catch (IllegalAccessException e) {
            throw new ImpotException("Lecture des champs : " + e.getMessage(), this, e);
        }
        return valeurs;
    }

    private int executer(Connection conn, String sql, List<Object> valeurs) throws ImpotException {
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            for (int i = 0; i < valeurs.size(); i++) {
                if (valeurs.get(i) == null) {
                    ps.setNull(i + 1, Types.VARCHAR);
                } else {
                    ps.setObject(i + 1, valeurs.get(i));
                }
            }
            return ps.executeUpdate();
        } catch (SQLException e) {
            throw new ImpotException("Requête : " + e.getMessage(), this, e);
        }
    }

    private void verifier(ResultSetMetaData colonnes) throws ImpotException, SQLException {
        if (colonnes.getColumnCount() != this.champs(false).size() + 1) {
            throw new ImpotException("Les champs ne correspondent pas aux colonnes de " + this.nomTable, this);
        }
    }

    private String colonnePk() {
        return "id_" + this.nomTable;
    }

    private String[] nomsColonnes(Connection conn) throws ImpotException {
        String sql = "select * from " + this.nomTable + " where 1 = 0";
        try (PreparedStatement ps = conn.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            ResultSetMetaData colonnes = rs.getMetaData();
            this.verifier(colonnes);
            String[] noms = new String[colonnes.getColumnCount()];
            for (int i = 0; i < noms.length; i++) {
                noms[i] = colonnes.getColumnName(i + 1);
            }
            return noms;
        } catch (SQLException e) {
            throw new ImpotException("Lecture des colonnes de " + this.nomTable + " : " + e.getMessage(), this, e);
        }
    }


    private String creerWhere(Connection conn, List<Object> valeurs) throws ImpotException {
        String[] colonnes = this.nomsColonnes(conn);
        String where = " where 1 = 1";
        if (this.id != null) {
            where += " and " + colonnes[0] + " = ?";
            valeurs.add(this.id);
        }
        List<Field> champs = this.champs(false);
        try {
            for (int i = 0; i < champs.size(); i++) {
                Object valeur = champs.get(i).get(this);
                if (valeur != null && !champs.get(i).getType().isPrimitive()) {
                    where += " and " + colonnes[i + 1] + " = ?";
                    valeurs.add(valeur);
                }
            }
        } catch (IllegalAccessException e) {
            throw new ImpotException("Lecture des champs : " + e.getMessage(), this, e);
        }
        return where;
    }

    public Mapping[] findAll(Connection conn) throws ImpotException {
        List<Object> valeurs = new ArrayList<Object>();
        String sql = "select * from " + this.nomTable + this.creerWhere(conn, valeurs) + " order by " + this.colonnePk();
        List<Object> lignes = new ArrayList<Object>();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            for (int i = 0; i < valeurs.size(); i++) {
                ps.setObject(i + 1, valeurs.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Mapping ligne = this.getClass().getDeclaredConstructor().newInstance();
                    ligne.remplir(rs);
                    lignes.add(ligne);
                }
            }
        } catch (SQLException | ReflectiveOperationException e) {
            throw new ImpotException("findAll dans " + this.nomTable + " : " + e.getMessage(), this, e);
        }
        return lignes.toArray((Mapping[]) Array.newInstance(this.getClass(), 0));
    }

    public int supprimerAll(Connection conn) throws ImpotException {
        if (this.nomTable.startsWith("imposition")) {
            throw new ImpotException("Une imposition n'est jamais supprimée", this);
        }
        List<Object> valeurs = new ArrayList<Object>();
        String sql = "delete from " + this.nomTable + this.creerWhere(conn, valeurs);
        return this.executer(conn, sql, valeurs);
    }


    private String echapper(Object valeur) {
        if (valeur == null) {
            return "";
        }
        return valeur.toString().replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;");
    }

    private String genererTableau() throws ImpotException {
        StringBuilder html = new StringBuilder();
        html.append("<table border=\"1\" cellpadding=\"4\">");
        html.append("<tr><th>Attribut</th><th>Valeur</th></tr>");
        html.append("<tr><td>id</td><td>").append(this.echapper(this.id)).append("</td></tr>");
        try {
            for (Field champ : this.champs(false)) {
                html.append("<tr><td>").append(this.echapper(champ.getName())).append("</td>");
                html.append("<td>").append(this.echapper(champ.get(this))).append("</td></tr>");
            }
        } catch (IllegalAccessException e) {
            throw new ImpotException("Lecture des champs : " + e.getMessage(), this, e);
        }
        html.append("</table>");
        return html.toString();
    }

    public String genererHtmlAffichage() throws ImpotException {
        StringBuilder html = new StringBuilder();
        html.append("<h2>").append(this.echapper(this.getClass().getSimpleName())).append("</h2>");
        html.append(this.genererTableau());
        if (this.filles != null && this.filles.length > 0) {
            html.append("<h3>").append(this.echapper(this.filles[0].getClass().getSimpleName()));
            html.append(" (").append(this.filles.length).append(")</h3>");
            for (Mapping fille : this.filles) {
                html.append(fille.genererTableau()).append("<br>");
            }
        }
        return html.toString();
    }

    public Class<?> findClass(String fille){
        String nom = fille;
        if (!nom.contains(".")) {
            nom = this.getClass().getPackageName() + "." + nom;
        }
        try {
            return Class.forName(nom);
        } catch (ClassNotFoundException e) {
            throw new RuntimeException("Classe fille non trouvée : " + nom, e);
        }
    }

    public void completerFilles(Connection conn) throws ImpotException {
        if (this.nomclasseFille == null || this.nomIdTableFille == null) {
            return;
        }
        try {
            Class<?> type = this.findClass(this.nomclasseFille);
            Mapping modele = (Mapping) type.getDeclaredConstructor().newInstance();
            String sql = "select * from " + modele.getNomTable() + " where " + this.nomIdTableFille + " = ?";
            List<Mapping> lignes = new ArrayList<Mapping>();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, this.id);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        Mapping ligne = (Mapping) type.getDeclaredConstructor().newInstance();
                        ligne.remplir(rs);
                        lignes.add(ligne);
                    }
                }
            }
            this.filles = lignes.toArray((Mapping[]) Array.newInstance(type, 0));
        } catch (ReflectiveOperationException | SQLException e) {
            throw new ImpotException("Compléter les filles : " + e.getMessage(), this, e);
        }
    }
}
