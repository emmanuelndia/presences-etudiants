package presences.service;

import org.mindrot.jbcrypt.BCrypt;
import presences.dao.UtilisateurDAO;
import presences.modele.Utilisateur;

import java.sql.SQLException;
import java.util.Optional;

/**
 * Service d'authentification utilisant BCrypt pour vérifier les mots de passe.
 */
public class AuthService {

    private final UtilisateurDAO utilisateurDAO;

    public AuthService() {
        this(new UtilisateurDAO());
    }

    public AuthService(UtilisateurDAO utilisateurDAO) {
        this.utilisateurDAO = utilisateurDAO;
    }

    /**
     * Authentifie un utilisateur à partir de son login et mot de passe en clair.
     * Retourne Optional.empty() si les identifiants sont invalides, sans préciser lequel est erroné.
     */
    public Optional<Utilisateur> authentifier(String login, String motDePasse) {
        if (login == null || login.isBlank() || motDePasse == null || motDePasse.isEmpty()) {
            return Optional.empty();
        }
        try {
            Utilisateur utilisateur = utilisateurDAO.trouverParLogin(login.trim());
            if (utilisateur == null || utilisateur.getMotDePasseHash() == null) {
                return Optional.empty();
            }
            if (BCrypt.checkpw(motDePasse, utilisateur.getMotDePasseHash())) {
                return Optional.of(utilisateur);
            }
            return Optional.empty();
        } catch (SQLException e) {
            throw new ServiceException("Erreur technique lors de l'authentification.", e);
        }
    }
}
