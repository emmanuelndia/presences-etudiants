package presences.service;

import presences.modele.Utilisateur;

/**
 * Conserve l'utilisateur actuellement connecté dans l'application monoposte.
 */
public final class Session {

    private static Utilisateur utilisateurCourant;

    private Session() {
    }

    public static void ouvrir(Utilisateur utilisateur) {
        if (utilisateur == null) {
            throw new IllegalArgumentException("Impossible d'ouvrir une session sans utilisateur.");
        }
        utilisateurCourant = utilisateur;
    }

    public static Utilisateur utilisateurCourant() {
        return utilisateurCourant;
    }

    public static boolean estConnecte() {
        return utilisateurCourant != null;
    }

    public static void fermer() {
        utilisateurCourant = null;
    }
}
