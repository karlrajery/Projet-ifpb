package main.java.batiment;

import java.sql.Connection;
import java.sql.PreparedStatement;

public class Niveau {
    private int niveau;
    private double surface;
    private String typeRevetement;
    private String idRevetement;
    private Batiment batiment;
    private double coeffRevetement;
    private double pu;

    public int getNiveau() {
        return niveau;
    }
    public void setNiveau(int niveau) {
        this.niveau = niveau;
    }
    public double getSurface() {
        return surface;
    }
    public void setSurface(double surface) {
        this.surface = surface;
    }
    public String getTypeRevetement() {
        return typeRevetement;
    }
    public void setTypeRevetement(String typeRevetement) {
        this.typeRevetement = typeRevetement;
    }
    public String getIdRevetement() {
        return idRevetement;
    }
    public void setIdRevetement(String idRevetement) {
        this.idRevetement = idRevetement;
    }
    public Batiment getBatiment() {
        return batiment;
    }
    public void setBatiment(Batiment batiment) {
        this.batiment = batiment;
    }
    public double getCoeffRevetement() {
        return coeffRevetement;
    }
    public void setCoeffRevetement(double coeffRevetement) {
        this.coeffRevetement = coeffRevetement;
    }
    public double getPu() {
        return pu;
    }
    public void setPu(double pu) {
        this.pu = pu;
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

    // public double calculerImpot(Connection connection){

    // }

    public Niveau[] getAllNiveaus(Connection connection, Batiment batiment){
        Niveau[] niveaux = null;
        Connection conn = null;
        PreparedStatement pstmt = null;
        String sql = "";
        try{
            conn = main.java.connexion.Connexion.getConnection();
            pstmt = conn.prepareStatement(sql);

        }catch(Exception e){
            e.printStackTrace();
        }finally{
            try{
                if(pstmt != null) {
                    pstmt.close();
                }
                if(conn != null) {
                    conn.close();
                }
            }catch(Exception e){
                e.printStackTrace();
            }
        }
        return niveaux;
    }
}
