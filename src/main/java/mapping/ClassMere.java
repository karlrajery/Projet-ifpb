package mapping;

import java.sql.Connection;


import exception.ImpotException;

public class ClassMere extends Mapping{
    private String nomClassFille;
    private String nomIdTableFille;
    private ClassFille[] filles;
    
    public ClassMere(String nomClassFille, String nomIdTableFille, ClassFille[] filles) {
        this.nomClassFille = nomClassFille;
        this.nomIdTableFille = nomIdTableFille;
        this.filles = filles;
    }

    public ClassMere(){
        super("","","","","");
    }
    
    public ClassMere(String nomTable, String nomSeq, String debutPk, String nomClassFille, String nomIdTableFille,
            ClassFille[] filles) {
        super(nomTable, nomSeq, debutPk);
        this.nomClassFille = nomClassFille;
        this.nomIdTableFille = nomIdTableFille;
        this.filles = filles;
    }

    public String getNomClassFille() {
        return nomClassFille;
    }
    public void setNomClassFille(String nomClassFille) {
        this.nomClassFille = nomClassFille;
    }
    public String getNomIdTableFille() {
        return nomIdTableFille;
    }
    public void setNomIdTableFille(String nomIdTableFille) {
        this.nomIdTableFille = nomIdTableFille;
    }
    public ClassFille[] getFilles() {
        return filles;
    }
    public void setFilles(ClassFille[] filles) {
        this.filles = filles;
    }

    public void completerFilles(Connection conn) throws ImpotException{
        try {
            Mapping map = new Mapping();
            map.completerFilles(conn);
            setFilles(filles);
        } catch (Exception e) {
            throw new ImpotException("Compléter les filles : " + e.getMessage(), this, e);
        }
    }
}
