package batiment;

import exception.ImpotException;

public class Commune {
    private String id;
    private String nom;

    public String getId() {
        return id;
    }
    public String getNom() {
        return nom;
    }

    public void setId(String id) throws ImpotException {
        if(id == null || id.isBlank()){
            throw new ImpotException("L'identifiant null ou vide est invalide !", this);
        }
        this.id = id;
    }
    public void setNom(String nom) throws ImpotException {
        if(nom == null || nom.isBlank()){
            throw new ImpotException("Le nom de la commune null ou vide est invalide !", this);
        }
        this.nom = nom;
    }

    public Commune(){}

    public Commune(String id,String nom) throws ImpotException {
        this.setId(id);
        this.setNom(nom);
    }

    public String toString() {
        return "Commune : { id = " + this.id + " , nom = " + this.nom + " }";
    }
}
