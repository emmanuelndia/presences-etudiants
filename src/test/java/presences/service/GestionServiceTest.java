package presences.service;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import presences.dao.ConnexionBD;
import presences.modele.Classe;
import presences.modele.Enseignant;

import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

class GestionServiceTest {

    @TempDir
    Path tempDir;

    private GestionService gestionService;

    @BeforeEach
    void setup() {
        ConnexionBD.setCheminBD(tempDir.resolve("test_gestion.db").toString());
        ConnexionBD.initialiser();
        gestionService = new GestionService();
    }

    @AfterEach
    void tearDown() {
        ConnexionBD.reinitialiserCheminParDefaut();
    }

    @Test
    void refuseMatriculeEnDoublon() {
        Classe l3 = gestionService.listerClasses().get(0);
        assertThrows(ServiceException.class,
                () -> gestionService.ajouterEtudiant("L3-2026-001", "DUPONT", "Paul", l3));
    }

    @Test
    void refuseSuppressionClasseNonVideEtAutoriseClasseVide() {
        Classe classeAvecEtudiants = gestionService.listerClasses().get(0);
        assertThrows(ServiceException.class,
                () -> gestionService.supprimerClasse(classeAvecEtudiants));

        Classe classeVide = gestionService.ajouterClasse("Classe Temporaire");
        assertDoesNotThrow(() -> gestionService.supprimerClasse(classeVide));
    }

    @Test
    void refuseSuppressionEnseignantAvecAffectations() {
        Enseignant ens = gestionService.listerEnseignants().get(0);
        assertThrows(ServiceException.class,
                () -> gestionService.supprimerEnseignant(ens));
    }
}
