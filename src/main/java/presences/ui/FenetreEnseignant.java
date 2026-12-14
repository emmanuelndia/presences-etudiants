package presences.ui;

import presences.modele.Enseignant;
import presences.modele.Utilisateur;
import presences.service.Session;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;

/**
 * Fenêtre principale de l'enseignant : onglets Faire un appel et Historique.
 */
public class FenetreEnseignant extends JFrame {

    private final Enseignant enseignant;
    private EcranHistorique ecranHistorique;

    public FenetreEnseignant() {
        super("Gestion des présences — Espace Enseignant");
        Utilisateur courant = Session.utilisateurCourant();
        if (!(courant instanceof Enseignant ens)) {
            throw new IllegalStateException("Aucun enseignant connecté.");
        }
        this.enseignant = ens;
        construireInterface();
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(960, 620);
        setLocationRelativeTo(null);
    }

    private void construireInterface() {
        JPanel conteneur = new JPanel(new BorderLayout());

        // En-tête
        JPanel entete = new JPanel(new BorderLayout());
        entete.setBackground(new Color(33, 64, 115));
        entete.setBorder(BorderFactory.createEmptyBorder(10, 16, 10, 16));

        JLabel titre = new JLabel("Espace Enseignant — " + enseignant.getNomComplet().trim());
        titre.setForeground(Color.WHITE);
        titre.setFont(new Font("SansSerif", Font.BOLD, 16));
        entete.add(titre, BorderLayout.WEST);

        JButton boutonDeconnexion = new JButton("Déconnexion");
        boutonDeconnexion.addActionListener(e -> deconnecter());
        entete.add(boutonDeconnexion, BorderLayout.EAST);

        conteneur.add(entete, BorderLayout.NORTH);

        // Onglets
        ecranHistorique = new EcranHistorique(enseignant);
        EcranAppel ecranAppel = new EcranAppel(enseignant, () -> ecranHistorique.rafraichir());

        JTabbedPane onglets = new JTabbedPane();
        onglets.addTab("Faire un appel", ecranAppel);
        onglets.addTab("Historique", ecranHistorique);
        conteneur.add(onglets, BorderLayout.CENTER);

        setContentPane(conteneur);
    }

    private void deconnecter() {
        Session.fermer();
        dispose();
        new EcranConnexion().setVisible(true);
    }
}
