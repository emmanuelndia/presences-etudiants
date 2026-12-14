package presences.modele;

/**
 * Ligne d'une fiche de présence (copie figée des informations de l'étudiant).
 */
public class LignePresence {

    private String matricule;
    private String nom;
    private String prenom;
    private StatutPresence statut;

    public LignePresence() {
    }

    public LignePresence(String matricule, String nom, String prenom, StatutPresence statut) {
        this.matricule = matricule;
        this.nom = nom;
        this.prenom = prenom;
        this.statut = statut;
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

    public StatutPresence getStatut() {
        return statut;
    }

    public void setStatut(StatutPresence statut) {
        this.statut = statut;
    }
}
