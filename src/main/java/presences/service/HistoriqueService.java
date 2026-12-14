package presences.service;

import presences.dao.FicheDAO;
import presences.modele.Enseignant;
import presences.modele.FicheAppel;

import java.sql.SQLException;
import java.util.List;

/**
 * Consultation en lecture seule de l'historique des fiches d'un enseignant.
 */
public class HistoriqueService {

    private final FicheDAO ficheDAO;

    public HistoriqueService() {
        this(new FicheDAO());
    }

    public HistoriqueService(FicheDAO ficheDAO) {
        this.ficheDAO = ficheDAO;
    }

    public List<FicheAppel> historique(Enseignant enseignant) {
        if (enseignant == null) {
            throw new ServiceException("Aucun enseignant connecté.");
        }
        try {
            return ficheDAO.trouverParEnseignant(enseignant);
        } catch (SQLException e) {
            throw new ServiceException("Impossible de charger l'historique des appels.", e);
        }
    }

    /**
     * Charge le détail d'une fiche après avoir vérifié qu'elle appartient à l'enseignant connecté.
     */
    public FicheAppel detailFiche(Enseignant enseignant, int ficheId) {
        if (enseignant == null) {
            throw new ServiceException("Aucun enseignant connecté.");
        }
        try {
            FicheAppel fiche = ficheDAO.trouverParId(ficheId);
            if (fiche == null) {
                throw new ServiceException("Fiche d'appel introuvable.");
            }
            if (fiche.getEnseignantId() != enseignant.getId()) {
                throw new ServiceException("Accès refusé : cette fiche appartient à un autre enseignant.");
            }
            return fiche;
        } catch (SQLException e) {
            throw new ServiceException("Impossible de charger le détail de la fiche.", e);
        }
    }
}
