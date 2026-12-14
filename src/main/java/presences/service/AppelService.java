package presences.service;

import presences.dao.AffectationDAO;
import presences.dao.EtudiantDAO;
import presences.dao.FicheDAO;
import presences.modele.Affectation;
import presences.modele.Classe;
import presences.modele.Enseignant;
import presences.modele.Etudiant;
import presences.modele.FicheAppel;
import presences.modele.LignePresence;
import presences.modele.Matiere;
import presences.modele.StatutPresence;

import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Set;

/**
 * Règles de gestion liées à la réalisation et à l'enregistrement d'un appel.
 */
public class AppelService {

    private final AffectationDAO affectationDAO;
    private final EtudiantDAO etudiantDAO;
    private final FicheDAO ficheDAO;

    public AppelService() {
        this(new AffectationDAO(), new EtudiantDAO(), new FicheDAO());
    }

    public AppelService(AffectationDAO affectationDAO, EtudiantDAO etudiantDAO, FicheDAO ficheDAO) {
        this.affectationDAO = affectationDAO;
        this.etudiantDAO = etudiantDAO;
        this.ficheDAO = ficheDAO;
    }

    public List<Affectation> mesAffectations(Enseignant enseignant) {
        if (enseignant == null) {
            throw new ServiceException("Aucun enseignant connecté.");
        }
        try {
            return affectationDAO.trouverParEnseignant(enseignant);
        } catch (SQLException e) {
            throw new ServiceException("Impossible de charger vos classes et matières.", e);
        }
    }

    /**
     * Retourne la liste nominative des étudiants d'une classe après vérification de l'accès enseignant.
     */
    public List<Etudiant> feuilleAppel(Enseignant enseignant, Classe classe, Matiere matiere) {
        if (enseignant == null || classe == null || matiere == null) {
            throw new ServiceException("Veuillez sélectionner une classe et une matière.");
        }
        try {
            if (!affectationDAO.verifierAcces(enseignant, classe, matiere)) {
                throw new ServiceException("Accès refusé : cette classe et cette matière ne vous sont pas attribuées.");
            }
            return etudiantDAO.trouverParClasse(classe);
        } catch (SQLException e) {
            throw new ServiceException("Impossible de charger la feuille d'appel.", e);
        }
    }

    /**
     * Enregistre une nouvelle fiche d'appel figée (recopie des noms et statuts) dans une transaction.
     */
    public FicheAppel enregistrerAppel(Enseignant enseignant, Classe classe, Matiere matiere,
                                       Set<Integer> etudiantsPresentsIds) {
        if (enseignant == null || classe == null || matiere == null) {
            throw new ServiceException("Veuillez sélectionner une classe et une matière.");
        }
        try {
            if (!affectationDAO.verifierAcces(enseignant, classe, matiere)) {
                throw new ServiceException("Accès refusé : vous ne pouvez pas faire l'appel pour ce couple classe/matière.");
            }

            List<Etudiant> etudiants = etudiantDAO.trouverParClasse(classe);
            if (etudiants.isEmpty()) {
                throw new ServiceException("Impossible d'enregistrer un appel : cette classe ne contient aucun étudiant.");
            }

            FicheAppel fiche = new FicheAppel(
                    0,
                    LocalDateTime.now().truncatedTo(ChronoUnit.SECONDS),
                    enseignant.getId(),
                    enseignant.getNomComplet().trim(),
                    classe.getNom(),
                    matiere.getLibelle()
            );

            Set<Integer> presents = etudiantsPresentsIds != null ? etudiantsPresentsIds : Set.of();
            for (Etudiant etudiant : etudiants) {
                StatutPresence statut = presents.contains(etudiant.getId())
                        ? StatutPresence.PRESENT
                        : StatutPresence.ABSENT;
                fiche.ajouterLigne(new LignePresence(
                        etudiant.getMatricule(),
                        etudiant.getNom(),
                        etudiant.getPrenom(),
                        statut
                ));
            }

            ficheDAO.enregistrer(fiche);
            return fiche;
        } catch (SQLException e) {
            throw new ServiceException("Erreur lors de l'enregistrement de la fiche de présence.", e);
        }
    }
}
