package presences.service;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import presences.dao.ConnexionBD;
import presences.modele.Administrateur;
import presences.modele.Enseignant;
import presences.modele.Utilisateur;

import java.nio.file.Path;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AuthServiceTest {

    @TempDir
    Path tempDir;

    private AuthService authService;

    @BeforeEach
    void setup() {
        ConnexionBD.setCheminBD(tempDir.resolve("test_auth.db").toString());
        ConnexionBD.initialiser();
        authService = new AuthService();
    }

    @AfterEach
    void tearDown() {
        ConnexionBD.reinitialiserCheminParDefaut();
    }

    @Test
    void authentifieAdminValide() {
        Optional<Utilisateur> resultat = authService.authentifier("admin", "admin123");
        assertTrue(resultat.isPresent());
        assertInstanceOf(Administrateur.class, resultat.get());
        assertEquals("ADMIN", resultat.get().getRole());
    }

    @Test
    void authentifieEnseignantValide() {
        Optional<Utilisateur> resultat = authService.authentifier("ens1", "1234");
        assertTrue(resultat.isPresent());
        assertInstanceOf(Enseignant.class, resultat.get());
        assertEquals("ENSEIGNANT", resultat.get().getRole());
    }

    @Test
    void refuseMotDePasseIncorrect() {
        Optional<Utilisateur> resultat = authService.authentifier("ens1", "mauvais");
        assertTrue(resultat.isEmpty());
    }

    @Test
    void refuseLoginInconnu() {
        Optional<Utilisateur> resultat = authService.authentifier("inconnu", "1234");
        assertTrue(resultat.isEmpty());
    }
}
