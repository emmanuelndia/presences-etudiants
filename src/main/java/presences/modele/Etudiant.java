package presences.modele;

import java.util.Objects;

/**
 * Représente un étudiant inscrit dans une unique classe.
 */
public class Etudiant {

    private int id;
    private String matricule;
    private String nom;
    private String prenom;
    private Classe classe;

    public Etudiant() {
    }

    public Etudiant(int id, String matricule, String nom, String prenom, Classe classe) {
        this.id = id;
        this.matricule = matricule;
        this.nom = nom;
        this.prenom = prenom;
        this.classe = classe;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getMatricule() {
        return matricule;
    }

    public void setMatricule(String matricule) {
        this.matricule = matricule;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public String getPrenom() {
        return prenom;
    }

    public void setPrenom(String prenom) {
        this.prenom = prenom;
    }

    public Classe getClasse() {
        return classe;
    }

    public void setClasse(Classe classe) {
        this.classe = classe;
    }

    @Override
    public String toString() {
        return matricule + " - " + nom + " " + prenom;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Etudiant etudiant)) return false;
        return id == etudiant.id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
