package presences.ui;

import presences.export.ExportUtil;
import presences.modele.Affectation;
import presences.modele.Enseignant;
import presences.modele.Etudiant;
import presences.modele.FicheAppel;
import presences.service.AppelService;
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
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Écran de réalisation et d'enregistrement d'un appel par un enseignant.
 */
public class EcranAppel extends JPanel {

    private final Enseignant enseignant;
    private final AppelService appelService = new AppelService();
    private final Runnable onFicheEnregistree;

    private final JComboBox<Affectation> comboAffectations = new JComboBox<>();
    private final DefaultTableModel modeleTable;
    private final JTable tableEtudiants;
    private final JLabel labelCompteur = new JLabel("Sélectionnez une classe et une matière.");
    private final JButton boutonValider = new JButton("Valider et enregistrer");

    private List<Etudiant> etudiantsCharges = new ArrayList<>();

    public EcranAppel(Enseignant enseignant, Runnable onFicheEnregistree) {
        this.enseignant = enseignant;
        this.onFicheEnregistree = onFicheEnregistree;

        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        // Barre supérieure : choix du couple (classe, matière)
        JPanel haut = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 4));
        haut.add(new JLabel("Classe et matière :"));
        comboAffectations.setPrototypeDisplayValue(new Affectation());
        comboAffectations.addActionListener(e -> chargerFeuilleAppel());
        haut.add(comboAffectations);

        JButton boutonToutCocher = new JButton("Tout cocher");
        boutonToutCocher.addActionListener(e -> definirToutPresence(true));
        JButton boutonToutDecocher = new JButton("Tout décocher");
        boutonToutDecocher.addActionListener(e -> definirToutPresence(false));
        haut.add(boutonToutCocher);
        haut.add(boutonToutDecocher);
        add(haut, BorderLayout.NORTH);

        // Tableau des étudiants avec case "Présent"
        String[] colonnes = {"Matricule", "Nom", "Prénom", "Présent"};
        modeleTable = new DefaultTableModel(colonnes, 0) {
            @Override
            public Class<?> getColumnClass(int columnIndex) {
                return columnIndex == 3 ? Boolean.class : String.class;
            }

            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 3;
            }
        };
        modeleTable.addTableModelListener(e -> mettreAJourCompteur());

        tableEtudiants = new JTable(modeleTable);
        tableEtudiants.setRowHeight(26);
        tableEtudiants.getColumnModel().getColumn(3).setMaxWidth(90);
        add(new JScrollPane(tableEtudiants), BorderLayout.CENTER);

        // Barre inférieure : compteur + validation
        JPanel bas = new JPanel(new BorderLayout());
        labelCompteur.setFont(labelCompteur.getFont().deriveFont(Font.BOLD));
        bas.add(labelCompteur, BorderLayout.WEST);

        boutonValider.setBackground(new Color(22, 128, 61));
        boutonValider.setForeground(Color.WHITE);
        boutonValider.setFocusPainted(false);
        boutonValider.addActionListener(e -> enregistrerAppel());
        bas.add(boutonValider, BorderLayout.EAST);
        add(bas, BorderLayout.SOUTH);

        chargerAffectations();
    }

    public void chargerAffectations() {
        comboAffectations.removeAllItems();
        try {
            List<Affectation> affectations = appelService.mesAffectations(enseignant);
            for (Affectation aff : affectations) {
                comboAffectations.addItem(aff);
            }
            if (affectations.isEmpty()) {
                modeleTable.setRowCount(0);
                etudiantsCharges = new ArrayList<>();
                labelCompteur.setText("Aucune classe/matière ne vous est encore attribuée.");
                boutonValider.setEnabled(false);
            } else {
                boutonValider.setEnabled(true);
            }
        } catch (ServiceException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void chargerFeuilleAppel() {
        Affectation selection = (Affectation) comboAffectations.getSelectedItem();
        modeleTable.setRowCount(0);
        etudiantsCharges = new ArrayList<>();
        if (selection == null) {
            mettreAJourCompteur();
            return;
        }

        try {
            etudiantsCharges = appelService.feuilleAppel(enseignant, selection.getClasse(), selection.getMatiere());
            for (Etudiant etudiant : etudiantsCharges) {
                modeleTable.addRow(new Object[]{
                        etudiant.getMatricule(),
                        etudiant.getNom(),
                        etudiant.getPrenom(),
                        Boolean.FALSE
                });
            }
            boutonValider.setEnabled(!etudiantsCharges.isEmpty());
            mettreAJourCompteur();
        } catch (ServiceException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Accès refusé", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void definirToutPresence(boolean present) {
        for (int i = 0; i < modeleTable.getRowCount(); i++) {
            modeleTable.setValueAt(present, i, 3);
        }
    }

    private void mettreAJourCompteur() {
        int total = modeleTable.getRowCount();
        int presents = 0;
        for (int i = 0; i < total; i++) {
            if (Boolean.TRUE.equals(modeleTable.getValueAt(i, 3))) {
                presents++;
            }
        }
        int absents = total - presents;
        labelCompteur.setText(String.format("Effectif : %d   |   Présents : %d   |   Absents : %d", total, presents, absents));
    }

    private void enregistrerAppel() {
        Affectation selection = (Affectation) comboAffectations.getSelectedItem();
        if (selection == null || etudiantsCharges.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Aucune feuille d'appel chargée.", "Attention", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Set<Integer> presentsIds = new HashSet<>();
        for (int i = 0; i < modeleTable.getRowCount(); i++) {
            if (Boolean.TRUE.equals(modeleTable.getValueAt(i, 3))) {
                presentsIds.add(etudiantsCharges.get(i).getId());
            }
        }
        int absents = etudiantsCharges.size() - presentsIds.size();

        int confirmation = JOptionPane.showConfirmDialog(
                this,
                String.format(
                        "Confirmer l'enregistrement de l'appel ?\nClasse : %s | Matière : %s\nPrésents : %d | Absents : %d\n\nUne fois validée, la fiche ne pourra plus être modifiée ni supprimée.",
                        selection.getClasse().getNom(),
                        selection.getMatiere().getLibelle(),
                        presentsIds.size(),
                        absents
                ),
                "Confirmation d'enregistrement",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE
        );

        if (confirmation != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            FicheAppel fiche = appelService.enregistrerAppel(
                    enseignant, selection.getClasse(), selection.getMatiere(), presentsIds
            );
            definirToutPresence(false);
            if (onFicheEnregistree != null) {
                onFicheEnregistree.run();
            }

            int choix = JOptionPane.showOptionDialog(
                    this,
                    "Fiche de présence enregistrée avec succès !\nQue souhaitez-vous faire ?",
                    "Appel enregistré",
                    JOptionPane.YES_NO_CANCEL_OPTION,
                    JOptionPane.INFORMATION_MESSAGE,
                    null,
                    new String[]{"Exporter la fiche", "Voir la fiche", "Fermer"},
                    "Exporter la fiche"
            );

            if (choix == 0) {
                ExportUtil.exporterAvecDialogue(this, fiche);
            } else if (choix == 1) {
                new DialogueFiche(SwingUtilities.getWindowAncestor(this), fiche).setVisible(true);
            }
        } catch (ServiceException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }
}
