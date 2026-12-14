package presences.export;

import presences.modele.FicheAppel;

import javax.swing.JFileChooser;
import javax.swing.JOptionPane;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.Component;
import java.io.File;
import java.io.IOException;
import java.time.format.DateTimeFormatter;

/**
 * Utilitaires d'export (nom de fichier proposé et boîte de dialogue Swing).
 */
public final class ExportUtil {

    private static final DateTimeFormatter FORMAT_FICHIER = DateTimeFormatter.ofPattern("yyyy-MM-dd_HHmm");

    private ExportUtil() {
    }

    public static String nomFichierSuggere(FicheAppel fiche, String extension) {
        String classe = nettoyer(fiche.getNomClasse());
        String matiere = nettoyer(fiche.getLibelleMatiere());
        String date = fiche.getDateHeure().format(FORMAT_FICHIER);
        return "fiche_" + classe + "_" + matiere + "_" + date + "." + extension;
    }

    private static String nettoyer(String valeur) {
        if (valeur == null) {
            return "inconnu";
        }
        return valeur.trim()
                .toLowerCase()
                .replaceAll("[éèêë]", "e")
                .replaceAll("[àâä]", "a")
                .replaceAll("[îï]", "i")
                .replaceAll("[ôö]", "o")
                .replaceAll("[ùûü]", "u")
                .replaceAll("[^a-z0-9]+", "_")
                .replaceAll("^_|_$", "");
    }

    /**
     * Propose le choix du format (PDF ou Excel), ouvre un JFileChooser et exécute l'export.
     */
    public static void exporterAvecDialogue(Component parent, FicheAppel fiche) {
        String[] options = {"PDF (.pdf)", "Excel (.xlsx)", "Annuler"};
        int choixFormat = JOptionPane.showOptionDialog(
                parent,
                "Choisissez le format d'exportation de la fiche :",
                "Exporter la fiche",
                JOptionPane.DEFAULT_OPTION,
                JOptionPane.QUESTION_MESSAGE,
                null,
                options,
                options[0]
        );

        if (choixFormat != 0 && choixFormat != 1) {
            return;
        }

        boolean estPdf = choixFormat == 0;
        String extension = estPdf ? "pdf" : "xlsx";
        String libelleFiltre = estPdf ? "Fichiers PDF (*.pdf)" : "Fichiers Excel (*.xlsx)";
        Exporteur exporteur = estPdf ? new ExporteurPDF() : new ExporteurExcel();

        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Enregistrer la fiche de présence");
        chooser.setFileFilter(new FileNameExtensionFilter(libelleFiltre, extension));
        chooser.setSelectedFile(new File(nomFichierSuggere(fiche, extension)));

        if (chooser.showSaveDialog(parent) != JFileChooser.APPROVE_OPTION) {
            return;
        }

        File fichier = chooser.getSelectedFile();
        String chemin = fichier.getAbsolutePath();
        if (!chemin.toLowerCase().endsWith("." + extension)) {
            chemin += "." + extension;
        }

        try {
            exporteur.exporter(fiche, chemin);
            JOptionPane.showMessageDialog(
                    parent,
                    "Fiche exportée avec succès :\n" + chemin,
                    "Export réussi",
                    JOptionPane.INFORMATION_MESSAGE
            );
        } catch (IOException e) {
            JOptionPane.showMessageDialog(
                    parent,
                    "Échec de l'export : " + e.getMessage(),
                    "Erreur d'export",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }
}
