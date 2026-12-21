package autoecole;

import autoecole.dao.ConnexionBD;
import autoecole.modele.Utilisateur;
import autoecole.ui.LoginFrame;
import autoecole.ui.MainFrame;
import autoecole.ui.Theme;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

/** Point de départ de l'application : initialisation SQLite, authentification, puis MainFrame. */
public class Main {

    public static void main(String[] args) {
        Theme.installerLookAndFeel();
        try {
            ConnexionBD.initialiserBase();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Erreur de base de données : " + e.getMessage());
            return;
        }

        SwingUtilities.invokeLater(() -> {
            LoginFrame login = new LoginFrame();
            login.setVisible(true);
            Utilisateur u = login.getUtilisateurConnecte();
            if (u != null) {
                new MainFrame(u).setVisible(true);
            } else {
                System.exit(0);
            }
        });
    }
}
