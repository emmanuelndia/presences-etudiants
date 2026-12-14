package presences.ui;

import presences.modele.Administrateur;
import presences.modele.Affectation;
import presences.modele.Classe;
import presences.modele.Enseignant;
import presences.modele.Etudiant;
import presences.modele.Matiere;
import presences.modele.Utilisateur;
import presences.service.AffectationService;
import presences.service.GestionService;
import presences.service.ServiceException;
import presences.service.Session;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.ArrayList;
import java.util.List;

/**
 * Fenêtre principale de l'administrateur :
 * 5 onglets (Étudiants, Classes, Enseignants, Matières, Affectations).
 */
public class FenetreAdmin extends JFrame {

    private final Administrateur administrateur;
    private final GestionService gestionService = new GestionService();
    private final AffectationService affectationService = new AffectationService();

    // Données en mémoire pour synchronisation entre onglets
    private List<Classe> classes = new ArrayList<>();
    private List<Etudiant> etudiants = new ArrayList<>();
    private List<Enseignant> enseignants = new ArrayList<>();
    private List<Matiere> matieres = new ArrayList<>();
    private List<Affectation> affectations = new ArrayList<>();

    // Modèles de tables
    private DefaultTableModel modeleEtudiants;
    private DefaultTableModel modeleClasses;
    private DefaultTableModel modeleEnseignants;
    private DefaultTableModel modeleMatieres;
    private DefaultTableModel modeleAffectations;

    // Listes déroulantes partagées
    private final JComboBox<Classe> comboClasseEtudiant = new JComboBox<>();
    private final JComboBox<Classe> comboAffClasse = new JComboBox<>();
    private final JComboBox<Matiere> comboAffMatiere = new JComboBox<>();
    private final JComboBox<Enseignant> comboAffEnseignant = new JComboBox<>();

    public FenetreAdmin() {
        super("Gestion des présences — Espace Administrateur");
        Utilisateur courant = Session.utilisateurCourant();
        if (!(courant instanceof Administrateur admin)) {
            throw new IllegalStateException("Aucun administrateur connecté.");
        }
        this.administrateur = admin;
        construireInterface();
        rafraichirTout();
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1020, 660);
        setLocationRelativeTo(null);
    }

    private void construireInterface() {
        JPanel conteneur = new JPanel(new BorderLayout());

        // En-tête
        JPanel entete = new JPanel(new BorderLayout());
        entete.setBackground(new Color(33, 64, 115));
        entete.setBorder(BorderFactory.createEmptyBorder(10, 16, 10, 16));

        JLabel titre = new JLabel("Espace Administrateur — " + administrateur.getNomComplet().trim());
        titre.setForeground(Color.WHITE);
        titre.setFont(new Font("SansSerif", Font.BOLD, 16));
        entete.add(titre, BorderLayout.WEST);

        JButton boutonDeconnexion = new JButton("Déconnexion");
        boutonDeconnexion.addActionListener(e -> deconnecter());
        entete.add(boutonDeconnexion, BorderLayout.EAST);

        conteneur.add(entete, BorderLayout.NORTH);

        // Onglets
        JTabbedPane onglets = new JTabbedPane();
        onglets.addTab("Étudiants", creerOngletEtudiants());
        onglets.addTab("Classes", creerOngletClasses());
        onglets.addTab("Enseignants", creerOngletEnseignants());
        onglets.addTab("Matières", creerOngletMatieres());
        onglets.addTab("Affectations", creerOngletAffectations());
        conteneur.add(onglets, BorderLayout.CENTER);

        setContentPane(conteneur);
    }

    // =========================================================================
    // Onglet Étudiants
    // =========================================================================
    private JPanel creerOngletEtudiants() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        modeleEtudiants = creerModeleNonEditable("Matricule", "Nom", "Prénom", "Classe");
        JTable table = new JTable(modeleEtudiants);
        table.setRowHeight(24);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createTitledBorder("Ajouter / modifier un étudiant"));
        JTextField champMatricule = new JTextField(14);
        JTextField champNom = new JTextField(14);
        JTextField champPrenom = new JTextField(14);

        ajouterChamp(form, 0, 0, "Matricule :", champMatricule);
        ajouterChamp(form, 2, 0, "Classe :", comboClasseEtudiant);
        ajouterChamp(form, 0, 1, "Nom :", champNom);
        ajouterChamp(form, 2, 1, "Prénom :", champPrenom);

        table.getSelectionModel().addListSelectionListener(e -> {
            int row = table.getSelectedRow();
            if (!e.getValueIsAdjusting() && row >= 0 && row < etudiants.size()) {
                Etudiant etu = etudiants.get(row);
                champMatricule.setText(etu.getMatricule());
                champNom.setText(etu.getNom());
                champPrenom.setText(etu.getPrenom());
                comboClasseEtudiant.setSelectedItem(etu.getClasse());
            }
        });

        JPanel boutons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 4));
        JButton btnAjouter = new JButton("Ajouter");
        btnAjouter.addActionListener(e -> executerAction(() -> {
            gestionService.ajouterEtudiant(
                    champMatricule.getText(),
                    champNom.getText(),
                    champPrenom.getText(),
                    (Classe) comboClasseEtudiant.getSelectedItem()
            );
            viderChamps(champMatricule, champNom, champPrenom);
            rafraichirTout();
            afficherInfo("Étudiant ajouté avec succès.");
        }));

        JButton btnModifier = new JButton("Modifier");
        btnModifier.addActionListener(e -> executerAction(() -> {
            int row = table.getSelectedRow();
            if (row < 0) throw new ServiceException("Veuillez sélectionner un étudiant à modifier.");
            gestionService.modifierEtudiant(
                    etudiants.get(row),
                    champMatricule.getText(),
                    champNom.getText(),
                    champPrenom.getText(),
                    (Classe) comboClasseEtudiant.getSelectedItem()
            );
            rafraichirTout();
            afficherInfo("Étudiant modifié avec succès.");
        }));

        JButton btnSupprimer = new JButton("Supprimer");
        btnSupprimer.addActionListener(e -> executerAction(() -> {
            int row = table.getSelectedRow();
            if (row < 0) throw new ServiceException("Veuillez sélectionner un étudiant à supprimer.");
            Etudiant etu = etudiants.get(row);
            if (!confirmer("Supprimer l'étudiant " + etu.getNom() + " " + etu.getPrenom() + " ?")) return;
            gestionService.supprimerEtudiant(etu);
            viderChamps(champMatricule, champNom, champPrenom);
            rafraichirTout();
            afficherInfo("Étudiant supprimé.");
        }));

        boutons.add(btnAjouter);
        boutons.add(btnModifier);
        boutons.add(btnSupprimer);

        JPanel bas = new JPanel(new BorderLayout());
        bas.add(form, BorderLayout.CENTER);
        bas.add(boutons, BorderLayout.SOUTH);
        panel.add(bas, BorderLayout.SOUTH);
        return panel;
    }

    // =========================================================================
    // Onglet Classes
    // =========================================================================
    private JPanel creerOngletClasses() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        modeleClasses = creerModeleNonEditable("ID", "Nom de la classe");
        JTable table = new JTable(modeleClasses);
        table.setRowHeight(24);
        table.getColumnModel().getColumn(0).setMaxWidth(70);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel form = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 6));
        form.setBorder(BorderFactory.createTitledBorder("Ajouter / modifier une classe"));
        JTextField champNom = new JTextField(22);
        form.add(new JLabel("Nom :"));
        form.add(champNom);

        table.getSelectionModel().addListSelectionListener(e -> {
            int row = table.getSelectedRow();
            if (!e.getValueIsAdjusting() && row >= 0 && row < classes.size()) {
                champNom.setText(classes.get(row).getNom());
            }
        });

        JButton btnAjouter = new JButton("Ajouter");
        btnAjouter.addActionListener(e -> executerAction(() -> {
            gestionService.ajouterClasse(champNom.getText());
            champNom.setText("");
            rafraichirTout();
            afficherInfo("Classe ajoutée avec succès.");
        }));

        JButton btnModifier = new JButton("Modifier");
        btnModifier.addActionListener(e -> executerAction(() -> {
            int row = table.getSelectedRow();
            if (row < 0) throw new ServiceException("Veuillez sélectionner une classe à modifier.");
            gestionService.modifierClasse(classes.get(row), champNom.getText());
            rafraichirTout();
            afficherInfo("Classe modifiée avec succès.");
        }));

        JButton btnSupprimer = new JButton("Supprimer");
        btnSupprimer.addActionListener(e -> executerAction(() -> {
            int row = table.getSelectedRow();
            if (row < 0) throw new ServiceException("Veuillez sélectionner une classe à supprimer.");
            Classe classe = classes.get(row);
            if (!confirmer("Supprimer la classe « " + classe.getNom() + " » ?")) return;
            gestionService.supprimerClasse(classe);
            champNom.setText("");
            rafraichirTout();
            afficherInfo("Classe supprimée.");
        }));

        form.add(btnAjouter);
        form.add(btnModifier);
        form.add(btnSupprimer);
        panel.add(form, BorderLayout.SOUTH);
        return panel;
    }

    // =========================================================================
    // Onglet Enseignants
    // =========================================================================
    private JPanel creerOngletEnseignants() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        modeleEnseignants = creerModeleNonEditable("Nom", "Prénom", "Login", "Téléphone");
        JTable table = new JTable(modeleEnseignants);
        table.setRowHeight(24);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createTitledBorder("Ajouter / modifier un enseignant"));
        JTextField champNom = new JTextField(14);
        JTextField champPrenom = new JTextField(14);
        JTextField champLogin = new JTextField(14);
        JPasswordField champMdp = new JPasswordField(14);
        JTextField champTel = new JTextField(14);

        ajouterChamp(form, 0, 0, "Nom :", champNom);
        ajouterChamp(form, 2, 0, "Prénom :", champPrenom);
        ajouterChamp(form, 0, 1, "Login :", champLogin);
        ajouterChamp(form, 2, 1, "Mot de passe :", champMdp);
        ajouterChamp(form, 0, 2, "Téléphone :", champTel);

        table.getSelectionModel().addListSelectionListener(e -> {
            int row = table.getSelectedRow();
            if (!e.getValueIsAdjusting() && row >= 0 && row < enseignants.size()) {
                Enseignant ens = enseignants.get(row);
                champNom.setText(ens.getNom());
                champPrenom.setText(ens.getPrenom());
                champLogin.setText(ens.getLogin());
                champTel.setText(ens.getTelephone() != null ? ens.getTelephone() : "");
                champMdp.setText("");
            }
        });

        JPanel boutons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 4));
        JButton btnAjouter = new JButton("Ajouter");
        btnAjouter.addActionListener(e -> executerAction(() -> {
            gestionService.ajouterEnseignant(
                    champNom.getText(),
                    champPrenom.getText(),
                    champLogin.getText(),
                    new String(champMdp.getPassword()),
                    champTel.getText()
            );
            viderChamps(champNom, champPrenom, champLogin, champTel);
            champMdp.setText("");
            rafraichirTout();
            afficherInfo("Enseignant ajouté avec succès.");
        }));

        JButton btnModifier = new JButton("Modifier");
        btnModifier.addActionListener(e -> executerAction(() -> {
            int row = table.getSelectedRow();
            if (row < 0) throw new ServiceException("Veuillez sélectionner un enseignant à modifier.");
            gestionService.modifierEnseignant(
                    enseignants.get(row),
                    champNom.getText(),
                    champPrenom.getText(),
                    champLogin.getText(),
                    new String(champMdp.getPassword()),
                    champTel.getText()
            );
            champMdp.setText("");
            rafraichirTout();
            afficherInfo("Enseignant modifié avec succès (mot de passe inchangé si laissé vide).");
        }));

        JButton btnSupprimer = new JButton("Supprimer");
        btnSupprimer.addActionListener(e -> executerAction(() -> {
            int row = table.getSelectedRow();
            if (row < 0) throw new ServiceException("Veuillez sélectionner un enseignant à supprimer.");
            Enseignant ens = enseignants.get(row);
            if (!confirmer("Supprimer l'enseignant " + ens.getNomComplet() + " ?")) return;
            gestionService.supprimerEnseignant(ens);
            viderChamps(champNom, champPrenom, champLogin, champTel);
            champMdp.setText("");
            rafraichirTout();
            afficherInfo("Enseignant supprimé.");
        }));

        boutons.add(btnAjouter);
        boutons.add(btnModifier);
        boutons.add(btnSupprimer);

        JPanel bas = new JPanel(new BorderLayout());
        bas.add(form, BorderLayout.CENTER);
        bas.add(boutons, BorderLayout.SOUTH);
        panel.add(bas, BorderLayout.SOUTH);
        return panel;
    }

    // =========================================================================
    // Onglet Matières
    // =========================================================================
    private JPanel creerOngletMatieres() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        modeleMatieres = creerModeleNonEditable("ID", "Libellé de la matière");
        JTable table = new JTable(modeleMatieres);
        table.setRowHeight(24);
        table.getColumnModel().getColumn(0).setMaxWidth(70);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel form = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 6));
        form.setBorder(BorderFactory.createTitledBorder("Ajouter / modifier une matière"));
        JTextField champLibelle = new JTextField(22);
        form.add(new JLabel("Libellé :"));
        form.add(champLibelle);

        table.getSelectionModel().addListSelectionListener(e -> {
            int row = table.getSelectedRow();
            if (!e.getValueIsAdjusting() && row >= 0 && row < matieres.size()) {
                champLibelle.setText(matieres.get(row).getLibelle());
            }
        });

        JButton btnAjouter = new JButton("Ajouter");
        btnAjouter.addActionListener(e -> executerAction(() -> {
            gestionService.ajouterMatiere(champLibelle.getText());
            champLibelle.setText("");
            rafraichirTout();
            afficherInfo("Matière ajoutée avec succès.");
        }));

        JButton btnModifier = new JButton("Modifier");
        btnModifier.addActionListener(e -> executerAction(() -> {
            int row = table.getSelectedRow();
            if (row < 0) throw new ServiceException("Veuillez sélectionner une matière à modifier.");
            gestionService.modifierMatiere(matieres.get(row), champLibelle.getText());
            rafraichirTout();
            afficherInfo("Matière modifiée avec succès.");
        }));

        JButton btnSupprimer = new JButton("Supprimer");
        btnSupprimer.addActionListener(e -> executerAction(() -> {
            int row = table.getSelectedRow();
            if (row < 0) throw new ServiceException("Veuillez sélectionner une matière à supprimer.");
            Matiere matiere = matieres.get(row);
            if (!confirmer("Supprimer la matière « " + matiere.getLibelle() + " » ?")) return;
            gestionService.supprimerMatiere(matiere);
            champLibelle.setText("");
            rafraichirTout();
            afficherInfo("Matière supprimée.");
        }));

        form.add(btnAjouter);
        form.add(btnModifier);
        form.add(btnSupprimer);
        panel.add(form, BorderLayout.SOUTH);
        return panel;
    }

    // =========================================================================
    // Onglet Affectations
    // =========================================================================
    private JPanel creerOngletAffectations() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        modeleAffectations = creerModeleNonEditable("Classe", "Matière", "Enseignant désigné");
        JTable table = new JTable(modeleAffectations);
        table.setRowHeight(24);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);

        table.getSelectionModel().addListSelectionListener(e -> {
            int row = table.getSelectedRow();
            if (!e.getValueIsAdjusting() && row >= 0 && row < affectations.size()) {
                Affectation aff = affectations.get(row);
                comboAffClasse.setSelectedItem(aff.getClasse());
                comboAffMatiere.setSelectedItem(aff.getMatiere());
                if (aff.getEnseignant() != null) {
                    comboAffEnseignant.setSelectedItem(aff.getEnseignant());
                }
            }
        });

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createTitledBorder("Définir les matières d'une classe et désigner l'enseignant"));
        ajouterChamp(form, 0, 0, "Classe :", comboAffClasse);
        ajouterChamp(form, 2, 0, "Matière :", comboAffMatiere);
        ajouterChamp(form, 4, 0, "Enseignant :", comboAffEnseignant);

        JPanel boutons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 4));
        JButton btnRattacher = new JButton("1. Rattacher matière à la classe");
        btnRattacher.addActionListener(e -> executerAction(() -> {
            affectationService.definirMatiereDeClasse(
                    (Classe) comboAffClasse.getSelectedItem(),
                    (Matiere) comboAffMatiere.getSelectedItem()
            );
            rafraichirTout();
            afficherInfo("Matière rattachée à la classe. Vous pouvez maintenant désigner un enseignant.");
        }));

        JButton btnDesigner = new JButton("2. Désigner l'enseignant");
        btnDesigner.addActionListener(e -> executerAction(() -> {
            affectationService.affecter(
                    (Classe) comboAffClasse.getSelectedItem(),
                    (Matiere) comboAffMatiere.getSelectedItem(),
                    (Enseignant) comboAffEnseignant.getSelectedItem()
            );
            rafraichirTout();
            afficherInfo("Enseignant affecté avec succès.");
        }));

        boutons.add(btnRattacher);
        boutons.add(btnDesigner);

        JPanel bas = new JPanel(new BorderLayout());
        bas.add(form, BorderLayout.CENTER);
        bas.add(boutons, BorderLayout.SOUTH);
        panel.add(bas, BorderLayout.SOUTH);
        return panel;
    }

    // =========================================================================
    // Rafraîchissement & Utilitaires
    // =========================================================================
    private void rafraichirTout() {
        try {
            classes = gestionService.listerClasses();
            etudiants = gestionService.listerEtudiants();
            enseignants = gestionService.listerEnseignants();
            matieres = gestionService.listerMatieres();
            affectations = affectationService.chargerReferentiels().affectations();

            modeleClasses.setRowCount(0);
            for (Classe c : classes) {
                modeleClasses.addRow(new Object[]{c.getId(), c.getNom()});
            }

            modeleEtudiants.setRowCount(0);
            for (Etudiant e : etudiants) {
                modeleEtudiants.addRow(new Object[]{e.getMatricule(), e.getNom(), e.getPrenom(), e.getClasse().getNom()});
            }

            modeleEnseignants.setRowCount(0);
            for (Enseignant ens : enseignants) {
                modeleEnseignants.addRow(new Object[]{
                        ens.getNom(),
                        ens.getPrenom(),
                        ens.getLogin(),
                        ens.getTelephone() != null ? ens.getTelephone() : ""
                });
            }

            modeleMatieres.setRowCount(0);
            for (Matiere m : matieres) {
                modeleMatieres.addRow(new Object[]{m.getId(), m.getLibelle()});
            }

            modeleAffectations.setRowCount(0);
            for (Affectation a : affectations) {
                modeleAffectations.addRow(new Object[]{
                        a.getClasse().getNom(),
                        a.getMatiere().getLibelle(),
                        a.getEnseignant() != null ? a.getEnseignant().getNomComplet().trim() : "(Non assigné)"
                });
            }

            rechargerCombo(comboClasseEtudiant, classes);
            rechargerCombo(comboAffClasse, classes);
            rechargerCombo(comboAffMatiere, matieres);
            rechargerCombo(comboAffEnseignant, enseignants);
        } catch (ServiceException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }

    private <T> void rechargerCombo(JComboBox<T> combo, List<T> elements) {
        Object selection = combo.getSelectedItem();
        combo.removeAllItems();
        for (T element : elements) {
            combo.addItem(element);
        }
        if (selection != null) {
            combo.setSelectedItem(selection);
        }
    }

    private DefaultTableModel creerModeleNonEditable(String... colonnes) {
        return new DefaultTableModel(colonnes, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    private void ajouterChamp(JPanel panel, int col, int row, String libelle, java.awt.Component champ) {
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 6, 4, 6);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.gridx = col;
        gbc.gridy = row;
        panel.add(new JLabel(libelle), gbc);

        gbc.gridx = col + 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        panel.add(champ, gbc);
    }

    private void viderChamps(JTextField... champs) {
        for (JTextField champ : champs) {
            champ.setText("");
        }
    }

    private void executerAction(Runnable action) {
        try {
            action.run();
        } catch (ServiceException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Opération refusée", JOptionPane.ERROR_MESSAGE);
        }
    }

    private boolean confirmer(String message) {
        return JOptionPane.showConfirmDialog(this, message, "Confirmation",
                JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE) == JOptionPane.YES_OPTION;
    }

    private void afficherInfo(String message) {
        JOptionPane.showMessageDialog(this, message, "Information", JOptionPane.INFORMATION_MESSAGE);
    }

    private void deconnecter() {
        Session.fermer();
        dispose();
        new EcranConnexion().setVisible(true);
    }
}
