package autoecole.planning.ui;

import autoecole.planning.modele.Entretien;
import autoecole.planning.modele.Vehicule;
import autoecole.planning.service.VehiculeService;
import autoecole.ui.Messages;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.JTabbedPane;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/** Gestion du parc de véhicules et de leur historique d'entretien. */
public class PanneauVehicules extends JPanel {

    private static final DateTimeFormatter FORMAT_DATE = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private final VehiculeService service = new VehiculeService();
    private final JTextField immatriculation = new JTextField();
    private final JTextField marque = new JTextField();
    private final JTextField modeleVehicule = new JTextField();
    private final JComboBox<String> categorie = new JComboBox<>(new String[]{"A", "B", "C", "D"});
    private final JTextField kilometrage = new JTextField();
    private final JTextField prochainEntretien = new JTextField();
    private final JComboBox<Vehicule.Etat> etat = new JComboBox<>(Vehicule.Etat.values());
    private final DefaultTableModel modeleVehicules = new DefaultTableModel(new String[]{
            "ID", "Immatriculation", "Marque", "Modèle", "Catégorie", "Kilométrage", "Prochain entretien", "État"
    }, 0) {
        @Override public boolean isCellEditable(int row, int column) { return false; }
    };
    private final JTable tableVehicules = new JTable(modeleVehicules);
    private final JTextField dateIntervention = new JTextField(LocalDate.now().format(FORMAT_DATE));
    private final JTextField description = new JTextField();
    private final JTextField montant = new JTextField();
    private final JTextField prochainIntervention = new JTextField();
    private final JComboBox<Vehicule> vehiculeEntretien = new JComboBox<>();
    private final DefaultTableModel modeleEntretiens = new DefaultTableModel(new String[]{
            "Date", "Véhicule", "Intervention", "Montant (FCFA)", "Prochain entretien"
    }, 0) {
        @Override public boolean isCellEditable(int row, int column) { return false; }
    };
    private final JTable tableEntretiens = new JTable(modeleEntretiens);
    private List<Vehicule> vehicules = new ArrayList<>();
    private List<Entretien> entretiens = new ArrayList<>();
    private int idSelectionne = -1;

    public PanneauVehicules() {
        setLayout(new BorderLayout());
        JTabbedPane onglets = new JTabbedPane();
        onglets.addTab("Parc de véhicules", construirePanneauParc());
        onglets.addTab("Historique des entretiens", construirePanneauEntretiens());
        add(onglets, BorderLayout.CENTER);
        actualiser();
    }

    private JPanel construirePanneauParc() {
        JPanel panneau = new JPanel(new BorderLayout(8, 8));
        JPanel formulaire = new JPanel(new GridLayout(4, 4, 8, 8));
        formulaire.add(new JLabel("Immatriculation :")); formulaire.add(immatriculation);
        formulaire.add(new JLabel("Marque :")); formulaire.add(marque);
        formulaire.add(new JLabel("Modèle :")); formulaire.add(modeleVehicule);
        formulaire.add(new JLabel("Catégorie de permis :")); formulaire.add(categorie);
        formulaire.add(new JLabel("Kilométrage :")); formulaire.add(kilometrage);
        formulaire.add(new JLabel("Prochain entretien (jj/MM/aaaa) :")); formulaire.add(prochainEntretien);
        formulaire.add(new JLabel("État :")); formulaire.add(etat);

        JButton ajouter = new JButton("Ajouter");
        JButton modifier = new JButton("Modifier");
        JButton supprimer = new JButton("Supprimer");
        JButton vider = new JButton("Vider");
        JButton actualiser = new JButton("Actualiser");
        JPanel boutons = new JPanel(new FlowLayout(FlowLayout.LEFT));
        boutons.add(ajouter); boutons.add(modifier); boutons.add(supprimer); boutons.add(vider); boutons.add(actualiser);
        JPanel haut = new JPanel(new BorderLayout(5, 5));
        haut.add(formulaire, BorderLayout.CENTER);
        haut.add(boutons, BorderLayout.SOUTH);
        panneau.add(haut, BorderLayout.NORTH);
        panneau.add(new JScrollPane(tableVehicules), BorderLayout.CENTER);

        ajouter.addActionListener(e -> enregistrerVehicule(false));
        modifier.addActionListener(e -> enregistrerVehicule(true));
        supprimer.addActionListener(e -> supprimerVehicule());
        vider.addActionListener(e -> viderFormulaireVehicule());
        actualiser.addActionListener(e -> actualiser());
        tableVehicules.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && tableVehicules.getSelectedRow() >= 0) chargerVehicule();
        });
        return panneau;
    }

    private JPanel construirePanneauEntretiens() {
        JPanel panneau = new JPanel(new BorderLayout(8, 8));
        JPanel formulaire = new JPanel(new GridLayout(3, 4, 8, 8));
        formulaire.add(new JLabel("Véhicule :")); formulaire.add(vehiculeEntretien);
        formulaire.add(new JLabel("Date de l'intervention (jj/MM/aaaa) :")); formulaire.add(dateIntervention);
        formulaire.add(new JLabel("Description :")); formulaire.add(description);
        formulaire.add(new JLabel("Montant (FCFA) :")); formulaire.add(montant);
        formulaire.add(new JLabel("Prochain entretien (jj/MM/aaaa) :")); formulaire.add(prochainIntervention);
        JButton enregistrer = new JButton("Enregistrer l'entretien");
        JButton actualiser = new JButton("Actualiser");
        JPanel boutons = new JPanel(new FlowLayout(FlowLayout.LEFT));
        boutons.add(enregistrer); boutons.add(actualiser);
        JPanel haut = new JPanel(new BorderLayout(5, 5));
        haut.add(formulaire, BorderLayout.CENTER);
        haut.add(boutons, BorderLayout.SOUTH);
        panneau.add(haut, BorderLayout.NORTH);
        panneau.add(new JScrollPane(tableEntretiens), BorderLayout.CENTER);
        enregistrer.addActionListener(e -> enregistrerEntretien());
        actualiser.addActionListener(e -> actualiser());
        return panneau;
    }

    private void enregistrerVehicule(boolean modification) {
        if (modification && idSelectionne < 0) {
            Messages.erreur(this, "Sélectionnez un véhicule dans le tableau.");
            return;
        }
        try {
            Vehicule vehicule = new Vehicule();
            vehicule.setId(idSelectionne);
            vehicule.setImmatriculation(immatriculation.getText().trim().toUpperCase());
            vehicule.setMarque(marque.getText().trim());
            vehicule.setModele(modeleVehicule.getText().trim());
            vehicule.setCategoriePermis((String) categorie.getSelectedItem());
            vehicule.setKilometrage(Integer.parseInt(kilometrage.getText().trim()));
            vehicule.setProchainEntretien(lireDateOptionnelle(prochainEntretien.getText()));
            vehicule.setEtat((Vehicule.Etat) etat.getSelectedItem());
            if (modification) service.modifier(vehicule);
            else service.ajouter(vehicule);
            Messages.info(this, modification ? "Véhicule modifié." : "Véhicule ajouté.");
            viderFormulaireVehicule();
            actualiser();
        } catch (java.time.format.DateTimeParseException ex) {
            Messages.erreur(this, "Saisissez les dates au format jj/MM/aaaa.");
        } catch (NumberFormatException ex) {
            Messages.erreur(this, "Le kilométrage doit être un nombre entier.");
        } catch (Exception ex) {
            Messages.erreur(this, "Enregistrement du véhicule impossible : " + ex.getMessage());
        }
    }

    private void supprimerVehicule() {
        if (idSelectionne < 0) {
            Messages.erreur(this, "Sélectionnez un véhicule dans le tableau.");
            return;
        }
        int confirmation = JOptionPane.showConfirmDialog(this,
                "Supprimer définitivement ce véhicule ?", "Confirmation", JOptionPane.YES_NO_OPTION);
        if (confirmation != JOptionPane.YES_OPTION) return;
        try {
            service.supprimer(idSelectionne);
            viderFormulaireVehicule();
            actualiser();
        } catch (Exception ex) {
            Messages.erreur(this, "Suppression impossible. Le véhicule peut être lié à une séance ou un entretien. "
                    + ex.getMessage());
        }
    }

    private void enregistrerEntretien() {
        try {
            Vehicule selection = (Vehicule) vehiculeEntretien.getSelectedItem();
            if (selection == null) {
                Messages.erreur(this, "Ajoutez un véhicule avant d'enregistrer un entretien.");
                return;
            }
            Entretien entretien = new Entretien();
            entretien.setVehiculeId(selection.getId());
            entretien.setDateEntretien(LocalDate.parse(dateIntervention.getText().trim(), FORMAT_DATE));
            entretien.setDescription(description.getText().trim());
            entretien.setMontant(Double.parseDouble(montant.getText().trim()));
            entretien.setProchainEntretien(lireDateOptionnelle(prochainIntervention.getText()));
            service.enregistrerEntretien(entretien);
            Messages.info(this, "Entretien enregistré dans l'historique.");
            description.setText(""); montant.setText(""); prochainIntervention.setText("");
            dateIntervention.setText(LocalDate.now().format(FORMAT_DATE));
            actualiser();
        } catch (java.time.format.DateTimeParseException ex) {
            Messages.erreur(this, "Saisissez les dates au format jj/MM/aaaa.");
        } catch (NumberFormatException ex) {
            Messages.erreur(this, "Le montant doit être un nombre.");
        } catch (Exception ex) {
            Messages.erreur(this, "Enregistrement de l'entretien impossible : " + ex.getMessage());
        }
    }

    private void actualiser() {
        try {
            vehicules = service.lister();
            entretiens = service.listerEntretiens();
            modeleVehicules.setRowCount(0);
            for (Vehicule vehicule : vehicules) {
                modeleVehicules.addRow(new Object[]{vehicule.getId(), vehicule.getImmatriculation(),
                        vehicule.getMarque(), vehicule.getModele(), vehicule.getCategoriePermis(),
                        vehicule.getKilometrage(), formaterDate(vehicule.getProchainEntretien()), vehicule.getEtat()});
            }
            vehiculeEntretien.removeAllItems();
            for (Vehicule vehicule : vehicules) vehiculeEntretien.addItem(vehicule);
            modeleEntretiens.setRowCount(0);
            for (Entretien entretien : entretiens) {
                Vehicule vehicule = trouverVehicule(entretien.getVehiculeId());
                modeleEntretiens.addRow(new Object[]{entretien.getDateEntretien().format(FORMAT_DATE),
                        vehicule == null ? "#" + entretien.getVehiculeId() : vehicule.getImmatriculation(),
                        entretien.getDescription(), String.format("%.0f FCFA", entretien.getMontant()),
                        formaterDate(entretien.getProchainEntretien())});
            }
        } catch (Exception ex) {
            Messages.erreur(this, "Chargement des véhicules impossible : " + ex.getMessage());
        }
    }

    private void chargerVehicule() {
        Vehicule vehicule = vehicules.get(tableVehicules.convertRowIndexToModel(tableVehicules.getSelectedRow()));
        idSelectionne = vehicule.getId();
        immatriculation.setText(vehicule.getImmatriculation());
        marque.setText(vehicule.getMarque());
        modeleVehicule.setText(vehicule.getModele());
        categorie.setSelectedItem(vehicule.getCategoriePermis());
        kilometrage.setText(String.valueOf(vehicule.getKilometrage()));
        prochainEntretien.setText(vehicule.getProchainEntretien() == null
                ? "" : vehicule.getProchainEntretien().format(FORMAT_DATE));
        etat.setSelectedItem(vehicule.getEtat());
    }

    private void viderFormulaireVehicule() {
        idSelectionne = -1;
        immatriculation.setText(""); marque.setText(""); modeleVehicule.setText("");
        categorie.setSelectedIndex(0); kilometrage.setText(""); prochainEntretien.setText("");
        etat.setSelectedItem(Vehicule.Etat.DISPONIBLE);
        tableVehicules.clearSelection();
    }

    private Vehicule trouverVehicule(int id) {
        for (Vehicule vehicule : vehicules) if (vehicule.getId() == id) return vehicule;
        return null;
    }

    private LocalDate lireDateOptionnelle(String texte) {
        return texte == null || texte.trim().isEmpty() ? null : LocalDate.parse(texte.trim(), FORMAT_DATE);
    }

    private String formaterDate(LocalDate date) {
        return date == null ? "—" : date.format(FORMAT_DATE);
    }
}
