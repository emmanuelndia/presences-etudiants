package presences.ui;

import presences.export.ExportUtil;
import presences.modele.Enseignant;
import presences.modele.FicheAppel;
import presences.service.HistoriqueService;
import presences.service.ServiceException;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

/**
 * Écran de consultation en lecture seule de l'historique des appels de l'enseignant connecté.
 * Aucun bouton de modification ou de suppression n'est présent.
 */
public class EcranHistorique extends JPanel {

    private static final DateTimeFormatter FORMAT_DATE = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");
    private static final String TOUTES = "Toutes";

    private final Enseignant enseignant;
    private final HistoriqueService historiqueService = new HistoriqueService();

    private final JComboBox<String> filtreClasse = new JComboBox<>();
    private final JComboBox<String> filtreMatiere = new JComboBox<>();
    private final DefaultTableModel modeleTable;
    private final JTable tableFiches;

    private List<FicheAppel> toutesLesFiches = new ArrayList<>();
    private List<FicheAppel> fichesAffichees = new ArrayList<>();
    private boolean enChargementFiltres = false;

    public EcranHistorique(Enseignant enseignant) {
        this.enseignant = enseignant;
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        // Barre de filtres
        JPanel haut = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 4));
        haut.add(new JLabel("Classe :"));
        filtreClasse.addActionListener(e -> {
            if (!enChargementFiltres) appliquerFiltres();
        });
        haut.add(filtreClasse);

        haut.add(new JLabel("Matière :"));
        filtreMatiere.addActionListener(e -> {
            if (!enChargementFiltres) appliquerFiltres();
        });
        haut.add(filtreMatiere);

        JButton boutonActualiser = new JButton("Actualiser");
        boutonActualiser.addActionListener(e -> rafraichir());
        haut.add(boutonActualiser);
        add(haut, BorderLayout.NORTH);

        // Tableau en lecture seule
        String[] colonnes = {"Date et heure", "Classe", "Matière", "Présents", "Absents"};
        modeleTable = new DefaultTableModel(colonnes, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tableFiches = new JTable(modeleTable);
        tableFiches.setRowHeight(25);
        add(new JScrollPane(tableFiches), BorderLayout.CENTER);

        // Boutons d'action (lecture seule + export uniquement)
        JPanel bas = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 4));
        JButton boutonVoir = new JButton("Voir la fiche");
        boutonVoir.addActionListener(e -> voirFicheSelectionnee());
        JButton boutonExporter = new JButton("Exporter");
        boutonExporter.addActionListener(e -> exporterFicheSelectionnee());
        bas.add(boutonVoir);
        bas.add(boutonExporter);
        add(bas, BorderLayout.SOUTH);

        rafraichir();
    }

    public void rafraichir() {
        try {
            toutesLesFiches = historiqueService.historique(enseignant);
            mettreAJourFiltres();
            appliquerFiltres();
        } catch (ServiceException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void mettreAJourFiltres() {
        enChargementFiltres = true;
        String classeChoisie = (String) filtreClasse.getSelectedItem();
        String matiereChoisie = (String) filtreMatiere.getSelectedItem();

        Set<String> classes = new TreeSet<>();
        Set<String> matieres = new TreeSet<>();
        for (FicheAppel f : toutesLesFiches) {
            classes.add(f.getNomClasse());
            matieres.add(f.getLibelleMatiere());
        }

        filtreClasse.removeAllItems();
        filtreClasse.addItem(TOUTES);
        classes.forEach(filtreClasse::addItem);
        if (classeChoisie != null && classes.contains(classeChoisie)) {
            filtreClasse.setSelectedItem(classeChoisie);
        }

        filtreMatiere.removeAllItems();
        filtreMatiere.addItem(TOUTES);
        matieres.forEach(filtreMatiere::addItem);
        if (matiereChoisie != null && matieres.contains(matiereChoisie)) {
            filtreMatiere.setSelectedItem(matiereChoisie);
        }
        enChargementFiltres = false;
    }

    private void appliquerFiltres() {
        String classe = (String) filtreClasse.getSelectedItem();
        String matiere = (String) filtreMatiere.getSelectedItem();

        fichesAffichees = new ArrayList<>();
        modeleTable.setRowCount(0);

        for (FicheAppel f : toutesLesFiches) {
            boolean matchClasse = classe == null || TOUTES.equals(classe) || classe.equals(f.getNomClasse());
            boolean matchMatiere = matiere == null || TOUTES.equals(matiere) || matiere.equals(f.getLibelleMatiere());
            if (matchClasse && matchMatiere) {
                fichesAffichees.add(f);
                modeleTable.addRow(new Object[]{
                        f.getDateHeure().format(FORMAT_DATE),
                        f.getNomClasse(),
                        f.getLibelleMatiere(),
                        f.getNombrePresents(),
                        f.getNombreAbsents()
                });
            }
        }
    }

    private FicheAppel chargerFicheSelectionneeComplete() {
        int ligne = tableFiches.getSelectedRow();
        if (ligne < 0 || ligne >= fichesAffichees.size()) {
            JOptionPane.showMessageDialog(this, "Veuillez sélectionner une fiche dans le tableau.", "Attention", JOptionPane.WARNING_MESSAGE);
            return null;
        }
        FicheAppel resume = fichesAffichees.get(ligne);
        try {
            return historiqueService.detailFiche(enseignant, resume.getId());
        } catch (ServiceException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
            return null;
        }
    }

    private void voirFicheSelectionnee() {
        FicheAppel fiche = chargerFicheSelectionneeComplete();
        if (fiche != null) {
            new DialogueFiche(SwingUtilities.getWindowAncestor(this), fiche).setVisible(true);
        }
    }

    private void exporterFicheSelectionnee() {
        FicheAppel fiche = chargerFicheSelectionneeComplete();
        if (fiche != null) {
            ExportUtil.exporterAvecDialogue(this, fiche);
        }
    }
}
