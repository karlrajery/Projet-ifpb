package batiment;

import generalisation.Generalisation;

public class TypeRevetement extends Generalisation {
    private String revetement;
    private double Coefficient;

    public TypeRevetement() {
        super("type_revetement", "seq_revetement", "REV");
    }
    public String getRevetement() {
        return revetement;
    }
    public void setRevetement(String revetement) {
        this.revetement = revetement;
    }
    public double getCoefficient() {
        return Coefficient;
    }
    public void setCoefficient(double coefficient) {
        Coefficient = coefficient;
    }
    
}