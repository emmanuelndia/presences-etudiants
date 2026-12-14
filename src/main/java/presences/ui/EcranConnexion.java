package presences.ui;

import presences.modele.Administrateur;
import presences.modele.Enseignant;
import presences.modele.Utilisateur;
import presences.service.AuthService;
import presences.service.ServiceException;
import presences.service.Session;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.Optional;

/**
 * Écran d'authentification (porte d'entrée unique de l'application).
 */
public class EcranConnexion extends JFrame {

    private final AuthService authService = new AuthService();
    private final JTextField champLogin = new JTextField(20);
    private final JPasswordField champMotDePasse = new JPasswordField(20);
    private final JLabel labelErreur = new JLabel(" ");
    private final JButton boutonConnecter = new JButton("Se connecter");

    public EcranConnexion() {
        super("Gestion des présences - Connexion");
        construireInterface();
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(440, 320);
        setResizable(false);
        setLocationRelativeTo(null);
        getRootPane().setDefaultButton(boutonConnecter);
    }

    private void construireInterface() {
        JPanel conteneur = new JPanel(new BorderLayout(10, 15));
        conteneur.setBorder(BorderFactory.createEmptyBorder(24, 30, 24, 30));

        // En-tête
        JPanel entete = new JPanel(new BorderLayout(4, 4));
        JLabel titre = new JLabel("Gestion des présences", SwingConstants.CENTER);
        titre.setFont(new Font("SansSerif", Font.BOLD, 20));
        titre.setForeground(new Color(33, 64, 115));
        JLabel sousTitre = new JLabel("Licence 3 DASI | Authentification", SwingConstants.CENTER);
        sousTitre.setForeground(Color.GRAY);
        entete.add(titre, BorderLayout.CENTER);
        entete.add(sousTitre, BorderLayout.SOUTH);
        conteneur.add(entete, BorderLayout.NORTH);

        // Formulaire
        JPanel formulaire = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 0.3;
        formulaire.add(new JLabel("Login :"), gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.7;
        champLogin.setPreferredSize(new Dimension(200, 30));
        formulaire.add(champLogin, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.weightx = 0.3;
        formulaire.add(new JLabel("Mot de passe :"), gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.7;
        champMotDePasse.setPreferredSize(new Dimension(200, 30));
        formulaire.add(champMotDePasse, gbc);

        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.gridwidth = 2;
        labelErreur.setForeground(new Color(185, 28, 28));
        labelErreur.setHorizontalAlignment(SwingConstants.CENTER);
        formulaire.add(labelErreur, gbc);

        conteneur.add(formulaire, BorderLayout.CENTER);

        // Bouton
        JPanel bas = new JPanel();
        boutonConnecter.setPreferredSize(new Dimension(180, 34));
        boutonConnecter.setBackground(new Color(33, 64, 115));
        boutonConnecter.setForeground(Color.WHITE);
        boutonConnecter.setFocusPainted(false);
        boutonConnecter.addActionListener(e -> tenterConnexion());
        bas.add(boutonConnecter);
        conteneur.add(bas, BorderLayout.SOUTH);

        setContentPane(conteneur);
    }

    private void tenterConnexion() {
        String login = champLogin.getText().trim();
        String motDePasse = new String(champMotDePasse.getPassword());

        try {
            Optional<Utilisateur> resultat = authService.authentifier(login, motDePasse);
            if (resultat.isEmpty()) {
                labelErreur.setText("Identifiants incorrects");
                champMotDePasse.setText("");
                champMotDePasse.requestFocusInWindow();
                return;
            }

            Utilisateur utilisateur = resultat.get();
            Session.ouvrir(utilisateur);
            labelErreur.setText(" ");
            dispose();

            if (utilisateur instanceof Administrateur) {
                new FenetreAdmin().setVisible(true);
            } else if (utilisateur instanceof Enseignant) {
                new FenetreEnseignant().setVisible(true);
            }
        } catch (ServiceException e) {
            labelErreur.setText(e.getMessage());
        }
    }
}
