package batiment;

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
    public double getCoeffNiveau() {
        return this.coeffNiveau;
    }
    public void setCoeffNiveau(double coeffNiveau) {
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

    public double calculerImpot() {
        return getCoeffRevetement() * getPu() * getSurface() * getCoeffNiveau();
    }


    public double calculerImpot(Connection conn) throws SQLException {
    String sql = "select v.surface, v.coeff_revetement, v.coeff_niveau, p.pu "
                + "from v_niveau v "
                + "left join pu p on trunc(sysdate) >= p.debut "
                + "and trunc(sysdate) <= nvl(p.fin, trunc(sysdate)) "
                + "where v.id_batiment = ? and v.num_niveau = ?";
    try (PreparedStatement ps = conn.prepareStatement(sql)) {
        ps.setString(1, this.batiment.getId());
        ps.setInt(2, this.niveau);
        try (ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                this.setSurface(rs.getDouble("surface"));
                this.setCoeffRevetement(rs.getDouble("coeff_revetement"));
                this.setCoeffNiveau(rs.getDouble("coeff_niveau"));
                this.setPu(rs.getDouble("pu"));
            }
        }
    }
    return calculerImpot();
}

    public double calculerImpot(Connection conn, java.sql.Date date) throws SQLException {
    String sql = "select v.surface, v.coeff_revetement, v.coeff_niveau, p.pu "
                + "from v_niveau v "
                + "left join pu p on ? >= p.debut and ? <= nvl(p.fin, ?) "
                + "where v.id_batiment = ? and v.num_niveau = ?";
    try (PreparedStatement ps = conn.prepareStatement(sql)) {
        ps.setDate(1, date);
        ps.setDate(2, date);
        ps.setDate(3, date);
        ps.setString(4, this.batiment.getId());
        ps.setInt(5, this.niveau);
        try (ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                this.setSurface(rs.getDouble("surface"));
                this.setCoeffRevetement(rs.getDouble("coeff_revetement"));
                this.setCoeffNiveau(rs.getDouble("coeff_niveau"));
                this.setPu(rs.getDouble("pu"));
            }
        }
    }
    return calculerImpot();
}

    public static Niveau[] getAllNiveaux(Connection conn, Batiment batiment, java.sql.Date date) throws SQLException {  
        String sql = "select v.num_niveau, v.surface, v.id_type_revetement, v.revetement, "
                + "v.coeff_revetement, v.coeff_niveau, p.pu "
                + "from v_niveau v "
                + "left join pu p on ? >= p.debut and ? <= nvl(p.fin, ?) "
                + "where v.id_batiment = ? order by v.num_niveau";
        Vector<Niveau> liste = new Vector<Niveau>();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDate(1, date);
            ps.setDate(2, date);
            ps.setDate(3, date);
            ps.setString(4, batiment.getId());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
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
            }
        }
        return liste.toArray(new Niveau[0]);
    }
}