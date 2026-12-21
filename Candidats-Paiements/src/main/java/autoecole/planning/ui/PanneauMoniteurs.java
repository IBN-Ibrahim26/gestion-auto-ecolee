package autoecole.planning.ui;

import autoecole.planning.modele.Moniteur;
import autoecole.planning.service.MoniteurService;
import autoecole.ui.Messages;

import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.List;

/** Écran d'administration des moniteurs. */
public class PanneauMoniteurs extends JPanel {

    private final MoniteurService service = new MoniteurService();
    private final JTextField nom = new JTextField();
    private final JTextField prenom = new JTextField();
    private final JTextField telephone = new JTextField();
    private final JTextField permis = new JTextField();
    private final JCheckBox actif = new JCheckBox("Actif", true);
    private final DefaultTableModel modele = new DefaultTableModel(
            new String[]{"ID", "Nom", "Prénom", "Téléphone", "N° de permis", "Actif"}, 0) {
        @Override public boolean isCellEditable(int row, int column) { return false; }
    };
    private final JTable table = new JTable(modele);
    private List<Moniteur> moniteurs = new ArrayList<>();
    private int idSelectionne = -1;

    public PanneauMoniteurs() {
        setLayout(new BorderLayout(8, 8));
        JPanel formulaire = new JPanel(new GridLayout(3, 4, 8, 8));
        formulaire.add(new JLabel("Nom :")); formulaire.add(nom);
        formulaire.add(new JLabel("Prénom :")); formulaire.add(prenom);
        formulaire.add(new JLabel("Téléphone :")); formulaire.add(telephone);
        formulaire.add(new JLabel("Numéro de permis :")); formulaire.add(permis);
        formulaire.add(new JLabel("Statut :")); formulaire.add(actif);

        JButton ajouter = new JButton("Ajouter");
        JButton modifier = new JButton("Modifier");
        JButton supprimer = new JButton("Supprimer");
        JButton vider = new JButton("Vider");
        JButton actualiser = new JButton("Actualiser");
        JPanel boutons = new JPanel(new FlowLayout(FlowLayout.LEFT));
        boutons.add(ajouter); boutons.add(modifier); boutons.add(supprimer);
        boutons.add(vider); boutons.add(actualiser);

        JPanel haut = new JPanel(new BorderLayout(5, 5));
        haut.add(formulaire, BorderLayout.CENTER);
        haut.add(boutons, BorderLayout.SOUTH);
        add(haut, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);

        ajouter.addActionListener(e -> enregistrer(false));
        modifier.addActionListener(e -> enregistrer(true));
        supprimer.addActionListener(e -> supprimer());
        vider.addActionListener(e -> viderFormulaire());
        actualiser.addActionListener(e -> actualiser());
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && table.getSelectedRow() >= 0) chargerSelection();
        });
        actualiser();
    }

    private void enregistrer(boolean modification) {
        if (modification && idSelectionne < 0) {
            Messages.erreur(this, "Sélectionnez un moniteur dans le tableau.");
            return;
        }
        try {
            Moniteur moniteur = new Moniteur();
            moniteur.setId(idSelectionne);
            moniteur.setNom(nom.getText().trim());
            moniteur.setPrenom(prenom.getText().trim());
            moniteur.setTelephone(telephone.getText().trim());
            moniteur.setNumeroPermis(permis.getText().trim());
            moniteur.setActif(actif.isSelected());
            if (modification) service.modifier(moniteur);
            else service.ajouter(moniteur);
            Messages.info(this, modification ? "Moniteur modifié." : "Moniteur ajouté.");
            viderFormulaire();
            actualiser();
        } catch (Exception ex) {
            Messages.erreur(this, "Enregistrement impossible : " + ex.getMessage());
        }
    }

    private void supprimer() {
        if (idSelectionne < 0) {
            Messages.erreur(this, "Sélectionnez un moniteur dans le tableau.");
            return;
        }
        int confirmation = JOptionPane.showConfirmDialog(this,
                "Supprimer définitivement ce moniteur ?", "Confirmation", JOptionPane.YES_NO_OPTION);
        if (confirmation != JOptionPane.YES_OPTION) return;
        try {
            service.supprimer(idSelectionne);
            viderFormulaire();
            actualiser();
        } catch (Exception ex) {
            Messages.erreur(this, "Suppression impossible. Vérifiez que le moniteur n'est lié à aucune séance. "
                    + ex.getMessage());
        }
    }

    private void actualiser() {
        try {
            moniteurs = service.lister();
            modele.setRowCount(0);
            for (Moniteur moniteur : moniteurs) {
                modele.addRow(new Object[]{moniteur.getId(), moniteur.getNom(), moniteur.getPrenom(),
                        moniteur.getTelephone(), moniteur.getNumeroPermis(), moniteur.isActif() ? "Oui" : "Non"});
            }
        } catch (Exception ex) {
            Messages.erreur(this, "Chargement des moniteurs impossible : " + ex.getMessage());
        }
    }

    private void chargerSelection() {
        Moniteur moniteur = moniteurs.get(table.convertRowIndexToModel(table.getSelectedRow()));
        idSelectionne = moniteur.getId();
        nom.setText(moniteur.getNom());
        prenom.setText(moniteur.getPrenom());
        telephone.setText(moniteur.getTelephone());
        permis.setText(moniteur.getNumeroPermis());
        actif.setSelected(moniteur.isActif());
    }

    private void viderFormulaire() {
        idSelectionne = -1;
        nom.setText(""); prenom.setText(""); telephone.setText(""); permis.setText("");
        actif.setSelected(true);
        table.clearSelection();
    }
}
