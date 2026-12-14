package presences.modele;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Fiche d'appel validée et figée.
 * Les noms (enseignant, classe, matière) et les lignes étudiants sont recopiés au moment de l'enregistrement.
 */
public class FicheAppel {

    private int id;
    private LocalDateTime dateHeure;
    private int enseignantId;
    private String nomEnseignant;
    private String nomClasse;
    private String libelleMatiere;
    private List<LignePresence> lignes = new ArrayList<>();
    private int nombrePresents;
    private int nombreAbsents;

    public FicheAppel() {
    }

    public FicheAppel(int id, LocalDateTime dateHeure, int enseignantId,
                      String nomEnseignant, String nomClasse, String libelleMatiere) {
        this.id = id;
        this.dateHeure = dateHeure;
        this.enseignantId = enseignantId;
        this.nomEnseignant = nomEnseignant;
        this.nomClasse = nomClasse;
        this.libelleMatiere = libelleMatiere;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public LocalDateTime getDateHeure() {
        return dateHeure;
    }

    public void setDateHeure(LocalDateTime dateHeure) {
        this.dateHeure = dateHeure;
    }

    public int getEnseignantId() {
        return enseignantId;
    }

    public void setEnseignantId(int enseignantId) {
        this.enseignantId = enseignantId;
    }

    public String getNomEnseignant() {
        return nomEnseignant;
    }

    public void setNomEnseignant(String nomEnseignant) {
        this.nomEnseignant = nomEnseignant;
    }

    public String getNomClasse() {
        return nomClasse;
    }

    public void setNomClasse(String nomClasse) {
        this.nomClasse = nomClasse;
    }

    public String getLibelleMatiere() {
        return libelleMatiere;
    }

    public void setLibelleMatiere(String libelleMatiere) {
        this.libelleMatiere = libelleMatiere;
    }

    public List<LignePresence> getLignes() {
        return lignes;
    }

    public void setLignes(List<LignePresence> lignes) {
        this.lignes = lignes != null ? lignes : new ArrayList<>();
        recalculerTotaux();
    }

    public void ajouterLigne(LignePresence ligne) {
        this.lignes.add(ligne);
        if (ligne.getStatut() == StatutPresence.PRESENT) {
            nombrePresents++;
        } else {
            nombreAbsents++;
        }
    }

    public int getNombrePresents() {
        if (!lignes.isEmpty()) {
            return (int) lignes.stream().filter(l -> l.getStatut() == StatutPresence.PRESENT).count();
        }
        return nombrePresents;
    }

    public void setNombrePresents(int nombrePresents) {
        this.nombrePresents = nombrePresents;
    }

    public int getNombreAbsents() {
        if (!lignes.isEmpty()) {
            return (int) lignes.stream().filter(l -> l.getStatut() == StatutPresence.ABSENT).count();
        }
        return nombreAbsents;
    }

    public void setNombreAbsents(int nombreAbsents) {
        this.nombreAbsents = nombreAbsents;
    }

    private void recalculerTotaux() {
        nombrePresents = 0;
        nombreAbsents = 0;
        for (LignePresence ligne : lignes) {
            if (ligne.getStatut() == StatutPresence.PRESENT) {
                nombrePresents++;
            } else {
                nombreAbsents++;
            }
        }
    }
}
