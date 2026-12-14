package presences.service;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import presences.dao.ConnexionBD;
import presences.modele.Affectation;
import presences.modele.Classe;
import presences.modele.Enseignant;
import presences.modele.Etudiant;
import presences.modele.FicheAppel;
import presences.modele.LignePresence;
import presences.modele.StatutPresence;

import java.nio.file.Path;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class AppelServiceTest {

    @TempDir
    Path tempDir;

    private AuthService authService;
    private GestionService gestionService;
    private AppelService appelService;
    private HistoriqueService historiqueService;
    private Enseignant ens1;
    private Enseignant ens3;

    @BeforeEach
    void setup() {
        ConnexionBD.setCheminBD(tempDir.resolve("test_appel.db").toString());
        ConnexionBD.initialiser();
        authService = new AuthService();
        gestionService = new GestionService();
        appelService = new AppelService();
        historiqueService = new HistoriqueService();

        ens1 = (Enseignant) authService.authentifier("ens1", "1234").orElseThrow();
        ens3 = (Enseignant) authService.authentifier("ens3", "1234").orElseThrow();
    }

    @AfterEach
    void tearDown() {
        ConnexionBD.reinitialiserCheminParDefaut();
    }

    @Test
    void calculeCorrectementPresentsEtAbsents() {
        Affectation aff = appelService.mesAffectations(ens1).get(0);
        List<Etudiant> etudiants = appelService.feuilleAppel(ens1, aff.getClasse(), aff.getMatiere());
        Set<Integer> presents = Set.of(etudiants.get(0).getId(), etudiants.get(1).getId(), etudiants.get(2).getId());

        FicheAppel fiche = appelService.enregistrerAppel(ens1, aff.getClasse(), aff.getMatiere(), presents);

        assertEquals(etudiants.size(), fiche.getLignes().size());
        assertEquals(3, fiche.getNombrePresents());
        assertEquals(etudiants.size() - 3, fiche.getNombreAbsents());
    }

    @Test
    void ficheResteFigeeApresModificationEtudiant() {
        Affectation aff = appelService.mesAffectations(ens1).get(0);
        List<Etudiant> etudiants = appelService.feuilleAppel(ens1, aff.getClasse(), aff.getMatiere());
        Etudiant cible = etudiants.get(0);
        String ancienNom = cible.getNom();
        String ancienPrenom = cible.getPrenom();

        FicheAppel fiche = appelService.enregistrerAppel(ens1, aff.getClasse(), aff.getMatiere(), Set.of(cible.getId()));

        // Modification ultérieure de l'étudiant et changement de classe
        Classe autreClasse = gestionService.ajouterClasse("M1 DASI");
        gestionService.modifierEtudiant(cible, cible.getMatricule(), "NOUVEAU_NOM", "NOUVEAU_PRENOM", autreClasse);

        FicheAppel rechargee = historiqueService.detailFiche(ens1, fiche.getId());
        LignePresence ligne = rechargee.getLignes().stream()
                .filter(l -> l.getMatricule().equals(cible.getMatricule()))
                .findFirst()
                .orElseThrow();

        assertEquals(ancienNom, ligne.getNom());
        assertEquals(ancienPrenom, ligne.getPrenom());
        assertEquals(StatutPresence.PRESENT, ligne.getStatut());
    }

    @Test
    void autorisePlusieursAppelsLeMemeJour() {
        Affectation aff = appelService.mesAffectations(ens1).get(0);
        int avant = historiqueService.historique(ens1).size();

        appelService.enregistrerAppel(ens1, aff.getClasse(), aff.getMatiere(), Set.of());
        appelService.enregistrerAppel(ens1, aff.getClasse(), aff.getMatiere(), Set.of());

        assertEquals(avant + 2, historiqueService.historique(ens1).size());
    }

    @Test
    void refuseAccesAClasseNonAttribuee() {
        Affectation affEns1 = appelService.mesAffectations(ens1).get(0);
        assertThrows(ServiceException.class,
                () -> appelService.feuilleAppel(ens3, affEns1.getClasse(), affEns1.getMatiere()));
    }
}
