package exception;

public class ImpotException extends Exception {
    private Object objet;

    public Object getObjet() {
        return this.objet;
    }
    public void setObjet(Object objet) {
        this.objet = objet;
    }

    public ImpotException() {
        super();
    }
    public ImpotException(String message) {
        super(message);
        this.objet = null;
    }
    public ImpotException(String message, Object objet) {
        super(message);
        this.objet = objet;
    }
    public ImpotException(String message, Object objet, Throwable cause) {
        super(message, cause);
        this.objet = objet;
    }

    public String toString() {
        return super.toString() + " : " + this.objet;
    }

    public void afficher() {
        System.out.println("-------------------------------------------");
        System.out.println("       AFFICHAGE DE IMPOT EXCEPTION !      ");
        System.out.println("Objet en question : " + this.objet);
        System.out.println("Message : " + this.getMessage());
        if (this.getCause() != null) {
            System.out.println("Cause : " + this.getCause().getMessage());
        }
        System.out.println("-------------------------------------------");
    }
}