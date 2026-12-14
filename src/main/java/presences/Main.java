package presences;

import com.formdev.flatlaf.FlatLightLaf;
import presences.dao.ConnexionBD;
import presences.ui.EcranConnexion;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/**
 * Point d'entrée de l'application de gestion des présences des étudiants.
 */
public class Main {

    public static void main(String[] args) {
        configurerTheme();

        try {
            ConnexionBD.initialiser();
        } catch (Exception e) {
            SwingUtilities.invokeLater(() -> JOptionPane.showMessageDialog(
                    null,
                    "Impossible d'initialiser la base de données :\n" + e.getMessage(),
                    "Erreur fatale",
                    JOptionPane.ERROR_MESSAGE
            ));
            return;
        }

        SwingUtilities.invokeLater(() -> {
            EcranConnexion ecranConnexion = new EcranConnexion();
            ecranConnexion.setVisible(true);
        });
    }

    private static void configurerTheme() {
        try {
            FlatLightLaf.setup();
        } catch (Exception ignored) {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignoredFallback) {
                // Conserve le Look & Feel par défaut si nécessaire
            }
        }
    }
}
