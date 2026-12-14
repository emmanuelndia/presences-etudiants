package presences.modele;

/**
 * Profil Enseignant : fait l'appel, consulte son historique et exporte les fiches.
 */
public class Enseignant extends Utilisateur {

    private String telephone;

    public Enseignant() {
        super();
    }

    public Enseignant(int id, String nom, String prenom, String login, String motDePasseHash, String telephone) {
        super(id, nom, prenom, login, motDePasseHash);
        this.telephone = telephone;
    }

    @Override
    public String getRole() {
        return "ENSEIGNANT";
    }

    public String getTelephone() {
        return telephone;
    }

    public void setTelephone(String telephone) {
        this.telephone = telephone;
    }
}
