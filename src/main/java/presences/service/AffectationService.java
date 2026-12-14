package presences.service;

import presences.dao.AffectationDAO;
import presences.dao.ClasseDAO;
import presences.dao.MatiereDAO;
import presences.dao.UtilisateurDAO;
import presences.modele.Affectation;
import presences.modele.Classe;
import presences.modele.Enseignant;
import presences.modele.Matiere;

import java.sql.SQLException;
import java.util.List;

/**
 * Règles de gestion des affectations (matières d'une classe et désignation unique de l'enseignant).
 */
public class AffectationService {

    public record Referentiels(List<Classe> classes, List<Matiere> matieres,
                               List<Enseignant> enseignants, List<Affectation> affectations) {
    }

    private final AffectationDAO affectationDAO;
    private final ClasseDAO classeDAO;
    private final MatiereDAO matiereDAO;
    private final UtilisateurDAO utilisateurDAO;

    public AffectationService() {
        this(new AffectationDAO(), new ClasseDAO(), new MatiereDAO(), new UtilisateurDAO());
    }

    public AffectationService(AffectationDAO affectationDAO, ClasseDAO classeDAO,
                              MatiereDAO matiereDAO, UtilisateurDAO utilisateurDAO) {
        this.affectationDAO = affectationDAO;
        this.classeDAO = classeDAO;
        this.matiereDAO = matiereDAO;
        this.utilisateurDAO = utilisateurDAO;
    }

    public Referentiels chargerReferentiels() {
        try {
            return new Referentiels(
                    classeDAO.lister(),
                    matiereDAO.lister(),
                    utilisateurDAO.listerEnseignants(),
                    affectationDAO.listerToutes()
            );
        } catch (SQLException e) {
            throw new ServiceException("Impossible de charger les référentiels d'affectation.", e);
        }
    }

    public List<Affectation> listerParClasse(Classe classe) {
        if (classe == null) {
            return List.of();
        }
        try {
            return affectationDAO.listerParClasse(classe);
        } catch (SQLException e) {
            throw new ServiceException("Impossible de charger les matières de la classe.", e);
        }
    }

    /**
     * Rattache une matière à une classe (sans enseignant dans un premier temps).
     */
    public Affectation definirMatiereDeClasse(Classe classe, Matiere matiere) {
        if (classe == null || matiere == null) {
            throw new ServiceException("Veuillez sélectionner une classe et une matière.");
        }
        try {
            if (affectationDAO.trouver(classe, matiere) != null) {
                throw new ServiceException("Cette matière est déjà rattachée à cette classe.");
            }
            int id = affectationDAO.ajouterMatiereAClasse(classe, matiere);
            return new Affectation(id, classe, matiere, null);
        } catch (SQLException e) {
            throw new ServiceException("Erreur lors du rattachement de la matière à la classe.", e);
        }
    }

    /**
     * Désigne l'enseignant d'une matière déjà rattachée à une classe.
     * Refuse si la matière n'est pas rattachée à la classe ou si un enseignant est déjà désigné.
     */
    public void affecter(Classe classe, Matiere matiere, Enseignant enseignant) {
        if (classe == null || matiere == null || enseignant == null) {
            throw new ServiceException("Veuillez sélectionner une classe, une matière et un enseignant.");
        }
        try {
            Affectation existante = affectationDAO.trouver(classe, matiere);
            if (existante == null) {
                throw new ServiceException("Matière non rattachée à cette classe.");
            }
            if (existante.getEnseignant() != null) {
                throw new ServiceException("Un enseignant est déjà affecté à cette matière dans cette classe.");
            }
            affectationDAO.designerEnseignant(existante, enseignant);
        } catch (SQLException e) {
            throw new ServiceException("Erreur lors de l'affectation de l'enseignant.", e);
        }
    }
}
