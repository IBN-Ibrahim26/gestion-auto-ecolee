package autoecole.ui;

import javax.swing.JOptionPane;
import java.awt.Component;

/** Petites fenêtres de message utilisées par tous les écrans. */
public class Messages {

    public static void info(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "Information", JOptionPane.INFORMATION_MESSAGE);
    }

    public static void erreur(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "Erreur", JOptionPane.ERROR_MESSAGE);
    }
}
