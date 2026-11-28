package main.java.batiment;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Vector;

public class Niveau {
    private int niveau;
    private double surface;
    private String typeRevetement;
    private String idRevetement;
    private Batiment batiment;
    private double coeffRevetement;
    private double pu;
    private double coeffNiveau;

    public int getNiveau() {
        return this.niveau;
    }
    public void setNiveau(int niveau) {
        this.niveau = niveau;
    }
    public double getSurface() {
        return this.surface;
    }
    public void setSurface(double surface) {
        this.surface = surface;
    }
    public String getTypeRevetement() {
        return this.typeRevetement;
    }
    public void setTypeRevetement(String typeRevetement) {
        this.typeRevetement = typeRevetement;
    }
    public String getIdRevetement() {
        return this.idRevetement;
    }
    public void setIdRevetement(String idRevetement) {
        this.idRevetement = idRevetement;
    }
    public Batiment getBatiment() {
        return this.batiment;
    }
    public void setBatiment(Batiment batiment) {
        this.batiment = batiment;
    }
    public double getCoeffRevetement() {
        return this.coeffRevetement;
    }
    public void setCoeffRevetement(double coeffRevetement) {
        this.coeffRevetement = coeffRevetement;
    }
    public double getPu() {
        return this.pu;
    }
    public void setPu(double pu) {
        this.pu = pu;
    }
    public double getCoeffNiveau(){
        return this.coeffNiveau;
    }
    public void setCoeffNiveau(double coeffNiveau){
        this.coeffNiveau = coeffNiveau;
    }


    public Niveau() {
    }

    public Niveau(int niveau, double surface, String typeRevetement, String idRevetement, Batiment batiment, double coeffRevetement, double pu) {
        this.niveau = niveau;
        this.surface = surface;
        this.typeRevetement = typeRevetement;
        this.idRevetement = idRevetement;
        this.batiment = batiment;
        this.coeffRevetement = coeffRevetement;
        this.pu = pu;
    }

    public double calculerImpot(Connection conn) throws SQLException {
        double impot = 0.0;
        String sql = "select surface, coeff_revetement, coeff_niveau, pu "
                    + "from v_niveau_impot where id_batiment = ? and num_niveau = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, batiment.getId());
            ps.setInt(2, niveau);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    this.setSurface(rs.getDouble("surface"));
                    this.setCoeffRevetement(rs.getDouble("coeff_revetement"));;
                    this.setCoeffNiveau(rs.getDouble("coeff_niveau"));;
                    this.setPu(rs.getDouble("pu"));;
                }
            }
        }
        impot = calculerImpot();
        return impot;
    }

    public double calculerImpot(){
        double impot = 0.0;
        impot = getCoeffNiveau() * getPu() * getCoeffRevetement() * getSurface();
        return impot;   
    }

    public Niveau[] getAllNiveaux(Connection conn,Batiment batiment)throws Exception{
        String sql = "select num_niveau, surface, id_type_revetement, revetement, "
                + "coeff_revetement, coeff_niveau, pu "
                + "from v_niveau_impot where id_batiment = ? order by num_niveau";
        Vector<Niveau> liste = new Vector<Niveau>();
        try (PreparedStatement ps = conn.prepareStatement(sql)){
            ps.setString(1, sql);
            try (ResultSet rs = ps.executeQuery()) {
                while(rs.next()){
                    Niveau n = new Niveau();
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
            } catch (Exception e) {
                e.printStackTrace();
                throw e;
            }
        } catch (Exception e) {
            e.printStackTrace();
            throw e;
        }
        return liste.toArray(new Niveau[0]);
    }
}
