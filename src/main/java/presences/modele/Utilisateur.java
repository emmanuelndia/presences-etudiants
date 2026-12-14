package presences.modele;

/**
 * Classe abstraite mère des utilisateurs de l'application (Administrateur, Enseignant).
 */
public abstract class Utilisateur {

    private int id;
    private String nom;
    private String prenom;
    private String login;
    private String motDePasseHash;

    protected Utilisateur() {
    }

    protected Utilisateur(int id, String nom, String prenom, String login, String motDePasseHash) {
        this.id = id;
        this.nom = nom;
        this.prenom = prenom;
        this.login = login;
        this.motDePasseHash = motDePasseHash;
    }

    public abstract String getRole();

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

    public String getPrenom() {
        return prenom;
    }

    public void setPrenom(String prenom) {
        this.prenom = prenom;
    }

    public String getLogin() {
        return login;
    }

    public void setLogin(String login) {
        this.login = login;
    }

    public String getMotDePasseHash() {
        return motDePasseHash;
    }

    public void setMotDePasseHash(String motDePasseHash) {
        this.motDePasseHash = motDePasseHash;
    }

    public String getNomComplet() {
        return (nom != null ? nom : "") + " " + (prenom != null ? prenom : "");
    }

    @Override
    public String toString() {
        return getNomComplet().trim();
    }
}
