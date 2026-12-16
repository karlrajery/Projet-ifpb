package mapping;

import exception.ImpotException;
import java.lang.reflect.Field;
import java.sql.Connection;

public class ClassFille extends Mapping {
    private ClassMere mere;
    private String nomClassMere;   
    private String nomChampMere;   

    public ClassFille() {
    }

    public ClassFille(String nomTable, String nomSeq, String debutPk, String nomClassMere, String nomChampMere) {
        super(nomTable, nomSeq, debutPk);
        this.nomClassMere = nomClassMere;
        this.nomChampMere = nomChampMere;
    }

    public ClassMere getMere() {
        return this.mere;
    }
    public void setMere(ClassMere mere) throws ImpotException {
        if (mere == null) {
            throw new ImpotException("La mère ne peut pas être null !", this);
        }
        this.mere = mere;
    }
    public String getNomClassMere() {
        return this.nomClassMere;
    }
    public String getNomChampMere() {
        return this.nomChampMere;
    }

    public ClassMere getFindMere(Connection conn) throws ImpotException {
        if (this.mere != null) {
            return this.mere;
        }
        if (this.nomClassMere == null || this.nomChampMere == null) {
            throw new ImpotException("La classe mère et le champ de liaison doivent être renseignés", this);
        }
        try {
            Class<?> type = this.findClass(this.nomClassMere);
            ClassMere trouvee = (ClassMere) type.getDeclaredConstructor().newInstance();
            trouvee.setId((String) this.champ(this.nomChampMere).get(this));
            trouvee.find(conn);
            this.mere = trouvee;
            return trouvee;
        } catch (ReflectiveOperationException e) {
            throw new ImpotException("Lecture de la mère : " + e.getMessage(), this, e);
        }
    }

    private Field champ(String nom) throws NoSuchFieldException {
        Class<?> c = this.getClass();
        while (c != null) {
            try {
                Field f = c.getDeclaredField(nom);
                f.setAccessible(true);
                return f;
            } catch (NoSuchFieldException e) {
                c = c.getSuperclass();
            }
        }
        throw new NoSuchFieldException(nom);
    }
}
