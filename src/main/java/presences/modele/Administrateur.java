package presences.modele;

/**
 * Profil Administrateur : gère les référentiels et les affectations.
 */
public class Administrateur extends Utilisateur {

    public Administrateur() {
        super();
    }

    public Administrateur(int id, String nom, String prenom, String login, String motDePasseHash) {
        super(id, nom, prenom, login, motDePasseHash);
    }

    @Override
    public String getRole() {
        return "ADMIN";
    }
}
