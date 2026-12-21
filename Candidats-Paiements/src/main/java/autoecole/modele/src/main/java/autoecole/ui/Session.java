package autoecole.ui;

import autoecole.modele.Utilisateur;

import java.awt.Window;

public final class Session {

    private Session() { }

    public static void deconnecter(Window fenetreCourante) {
        if (fenetreCourante != null) {
            fenetreCourante.dispose();
        }
        LoginFrame login = new LoginFrame();
        login.setVisible(true);
        Utilisateur u = login.getUtilisateurConnecte();
        if (u != null) {
            new MainFrame(u).setVisible(true);
        } else {
            System.exit(0);
        }
    }
}
