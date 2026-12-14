package presences.service;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import presences.dao.ConnexionBD;
import presences.modele.Enseignant;
import presences.modele.FicheAppel;

import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

class HistoriqueServiceTest {

    @TempDir
    Path tempDir;

    private AuthService authService;
    private HistoriqueService historiqueService;

    @BeforeEach
    void setup() {
        ConnexionBD.setCheminBD(tempDir.resolve("test_historique.db").toString());
        ConnexionBD.initialiser();
        authService = new AuthService();
        historiqueService = new HistoriqueService();
    }

    @AfterEach
    void tearDown() {
        ConnexionBD.reinitialiserCheminParDefaut();
    }

    @Test
    void enseignantNePeutPasVoirFicheAutreEnseignant() {
        Enseignant ens1 = (Enseignant) authService.authentifier("ens1", "1234").orElseThrow();
        Enseignant ens2 = (Enseignant) authService.authentifier("ens2", "1234").orElseThrow();

        List<FicheAppel> fichesEns1 = historiqueService.historique(ens1);
        assertFalse(fichesEns1.isEmpty());

        int idFicheEns1 = fichesEns1.get(0).getId();
        assertThrows(ServiceException.class,
                () -> historiqueService.detailFiche(ens2, idFicheEns1));
    }
}
