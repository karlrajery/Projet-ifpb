package batiment;

import exception.ImpotException;
import mapping.ClassFille;

import java.sql.Connection;
import java.util.List;
import java.time.LocalDate;

public class Niveau extends ClassFille {
    private String idBatiment;
    private int niveau;
    private double surface;
    private String idRevetement;
    private String typeRevetement;
    private Batiment batiment;

    @Override
    protected List<String> champsIgnores() {
        return List.of("typeRevetement", "batiment");
    }

    public String getIdBatiment() {
        return this.idBatiment;
    }
    public void setIdBatiment(String idBatiment) {
        this.idBatiment = idBatiment;
    }

    public int getNiveau() {
        return this.niveau;
    }
    public double getSurface() {
        return this.surface;
    }
    public String getTypeRevetement() {
        return this.typeRevetement;
    }
    public String getIdRevetement() {
        return this.idRevetement;
    }
    public Batiment getBatiment() {
        return this.batiment;
    }

    public void setNiveau(int niveau) throws ImpotException {
        if (niveau < 0) {
            throw new ImpotException("Le numéro du niveau doit être supérieur ou égal à 0 (0 = rez-de-chaussée) !", this);
        }
        this.niveau = niveau;
    }
    public void setSurface(double surface) throws ImpotException {
        if (surface <= 0) {
            throw new ImpotException("La surface doit être supérieure à 0 !", this);
        }
        this.surface = surface;
    }
    public void setTypeRevetement(String typeRevetement) throws ImpotException {
        if (typeRevetement == null || typeRevetement.isBlank()) {
            throw new ImpotException("Le type de revêtement null ou vide est invalide !", this);
        }
        this.typeRevetement = typeRevetement;
    }
    public void setIdRevetement(String idRevetement) throws ImpotException {
        if (idRevetement == null || idRevetement.isBlank()) {
            throw new ImpotException("L'identifiant du revêtement null ou vide est invalide !", this);
        }
        this.idRevetement = idRevetement;
    }
    public void setBatiment(Batiment batiment) throws ImpotException {
        if (batiment == null) {
            throw new ImpotException("Le bâtiment du niveau ne peut pas être null !", this);
        }
        this.batiment = batiment;
        this.idBatiment = batiment.getId();
    }

    public Niveau() {
        super("niveau", "seq_niveau", "N", "Batiment", "idBatiment");
    }

    public Niveau(int niveau, double surface, String typeRevetement, String idRevetement, Batiment batiment) throws ImpotException {
        this();
        this.setNiveau(niveau);
        this.setSurface(surface);
        this.setTypeRevetement(typeRevetement);
        this.setIdRevetement(idRevetement);
        this.setBatiment(batiment);
    }

    public double calculerImpot(Connection conn, java.sql.Date date) throws ImpotException {
        if (this.batiment == null) {
            throw new ImpotException("Le niveau n'est lié à aucun bâtiment : calcul impossible !", this);
        }
        NiveauComplet complet = NiveauComplet.getUn(conn, this.batiment, this.niveau, date);
        return complet.calculerImpot();
    }

    public double calculerImpot(Connection conn) throws ImpotException {
        return this.calculerImpot(conn, java.sql.Date.valueOf(LocalDate.now()));
    }

    public String toString() {
        return "Niveau : { niveau = " + this.niveau + " , surface = " + this.surface + " }";
    }
}