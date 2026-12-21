package autoecole.ui;

import autoecole.modele.Candidat;
import autoecole.modele.Examen;
import autoecole.service.CandidatService;
import autoecole.service.ExamenService;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.time.LocalDate;

/** Écran des examens (code et conduite) et de leurs résultats. */
public class PanneauExamens extends JPanel implements ActionListener {

    private CandidatService candidatService = new CandidatService();
    private ExamenService examenService = new ExamenService();

    private JComboBox<Candidat> comboCandidat = new JComboBox<>();
    private JButton boutonActualiser = new JButton("Actualiser la liste");
    private JLabel labelStatut = new JLabel("-");

    private JComboBox<String> comboType = new JComboBox<>(new String[]{"CODE", "CONDUITE"});
    private JTextField champDate = new JTextField(LocalDate.now().toString(), 10);
    private JComboBox<String> comboResultat = new JComboBox<>(new String[]{"ADMIS", "AJOURNE"});
    private JButton boutonEnregistrer = new JButton("Enregistrer l'examen");

    private DefaultTableModel modele = new DefaultTableModel(new String[]{"Date", "Type", "Résultat"}, 0);
    private JTable table = new JTable(modele);

    public PanneauExamens() {
        setLayout(new BorderLayout(10, 10));
        table.setDefaultEditor(Object.class, null);

        // Ligne 1 : candidat et statut
        JPanel ligne1 = new JPanel(new FlowLayout(FlowLayout.LEFT));
        ligne1.add(new JLabel("Candidat :"));
        ligne1.add(comboCandidat);
        ligne1.add(boutonActualiser);
        ligne1.add(new JLabel("   Statut :"));
        ligne1.add(labelStatut);

        // Ligne 2 : nouvel examen
        JPanel ligne2 = new JPanel(new FlowLayout(FlowLayout.LEFT));
        ligne2.add(new JLabel("Type :"));
        ligne2.add(comboType);
        ligne2.add(new JLabel("Date :"));
        ligne2.add(champDate);
        ligne2.add(new JLabel("Résultat :"));
        ligne2.add(comboResultat);
        ligne2.add(boutonEnregistrer);

        JPanel haut = new JPanel(new GridLayout(2, 1, 5, 5));
        haut.add(ligne1);
        haut.add(ligne2);

        add(haut, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);

        comboCandidat.addActionListener(this);
        boutonActualiser.addActionListener(this);
        boutonEnregistrer.addActionListener(this);

        actualiser();
    }

    public void actionPerformed(ActionEvent e) {
        Object source = e.getSource();
        if (source == comboCandidat) {
            rafraichir();
        } else if (source == boutonActualiser) {
            actualiser();
        } else if (source == boutonEnregistrer) {
            enregistrerExamen();
        }
    }

    private void enregistrerExamen() {
        Candidat candidat = (Candidat) comboCandidat.getSelectedItem();
        if (candidat == null) {
            Messages.erreur(this, "Choisissez d'abord un candidat.");
            return;
        }
        try {
            Examen e = new Examen();
            e.setCandidatId(candidat.getId());
            e.setType((String) comboType.getSelectedItem());
            e.setDateExamen(champDate.getText().trim());
            e.setResultat((String) comboResultat.getSelectedItem());

            examenService.enregistrer(e);

            rafraichir();
            Messages.info(this, "Examen enregistré.");
        } catch (Exception ex) {
            Messages.erreur(this, ex.getMessage());
        }
    }

    /** Recharge la liste des candidats dans la liste déroulante. */
    public void actualiser() {
        try {
            comboCandidat.removeAllItems();
            for (Candidat c : candidatService.lister()) {
                comboCandidat.addItem(c);
            }
        } catch (Exception ex) {
            Messages.erreur(this, ex.getMessage());
        }
        rafraichir();
    }

    /** Affiche le statut et l'historique du candidat choisi. */
    private void rafraichir() {
        modele.setRowCount(0);
        Candidat choisi = (Candidat) comboCandidat.getSelectedItem();
        if (choisi == null) {
            labelStatut.setText("-");
            return;
        }
        try {
            int id = choisi.getId();
            labelStatut.setText(candidatService.trouver(id).getStatut());   // statut à jour
            for (Examen e : examenService.historique(id)) {
                modele.addRow(new Object[]{e.getDateExamen(), e.getType(), e.getResultat()});
            }
        } catch (Exception ex) {
            Messages.erreur(this, ex.getMessage());
        }
    }
}
