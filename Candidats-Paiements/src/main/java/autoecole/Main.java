package autoecole;

import autoecole.dao.Database;
import autoecole.planning.ui.PanneauPlanning;
import autoecole.ui.PanneauCandidats;
import autoecole.ui.PanneauExamens;
import autoecole.ui.PanneauPaiements;

import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JTabbedPane;

/**
 * Point de départ du programme et navigation entre les modules de l'auto-école.
 */
public class Main {

    public static void main(String[] args) {
        // 1) Créer les tables de la base
        try {
            Database.creerTables();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Erreur de base de données : " + e.getMessage());
            return;
        }

        // 2) Créer la fenêtre avec les onglets des deux modules
        JTabbedPane onglets = new JTabbedPane();
        onglets.addTab("Candidats", new PanneauCandidats());
        onglets.addTab("Paiements", new PanneauPaiements());
        onglets.addTab("Examens", new PanneauExamens());
        onglets.addTab("Planning", new PanneauPlanning());

        JFrame fenetre = new JFrame("Auto-école");
        fenetre.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        fenetre.add(onglets);
        fenetre.setSize(950, 600);
        fenetre.setLocationRelativeTo(null);   // au centre de l'écran
        fenetre.setVisible(true);
    }
}
