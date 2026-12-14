package presences.modele;

/**
 * Relie une classe, une matière et (optionnellement) l'enseignant désigné.
 * Le couple (classe, matière) est unique.
 */
public class Affectation {

    private int id;
    private Classe classe;
    private Matiere matiere;
    private Enseignant enseignant; // peut être null tant qu'aucun enseignant n'est désigné

    public Affectation() {
    }

    public Affectation(int id, Classe classe, Matiere matiere, Enseignant enseignant) {
        this.id = id;
        this.classe = classe;
        this.matiere = matiere;
        this.enseignant = enseignant;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public Classe getClasse() {
        return classe;
    }

    public void setClasse(Classe classe) {
        this.classe = classe;
    }

    public Matiere getMatiere() {
        return matiere;
    }

    public void setMatiere(Matiere matiere) {
        this.matiere = matiere;
    }

    public Enseignant getEnseignant() {
        return enseignant;
    }

    public void setEnseignant(Enseignant enseignant) {
        this.enseignant = enseignant;
    }

    @Override
    public String toString() {
        return (classe != null ? classe.getNom() : "") + " — " + (matiere != null ? matiere.getLibelle() : "");
    }
}
