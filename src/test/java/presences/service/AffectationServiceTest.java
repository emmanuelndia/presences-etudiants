package presences.service;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import presences.dao.ConnexionBD;
import presences.modele.Classe;
import presences.modele.Enseignant;
import presences.modele.Matiere;

import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

class AffectationServiceTest {

    @TempDir
    Path tempDir;

    private GestionService gestionService;
    private AffectationService affectationService;
    private Classe nouvelleClasse;
    private Matiere nouvelleMatiere;
    private Enseignant ens1;
    private Enseignant ens2;

    @BeforeEach
    void setup() {
        ConnexionBD.setCheminBD(tempDir.resolve("test_affectation.db").toString());
        ConnexionBD.initialiser();
        gestionService = new GestionService();
        affectationService = new AffectationService();

        nouvelleClasse = gestionService.ajouterClasse("L1 DASI");
        nouvelleMatiere = gestionService.ajouterMatiere("Systèmes d'exploitation");
        var enseignants = gestionService.listerEnseignants();
        ens1 = enseignants.get(0);
        ens2 = enseignants.get(1);
    }

    @AfterEach
    void tearDown() {
        ConnexionBD.reinitialiserCheminParDefaut();
    }

    @Test
    void refuseAffectationSiMatiereNonRattachee() {
        assertThrows(ServiceException.class,
                () -> affectationService.affecter(nouvelleClasse, nouvelleMatiere, ens1));
    }

    @Test
    void autoriseAffectationUniqueEtRefuseDoublon() {
        affectationService.definirMatiereDeClasse(nouvelleClasse, nouvelleMatiere);

        // Doublon de rattachement interdit
        assertThrows(ServiceException.class,
                () -> affectationService.definirMatiereDeClasse(nouvelleClasse, nouvelleMatiere));

        // Première désignation OK
        assertDoesNotThrow(() -> affectationService.affecter(nouvelleClasse, nouvelleMatiere, ens1));

        // Deuxième désignation interdite
        assertThrows(ServiceException.class,
                () -> affectationService.affecter(nouvelleClasse, nouvelleMatiere, ens2));
    }
}
