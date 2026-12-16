package mapping;

import exception.ImpotException;
import java.lang.reflect.Array;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ClassMere extends Mapping {
    private String nomClassFille;   
    private String nomIdTableFille;   
    private ClassFille[] filles;

    public ClassMere() {
    }

    public ClassMere(String nomTable, String nomSeq, String debutPk, String nomClassFille, String nomIdTableFille) {
        super(nomTable, nomSeq, debutPk);
        this.nomClassFille = nomClassFille;
        this.nomIdTableFille = nomIdTableFille;
    }

    public String getNomClassFille() {
        return this.nomClassFille;
    }
    public void setNomClassFille(String nomClassFille) {
        this.nomClassFille = nomClassFille;
    }
    public String getNomIdTableFille() {
        return this.nomIdTableFille;
    }
    public void setNomIdTableFille(String nomIdTableFille) {
        this.nomIdTableFille = nomIdTableFille;
    }
    public ClassFille[] getFilles() {
        return this.filles;
    }
    public void setFilles(ClassFille[] filles) {
        this.filles = filles;
    }

    public void find(Connection conn, boolean avecFilles) throws ImpotException {
        this.find(conn);
        if (avecFilles) {
            this.completerFilles(conn);
        }
    }
    public void completerFilles(Connection conn) throws ImpotException {
        if (this.nomClassFille == null || this.nomIdTableFille == null) {
            throw new ImpotException("La classe fille et sa colonne de liaison doivent être renseignées", this);
        }
        try {
            Class<?> type = this.findClass(this.nomClassFille);
            ClassFille modele = (ClassFille) type.getDeclaredConstructor().newInstance();
            String sql = "select * from " + modele.getNomTable() + " where " + this.nomIdTableFille + " = ?";
            List<ClassFille> lignes = new ArrayList<ClassFille>();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, this.getId());
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        ClassFille ligne = (ClassFille) type.getDeclaredConstructor().newInstance();
                        ligne.remplir(rs);
                        ligne.setMere(this);
                        lignes.add(ligne);
                    }
                }
            }
            this.filles = lignes.toArray((ClassFille[]) Array.newInstance(type, 0));
        } catch (ReflectiveOperationException | SQLException e) {
            throw new ImpotException("Compléter les filles : " + e.getMessage(), this, e);
        }
    }

    public String genererHtmlAffichage() throws ImpotException {
        StringBuilder html = new StringBuilder(super.genererHtmlAffichage());
        if (this.filles != null && this.filles.length > 0) {
            html.append("<h3>").append(this.echapper(this.filles[0].getClass().getSimpleName()));
            html.append(" (").append(this.filles.length).append(")</h3>");
            for (ClassFille fille : this.filles) {
                html.append(fille.genererTableau()).append("<br>");
            }
        }
        return html.toString();
    }
}
