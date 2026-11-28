package main.java.batiment;

public class NiveauComplet extends Niveau {
    private double puComplet;

    public double getPuComplet() {
        return puComplet;
    }

    public void setPuComplet(double puComplet) {
        this.puComplet = puComplet;
    }

    public NiveauComplet() {
    }

    public NiveauComplet(int niveau, double surface, String typeRevetement, String idRevetement, Batiment batiment,
            double coeffRevetement, double pu, double puComplet) {
        super(niveau, surface, typeRevetement, idRevetement, batiment, coeffRevetement, pu);
        this.puComplet = puComplet;
    }

}
