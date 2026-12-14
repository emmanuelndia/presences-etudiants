package presences.ui;

import presences.export.ExportUtil;
import presences.modele.FicheAppel;
import presences.modele.LignePresence;
import presences.modele.StatutPresence;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Window;
import java.time.format.DateTimeFormatter;

/**
 * Boîte de dialogue en lecture seule affichant le détail complet d'une fiche de présence.
 */
public class DialogueFiche extends JDialog {

    private static final DateTimeFormatter FORMAT_DATE = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");
    private final FicheAppel fiche;

    public DialogueFiche(Window parent, FicheAppel fiche) {
        super(parent, "Détail de la fiche de présence", ModalityType.APPLICATION_MODAL);
        this.fiche = fiche;
        construireInterface();
        setSize(720, 500);
        setLocationRelativeTo(parent);
    }

    private void construireInterface() {
        JPanel conteneur = new JPanel(new BorderLayout(10, 12));
        conteneur.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        // En-tête
        JPanel entete = new JPanel(new GridLayout(2, 2, 12, 6));
        entete.setBorder(BorderFactory.createTitledBorder("Informations de la séance"));
        entete.add(creerLabelInfo("Date et heure : ", fiche.getDateHeure().format(FORMAT_DATE)));
        entete.add(creerLabelInfo("Enseignant : ", fiche.getNomEnseignant()));
        entete.add(creerLabelInfo("Classe : ", fiche.getNomClasse()));
        entete.add(creerLabelInfo("Matière : ", fiche.getLibelleMatiere()));
        conteneur.add(entete, BorderLayout.NORTH);

        // Tableau nominatif
        String[] colonnes = {"N°", "Matricule", "Nom", "Prénom", "Statut"};
        DefaultTableModel modele = new DefaultTableModel(colonnes, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        int numero = 1;
        for (LignePresence ligne : fiche.getLignes()) {
            String statutTexte = ligne.getStatut() == StatutPresence.PRESENT ? "PRÉSENT" : "ABSENT";
            modele.addRow(new Object[]{
                    numero++,
                    ligne.getMatricule(),
                    ligne.getNom(),
                    ligne.getPrenom(),
                    statutTexte
            });
        }

        JTable table = new JTable(modele);
        table.setRowHeight(24);
        table.getColumnModel().getColumn(0).setMaxWidth(50);
        table.getColumnModel().getColumn(4).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object value, boolean isSelected,
                                                           boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(t, value, isSelected, hasFocus, row, column);
                setHorizontalAlignment(SwingConstants.CENTER);
                if (!isSelected) {
                    boolean present = "PRÉSENT".equals(value);
                    c.setForeground(present ? new Color(22, 128, 61) : new Color(185, 28, 28));
                }
                setFont(getFont().deriveFont(Font.BOLD));
                return c;
            }
        });
        conteneur.add(new JScrollPane(table), BorderLayout.CENTER);

        // Pied de dialogue
        JPanel bas = new JPanel(new BorderLayout());
        JLabel labelTotaux = new JLabel(String.format(
                "Présents : %d    |    Absents : %d    |    Effectif : %d",
                fiche.getNombrePresents(), fiche.getNombreAbsents(), fiche.getLignes().size()
        ));
        labelTotaux.setFont(labelTotaux.getFont().deriveFont(Font.BOLD));
        bas.add(labelTotaux, BorderLayout.WEST);

        JPanel boutons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        JButton boutonExporter = new JButton("Exporter (PDF / Excel)");
        boutonExporter.addActionListener(e -> ExportUtil.exporterAvecDialogue(this, fiche));
        JButton boutonFermer = new JButton("Fermer");
        boutonFermer.addActionListener(e -> dispose());
        boutons.add(boutonExporter);
        boutons.add(boutonFermer);
        bas.add(boutons, BorderLayout.EAST);

        conteneur.add(bas, BorderLayout.SOUTH);
        setContentPane(conteneur);
    }

    private JLabel creerLabelInfo(String libelle, String valeur) {
        return new JLabel("<html><b>" + libelle + "</b>" + (valeur != null ? valeur : "") + "</html>");
    }
}
