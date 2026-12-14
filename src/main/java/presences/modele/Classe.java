package presences.modele;

import java.util.Objects;

/**
 * Représente une classe d'enseignement (ex. L3 DASI).
 */
public class Classe {

    private int id;
    private String nom;

    public Classe() {
    }

    public Classe(int id, String nom) {
        this.id = id;
        this.nom = nom;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    @Override
    public String toString() {
        return nom != null ? nom : "";
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Classe classe)) return false;
        return id == classe.id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
