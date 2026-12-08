package generalisation;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class Generalisation {
    private String id;
    private String nomTable;
    private String nomSeq;
    private String debutPk;

    public String getId() throws Exception {
        if(this.id == null || this.id == ""){
            throw new Exception("Erreur l'id ne peut pas etre null");
        } 
        return this.id;
    }
    public void setId(String id) {
        this.id = id;
    }
    public String getNomTable() throws Exception{
        if( this.nomTable == null || this.nomTable == ""){
            throw new Exception("Erreur le nom de la table ne peut etre null");
        }
        return this.nomTable;
    }
    public void setNomTable(String nomTable) {
        this.nomTable = nomTable;
    }
    public String getNomSeq() {
        return this.nomSeq;
    }
    public void setNomSeq(String nomSeq) {
        this.nomSeq = nomSeq;
    }
    public String getDebutPk() {
        return this.debutPk;
    }
    public void setDebutPk(String debutPk) {
        this.debutPk = debutPk;
    }

    public Generalisation (){}

    public int getNextvalSeq(Connection c){
        String sql = "select ?.nextval from dual"; 
        int seq = 0;
        try (PreparedStatement ps  = c.prepareStatement(sql);
            ResultSet rs = ps.executeQuery()){
                ps.setString(1,getNomSeq());
                if(rs.next()){
                    seq = rs.getInt(getNomSeq()+".nextval");
                }
        } catch (Exception e) {
            throw new IllegalArgumentException("Connexion echoue");
        }
        return seq;
    }

    public void construirePk(Connection c){ 
        int seq = getNextvalSeq(c);
        String id = getDebutPk() + seq;
        setId(id);
    }

    public void inserer(Connection conn) throws Exception{
        Class c = getNomTable().getClass();
        int taille = c.getDeclaredFields().length;
        String sql = "insert into "+ getNomTable() + " values (";
        for(int i = 0 ;i < taille;i++){
            if(i == 0 || i == (taille-1)){
                sql += "?";
            }
            else{
                sql += "?,";
            }
        }
        sql += ")";

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            for(int i=0; i<taille; i++){
                construirePk(conn);
                ps.setString(1, getId());
                ps.setObject(i+2, c.getDeclaredFields()[i].get(this));
            }
        } catch (Exception e) {
            throw new IllegalArgumentException("Insertion echoue");
        }
    }

    public void remove(Connection conn) throws Exception{
        String sql = "delete from " + getNomTable() + "where id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, getId());
            ps.executeQuery();
        } catch (Exception e) {
            throw new IllegalArgumentException("Erreur remove");
        }
    }

    public void update(Connection conn) throws Exception{
        Class c = getNomTable().getClass();
        int taille = c.getDeclaredFields().length;
        String sql = "update " + getNomTable() + "set ";
            for(int i = 0; i< taille ;i++){
                sql += c.getDeclaredFields()[i].getName() + " = ?";
            }
        sql += "where id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            for(int i = 0;i<c.getDeclaredFields().length;i++){
                ps.setObject(i+2, c.getDeclaredFields()[i].get(this));
            }
            ps.setString(taille+2, getId());
            ps.executeQuery();
        } catch (Exception e) {
            throw new IllegalArgumentException("Erreur update");
        }
    }

    public void find(Connection conn) throws Exception{
        Class c = getNomTable().getClass();
        String sql = "select * from " + getNomTable() + "where id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, getId());
            try (ResultSet rs = ps.executeQuery()) {
                if(rs.next()){
                    for(int i = 0;i<c.getDeclaredFields().length;i++){
                        c.getDeclaredFields()[i].set(this, rs.getObject(c.getDeclaredFields()[i].getName()));
                    }
                }
            }
        } catch (Exception e) {
            throw new IllegalArgumentException("Erreur find");
        }
    }
}
