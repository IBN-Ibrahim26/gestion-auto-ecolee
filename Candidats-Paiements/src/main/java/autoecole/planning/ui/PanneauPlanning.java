package autoecole.planning.ui;

import autoecole.planning.dao.PlanningDatabase;
import autoecole.ui.Messages;

import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import java.awt.BorderLayout;

/** Point d'entrée Swing du module séances, moniteurs, véhicules et entretiens. */
public class PanneauPlanning extends JPanel {

    public PanneauPlanning() {
        setLayout(new BorderLayout());
        try {
            PlanningDatabase.creerTables();
        } catch (Exception ex) {
            Messages.erreur(this, "Impossible de préparer les tables du planning : " + ex.getMessage());
        }

        JTabbedPane onglets = new JTabbedPane();
        onglets.addTab("Séances", new PanneauSeances());
        onglets.addTab("Moniteurs", new PanneauMoniteurs());
        onglets.addTab("Véhicules et entretiens", new PanneauVehicules());
        add(onglets, BorderLayout.CENTER);
    }
}
