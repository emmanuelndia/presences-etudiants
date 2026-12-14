package presences.service;

import org.mindrot.jbcrypt.BCrypt;
import presences.dao.ClasseDAO;
import presences.dao.EtudiantDAO;
import presences.dao.MatiereDAO;
import presences.dao.UtilisateurDAO;
import presences.modele.Classe;
import presences.modele.Enseignant;
import presences.modele.Etudiant;
import presences.modele.Matiere;

import java.sql.SQLException;
import java.util.List;

/**
 * Règles de gestion de l'administrateur sur les classes, étudiants, enseignants et matières.
 */
public class GestionService {

    private final ClasseDAO classeDAO;
    private final EtudiantDAO etudiantDAO;
    private final MatiereDAO matiereDAO;
    private final UtilisateurDAO utilisateurDAO;

    public GestionService() {
        this(new ClasseDAO(), new EtudiantDAO(), new MatiereDAO(), new UtilisateurDAO());
    }

    public GestionService(ClasseDAO classeDAO, EtudiantDAO etudiantDAO,
                          MatiereDAO matiereDAO, UtilisateurDAO utilisateurDAO) {
        this.classeDAO = classeDAO;
        this.etudiantDAO = etudiantDAO;
        this.matiereDAO = matiereDAO;
        this.utilisateurDAO = utilisateurDAO;
    }

    // --- Classes ---

    public List<Classe> listerClasses() {
        try {
            return classeDAO.lister();
        } catch (SQLException e) {
            throw new ServiceException("Impossible de charger les classes.", e);
        }
    }

    public Classe ajouterClasse(String nom) {
        String nomNettoye = exigerNonVide(nom, "Le nom de la classe est obligatoire.");
        try {
            if (classeDAO.nomExiste(nomNettoye, null)) {
                throw new ServiceException("Une classe portant ce nom existe déjà.");
            }
            Classe classe = new Classe(0, nomNettoye);
            classeDAO.ajouter(classe);
            return classe;
        } catch (SQLException e) {
            throw new ServiceException("Erreur lors de l'ajout de la classe.", e);
        }
    }

    public void modifierClasse(Classe classe, String nouveauNom) {
        if (classe == null) {
            throw new ServiceException("Veuillez sélectionner une classe.");
        }
        String nomNettoye = exigerNonVide(nouveauNom, "Le nom de la classe est obligatoire.");
        try {
            if (classeDAO.nomExiste(nomNettoye, classe.getId())) {
                throw new ServiceException("Une autre classe porte déjà ce nom.");
            }
            classe.setNom(nomNettoye);
            classeDAO.modifier(classe);
        } catch (SQLException e) {
            throw new ServiceException("Erreur lors de la modification de la classe.", e);
        }
    }

    public void supprimerClasse(Classe classe) {
        if (classe == null) {
            throw new ServiceException("Veuillez sélectionner une classe.");
        }
        try {
            if (classeDAO.compterEtudiants(classe.getId()) > 0) {
                throw new ServiceException("Impossible de supprimer cette classe : elle contient encore des étudiants.");
            }
            if (classeDAO.compterAffectations(classe.getId()) > 0) {
                throw new ServiceException("Impossible de supprimer cette classe : elle possède des affectations.");
            }
            classeDAO.supprimer(classe.getId());
        } catch (SQLException e) {
            throw new ServiceException("Erreur lors de la suppression de la classe.", e);
        }
    }

    // --- Étudiants ---

    public List<Etudiant> listerEtudiants() {
        try {
            return etudiantDAO.lister();
        } catch (SQLException e) {
            throw new ServiceException("Impossible de charger les étudiants.", e);
        }
    }

    public Etudiant ajouterEtudiant(String matricule, String nom, String prenom, Classe classe) {
        String mat = exigerNonVide(matricule, "Le matricule est obligatoire.");
        String n = exigerNonVide(nom, "Le nom de l'étudiant est obligatoire.");
        String p = exigerNonVide(prenom, "Le prénom de l'étudiant est obligatoire.");
        if (classe == null) {
            throw new ServiceException("Veuillez choisir une classe pour l'étudiant.");
        }
        try {
            if (etudiantDAO.matriculeExiste(mat)) {
                throw new ServiceException("Un étudiant avec ce matricule existe déjà.");
            }
            Etudiant etudiant = new Etudiant(0, mat, n, p, classe);
            etudiantDAO.ajouter(etudiant);
            return etudiant;
        } catch (SQLException e) {
            throw new ServiceException("Erreur lors de l'ajout de l'étudiant.", e);
        }
    }

    public void modifierEtudiant(Etudiant etudiant, String matricule, String nom, String prenom, Classe classe) {
        if (etudiant == null) {
            throw new ServiceException("Veuillez sélectionner un étudiant.");
        }
        String mat = exigerNonVide(matricule, "Le matricule est obligatoire.");
        String n = exigerNonVide(nom, "Le nom de l'étudiant est obligatoire.");
        String p = exigerNonVide(prenom, "Le prénom de l'étudiant est obligatoire.");
        if (classe == null) {
            throw new ServiceException("Veuillez choisir une classe pour l'étudiant.");
        }
        try {
            if (etudiantDAO.matriculeExiste(mat, etudiant.getId())) {
                throw new ServiceException("Un autre étudiant possède déjà ce matricule.");
            }
            etudiant.setMatricule(mat);
            etudiant.setNom(n);
            etudiant.setPrenom(p);
            etudiant.setClasse(classe);
            etudiantDAO.modifier(etudiant);
        } catch (SQLException e) {
            throw new ServiceException("Erreur lors de la modification de l'étudiant.", e);
        }
    }

    public void supprimerEtudiant(Etudiant etudiant) {
        if (etudiant == null) {
            throw new ServiceException("Veuillez sélectionner un étudiant.");
        }
        try {
            etudiantDAO.supprimer(etudiant.getId());
        } catch (SQLException e) {
            throw new ServiceException("Erreur lors de la suppression de l'étudiant.", e);
        }
    }

    // --- Enseignants ---

    public List<Enseignant> listerEnseignants() {
        try {
            return utilisateurDAO.listerEnseignants();
        } catch (SQLException e) {
            throw new ServiceException("Impossible de charger les enseignants.", e);
        }
    }

    public Enseignant ajouterEnseignant(String nom, String prenom, String login,
                                        String motDePasse, String telephone) {
        String n = exigerNonVide(nom, "Le nom de l'enseignant est obligatoire.");
        String p = exigerNonVide(prenom, "Le prénom de l'enseignant est obligatoire.");
        String l = exigerNonVide(login, "Le login est obligatoire.");
        String mdp = exigerNonVide(motDePasse, "Le mot de passe est obligatoire.");
        String tel = telephone != null ? telephone.trim() : "";
        try {
            if (utilisateurDAO.loginExiste(l, null)) {
                throw new ServiceException("Ce login est déjà utilisé.");
            }
            String hash = BCrypt.hashpw(mdp, BCrypt.gensalt());
            Enseignant enseignant = new Enseignant(0, n, p, l, hash, tel.isEmpty() ? null : tel);
            utilisateurDAO.ajouter(enseignant);
            return enseignant;
        } catch (SQLException e) {
            throw new ServiceException("Erreur lors de l'ajout de l'enseignant.", e);
        }
    }

    public void modifierEnseignant(Enseignant enseignant, String nom, String prenom,
                                   String login, String nouveauMotDePasse, String telephone) {
        if (enseignant == null) {
            throw new ServiceException("Veuillez sélectionner un enseignant.");
        }
        String n = exigerNonVide(nom, "Le nom de l'enseignant est obligatoire.");
        String p = exigerNonVide(prenom, "Le prénom de l'enseignant est obligatoire.");
        String l = exigerNonVide(login, "Le login est obligatoire.");
        String tel = telephone != null ? telephone.trim() : "";
        try {
            if (utilisateurDAO.loginExiste(l, enseignant.getId())) {
                throw new ServiceException("Ce login est déjà utilisé par un autre utilisateur.");
            }
            enseignant.setNom(n);
            enseignant.setPrenom(p);
            enseignant.setLogin(l);
            enseignant.setTelephone(tel.isEmpty() ? null : tel);
            if (nouveauMotDePasse != null && !nouveauMotDePasse.isBlank()) {
                enseignant.setMotDePasseHash(BCrypt.hashpw(nouveauMotDePasse, BCrypt.gensalt()));
            }
            utilisateurDAO.modifier(enseignant);
        } catch (SQLException e) {
            throw new ServiceException("Erreur lors de la modification de l'enseignant.", e);
        }
    }

    public void supprimerEnseignant(Enseignant enseignant) {
        if (enseignant == null) {
            throw new ServiceException("Veuillez sélectionner un enseignant.");
        }
        try {
            if (utilisateurDAO.compterAffectations(enseignant.getId()) > 0) {
                throw new ServiceException("Impossible de supprimer cet enseignant : il a des affectations.");
            }
            if (utilisateurDAO.compterFiches(enseignant.getId()) > 0) {
                throw new ServiceException("Impossible de supprimer cet enseignant : il possède des fiches de présence.");
            }
            utilisateurDAO.supprimer(enseignant.getId());
        } catch (SQLException e) {
            throw new ServiceException("Erreur lors de la suppression de l'enseignant.", e);
        }
    }

    // --- Matières ---

    public List<Matiere> listerMatieres() {
        try {
            return matiereDAO.lister();
        } catch (SQLException e) {
            throw new ServiceException("Impossible de charger les matières.", e);
        }
    }

    public Matiere ajouterMatiere(String libelle) {
        String lib = exigerNonVide(libelle, "Le libellé de la matière est obligatoire.");
        try {
            if (matiereDAO.libelleExiste(lib, null)) {
                throw new ServiceException("Une matière portant ce libellé existe déjà.");
            }
            Matiere matiere = new Matiere(0, lib);
            matiereDAO.ajouter(matiere);
            return matiere;
        } catch (SQLException e) {
            throw new ServiceException("Erreur lors de l'ajout de la matière.", e);
        }
    }

    public void modifierMatiere(Matiere matiere, String nouveauLibelle) {
        if (matiere == null) {
            throw new ServiceException("Veuillez sélectionner une matière.");
        }
        String lib = exigerNonVide(nouveauLibelle, "Le libellé de la matière est obligatoire.");
        try {
            if (matiereDAO.libelleExiste(lib, matiere.getId())) {
                throw new ServiceException("Une autre matière porte déjà ce libellé.");
            }
            matiere.setLibelle(lib);
            matiereDAO.modifier(matiere);
        } catch (SQLException e) {
            throw new ServiceException("Erreur lors de la modification de la matière.", e);
        }
    }

    public void supprimerMatiere(Matiere matiere) {
        if (matiere == null) {
            throw new ServiceException("Veuillez sélectionner une matière.");
        }
        try {
            if (matiereDAO.compterAffectations(matiere.getId()) > 0) {
                throw new ServiceException("Impossible de supprimer cette matière : elle est rattachée à au moins une classe.");
            }
            matiereDAO.supprimer(matiere.getId());
        } catch (SQLException e) {
            throw new ServiceException("Erreur lors de la suppression de la matière.", e);
        }
    }

    private String exigerNonVide(String valeur, String messageErreur) {
        if (valeur == null || valeur.isBlank()) {
            throw new ServiceException(messageErreur);
        }
        return valeur.trim();
    }
}
