package presences.modele;

import java.util.Objects;

/**
 * Représente une matière enseignée (ex. Java, UML).
 */
public class Matiere {

    private int id;
    private String libelle;

    public Matiere() {
    }

    public Matiere(int id, String libelle) {
        this.id = id;
        this.libelle = libelle;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getLibelle() {
        return libelle;
    }

    public void setLibelle(String libelle) {
        this.libelle = libelle;
    }

    @Override
    public String toString() {
        return libelle != null ? libelle : "";
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Matiere matiere)) return false;
        return id == matiere.id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
