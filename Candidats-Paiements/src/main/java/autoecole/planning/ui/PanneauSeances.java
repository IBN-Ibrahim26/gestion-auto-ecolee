package autoecole.planning.ui;

import autoecole.modele.Candidat;
import autoecole.planning.modele.Moniteur;
import autoecole.planning.modele.Seance;
import autoecole.planning.modele.Vehicule;
import autoecole.planning.service.MoniteurService;
import autoecole.planning.service.SeanceService;
import autoecole.planning.service.VehiculeService;
import autoecole.service.CandidatService;
import autoecole.ui.Messages;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Planification des séances de code et de conduite. */
public class PanneauSeances extends JPanel {

    private static final DateTimeFormatter FORMAT_DATE = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    private final CandidatService candidatService = new CandidatService();
    private final MoniteurService moniteurService = new MoniteurService();
    private final VehiculeService vehiculeService = new VehiculeService();
    private final SeanceService seanceService = new SeanceService();

    private final JComboBox<Candidat> candidat = new JComboBox<>();
    private final JComboBox<Moniteur> moniteur = new JComboBox<>();
    private final JComboBox<Seance.Type> type = new JComboBox<>(Seance.Type.values());
    private final JComboBox<Vehicule> vehicule = new JComboBox<>();
    private final JTextField date = new JTextField(18);
    private final JTextField duree = new JTextField("60", 5);
    private final JTextArea notes = new JTextArea(2, 30);
    private final DefaultTableModel modele = new DefaultTableModel(new String[]{
            "ID", "Date et heure", "Candidat", "Moniteur", "Type", "Véhicule", "Durée", "Statut", "Notes"
    }, 0) {
        @Override public boolean isCellEditable(int row, int column) { return false; }
    };
    private final JTable table = new JTable(modele);
    private List<Candidat> candidats = new ArrayList<>();
    private List<Moniteur> moniteurs = new ArrayList<>();
    private List<Vehicule> vehicules = new ArrayList<>();
    private List<Seance> seances = new ArrayList<>();
    private final Map<Integer, Candidat> candidatsParId = new HashMap<>();
    private final Map<Integer, Moniteur> moniteursParId = new HashMap<>();
    private final Map<Integer, Vehicule> vehiculesParId = new HashMap<>();
    private int idSelectionne = -1;

    public PanneauSeances() {
        setLayout(new BorderLayout(8, 8));
        date.setText(LocalDateTime.now().plusDays(1).withSecond(0).withNano(0).format(FORMAT_DATE));
        notes.setLineWrap(true);
        notes.setWrapStyleWord(true);

        JPanel formulaire = new JPanel(new GridLayout(4, 4, 8, 8));
        formulaire.add(new JLabel("Candidat :")); formulaire.add(candidat);
        formulaire.add(new JLabel("Moniteur :")); formulaire.add(moniteur);
        formulaire.add(new JLabel("Type :")); formulaire.add(type);
        formulaire.add(new JLabel("Véhicule (conduite) :")); formulaire.add(vehicule);
        formulaire.add(new JLabel("Début (jj/MM/aaaa HH:mm) :")); formulaire.add(date);
        formulaire.add(new JLabel("Durée (minutes) :")); formulaire.add(duree);
        formulaire.add(new JLabel("Notes :")); formulaire.add(new JScrollPane(notes));

        JButton planifier = new JButton("Planifier");
        JButton modifier = new JButton("Modifier");
        JButton terminer = new JButton("Marquer terminée");
        JButton annuler = new JButton("Annuler la séance");
        JButton vider = new JButton("Vider");
        JButton actualiser = new JButton("Actualiser");
        JPanel boutons = new JPanel(new FlowLayout(FlowLayout.LEFT));
        boutons.add(planifier); boutons.add(modifier); boutons.add(terminer);
        boutons.add(annuler); boutons.add(vider); boutons.add(actualiser);

        JPanel haut = new JPanel(new BorderLayout(5, 5));
        haut.add(formulaire, BorderLayout.CENTER);
        haut.add(boutons, BorderLayout.SOUTH);
        add(haut, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);

        candidat.addActionListener(e -> filtrerVehicules());
        type.addActionListener(e -> filtrerVehicules());
        planifier.addActionListener(e -> enregistrer(false));
        modifier.addActionListener(e -> enregistrer(true));
        terminer.addActionListener(e -> changerStatut(Seance.Statut.TERMINEE));
        annuler.addActionListener(e -> changerStatut(Seance.Statut.ANNULEE));
        vider.addActionListener(e -> viderFormulaire());
        actualiser.addActionListener(e -> actualiser());
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && table.getSelectedRow() >= 0) chargerSelection();
        });
        actualiser();
    }

    private void enregistrer(boolean modification) {
        if (modification && idSelectionne < 0) {
            Messages.erreur(this, "Sélectionnez une séance à modifier.");
            return;
        }
        try {
            Candidat candidatChoisi = (Candidat) candidat.getSelectedItem();
            Moniteur moniteurChoisi = (Moniteur) moniteur.getSelectedItem();
            if (candidatChoisi == null || moniteurChoisi == null) {
                Messages.erreur(this, "Ajoutez au moins un candidat et un moniteur actif avant de planifier.");
                return;
            }
            Seance seance = lireFormulaire();
            seance.setId(idSelectionne);
            seance.setCandidatId(candidatChoisi.getId());
            seance.setMoniteurId(moniteurChoisi.getId());
            seance.setStatut(Seance.Statut.PLANIFIEE);
            if (seance.getType() == Seance.Type.CONDUITE) {
                Vehicule vehiculeChoisi = (Vehicule) vehicule.getSelectedItem();
                if (vehiculeChoisi == null) {
                    Messages.erreur(this, "Aucun véhicule compatible n'est disponible pour cette séance.");
                    return;
                }
                seance.setVehiculeId(vehiculeChoisi.getId());
            }
            seanceService.enregistrer(seance);
            Messages.info(this, modification ? "Séance modifiée." : "Séance planifiée.");
            viderFormulaire();
            actualiser();
        } catch (java.time.format.DateTimeParseException ex) {
            Messages.erreur(this, "Saisissez la date au format jj/MM/aaaa HH:mm.");
        } catch (NumberFormatException ex) {
            Messages.erreur(this, "La durée doit être un nombre de minutes.");
        } catch (Exception ex) {
            Messages.erreur(this, "Planification impossible : " + ex.getMessage());
        }
    }

    private Seance lireFormulaire() {
        Seance seance = new Seance();
        seance.setType((Seance.Type) type.getSelectedItem());
        seance.setDebut(LocalDateTime.parse(date.getText().trim(), FORMAT_DATE));
        seance.setDureeMinutes(Integer.parseInt(duree.getText().trim()));
        seance.setNotes(notes.getText().trim());
        return seance;
    }

    private void changerStatut(Seance.Statut statut) {
        if (idSelectionne < 0) {
            Messages.erreur(this, "Sélectionnez une séance dans le tableau.");
            return;
        }
        try {
            Seance seance = trouverSelection();
            seance.setStatut(statut);
            seanceService.enregistrer(seance);
            viderFormulaire();
            actualiser();
        } catch (Exception ex) {
            Messages.erreur(this, "Mise à jour de la séance impossible : " + ex.getMessage());
        }
    }

    private void actualiser() {
        try {
            candidats = candidatService.lister();
            moniteurs = moniteurService.listerActifs();
            vehicules = vehiculeService.lister();
            seances = seanceService.lister();
            candidatsParId.clear();
            moniteursParId.clear();
            vehiculesParId.clear();
            for (Candidat value : candidats) candidatsParId.put(value.getId(), value);
            for (Moniteur value : moniteurs) moniteursParId.put(value.getId(), value);
            for (Vehicule value : vehicules) vehiculesParId.put(value.getId(), value);
            candidat.removeAllItems();
            for (Candidat value : candidats) candidat.addItem(value);
            moniteur.removeAllItems();
            for (Moniteur value : moniteurs) moniteur.addItem(value);
            filtrerVehicules();
            modele.setRowCount(0);
            for (Seance seance : seances) {
                Candidat candidatLigne = candidatsParId.get(seance.getCandidatId());
                Moniteur moniteurLigne = moniteursParId.get(seance.getMoniteurId());
                Vehicule vehiculeLigne = seance.getVehiculeId() == null
                        ? null : vehiculesParId.get(seance.getVehiculeId());
                modele.addRow(new Object[]{seance.getId(), seance.getDebut().format(FORMAT_DATE),
                        candidatLigne == null ? "#" + seance.getCandidatId()
                                : candidatLigne.getPrenom() + " " + candidatLigne.getNom(),
                        moniteurLigne == null ? "#" + seance.getMoniteurId()
                                : moniteurLigne.getPrenom() + " " + moniteurLigne.getNom(),
                        seance.getType(), vehiculeLigne == null ? "—" : vehiculeLigne.getImmatriculation(),
                        seance.getDureeMinutes() + " min", seance.getStatut(), seance.getNotes()});
            }
        } catch (Exception ex) {
            Messages.erreur(this, "Chargement du planning impossible : " + ex.getMessage());
        }
    }

    private void filtrerVehicules() {
        Object selection = vehicule.getSelectedItem();
        Integer ancienId = selection instanceof Vehicule ? ((Vehicule) selection).getId() : null;
        vehicule.removeAllItems();
        Candidat candidatChoisi = (Candidat) candidat.getSelectedItem();
        boolean conduite = type.getSelectedItem() == Seance.Type.CONDUITE;
        vehicule.setEnabled(conduite);
        if (!conduite || candidatChoisi == null) return;
        for (Vehicule value : vehicules) {
            boolean compatible = value.getCategoriePermis().equalsIgnoreCase(candidatChoisi.getCategoriePermis());
            boolean disponible = value.getEtat() == Vehicule.Etat.DISPONIBLE || value.getId() == idVehiculeSelectionne();
            if (compatible && disponible) vehicule.addItem(value);
        }
        if (ancienId != null) {
            for (int i = 0; i < vehicule.getItemCount(); i++) {
                if (vehicule.getItemAt(i).getId() == ancienId) vehicule.setSelectedIndex(i);
            }
        }
    }

    private int idVehiculeSelectionne() {
        if (idSelectionne < 0) return -1;
        for (Seance value : seances) {
            if (value.getId() == idSelectionne && value.getVehiculeId() != null) return value.getVehiculeId();
        }
        return -1;
    }

    private void chargerSelection() {
        Seance seance = trouverSelection();
        if (seance == null) return;
        idSelectionne = seance.getId();
        type.setSelectedItem(seance.getType());
        selectionnerCandidat(seance.getCandidatId());
        selectionnerMoniteur(seance.getMoniteurId());
        filtrerVehicules();
        if (seance.getVehiculeId() != null) {
            for (int i = 0; i < vehicule.getItemCount(); i++) {
                if (vehicule.getItemAt(i).getId() == seance.getVehiculeId()) vehicule.setSelectedIndex(i);
            }
        }
        date.setText(seance.getDebut().format(FORMAT_DATE));
        duree.setText(String.valueOf(seance.getDureeMinutes()));
        notes.setText(seance.getNotes() == null ? "" : seance.getNotes());
    }

    private Seance trouverSelection() {
        if (table.getSelectedRow() < 0) return null;
        return seances.get(table.convertRowIndexToModel(table.getSelectedRow()));
    }

    private void selectionnerCandidat(int id) {
        for (int i = 0; i < candidat.getItemCount(); i++) {
            if (candidat.getItemAt(i).getId() == id) candidat.setSelectedIndex(i);
        }
    }

    private void selectionnerMoniteur(int id) {
        for (int i = 0; i < moniteur.getItemCount(); i++) {
            if (moniteur.getItemAt(i).getId() == id) moniteur.setSelectedIndex(i);
        }
    }

    private void viderFormulaire() {
        idSelectionne = -1;
        table.clearSelection();
        type.setSelectedItem(Seance.Type.CODE);
        date.setText(LocalDateTime.now().plusDays(1).withSecond(0).withNano(0).format(FORMAT_DATE));
        duree.setText("60");
        notes.setText("");
        filtrerVehicules();
    }
}
