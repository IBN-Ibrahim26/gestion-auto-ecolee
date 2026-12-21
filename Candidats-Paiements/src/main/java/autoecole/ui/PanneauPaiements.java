package autoecole.ui;

import autoecole.modele.Candidat;
import autoecole.modele.Paiement;
import autoecole.service.CandidatService;
import autoecole.service.PaiementService;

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

/** Écran des paiements et des versements. */
public class PanneauPaiements extends JPanel implements ActionListener {

    private CandidatService candidatService = new CandidatService();
    private PaiementService paiementService = new PaiementService();

    private JComboBox<Candidat> comboCandidat = new JComboBox<>();
    private JButton boutonActualiser = new JButton("Actualiser la liste");

    private JLabel labelTotal = new JLabel("-");
    private JLabel labelVerse = new JLabel("-");
    private JLabel labelReste = new JLabel("-");

    private JTextField champMontant = new JTextField(10);
    private JComboBox<String> comboMode = new JComboBox<>(new String[]{"Espèces", "Wave", "Orange Money", "Virement"});
    private JComboBox<String> comboType = new JComboBox<>(new String[]{"INSCRIPTION", "TRANCHE"});
    private JButton boutonVerser = new JButton("Enregistrer le versement");

    private DefaultTableModel modele = new DefaultTableModel(new String[]{"Date", "Montant", "Mode", "Type"}, 0);
    private JTable table = new JTable(modele);

    public PanneauPaiements() {
        setLayout(new BorderLayout(10, 10));
        table.setDefaultEditor(Object.class, null);

        // Ligne 1 : choix du candidat
        JPanel ligne1 = new JPanel(new FlowLayout(FlowLayout.LEFT));
        ligne1.add(new JLabel("Candidat :"));
        ligne1.add(comboCandidat);
        ligne1.add(boutonActualiser);

        // Ligne 2 : situation financière
        JPanel ligne2 = new JPanel(new GridLayout(1, 6, 8, 8));
        ligne2.add(new JLabel("Montant total :"));
        ligne2.add(labelTotal);
        ligne2.add(new JLabel("Déjà versé :"));
        ligne2.add(labelVerse);
        ligne2.add(new JLabel("Reste à payer :"));
        ligne2.add(labelReste);

        // Ligne 3 : nouveau versement
        JPanel ligne3 = new JPanel(new FlowLayout(FlowLayout.LEFT));
        ligne3.add(new JLabel("Montant (FCFA) :"));
        ligne3.add(champMontant);
        ligne3.add(new JLabel("Mode :"));
        ligne3.add(comboMode);
        ligne3.add(new JLabel("Type :"));
        ligne3.add(comboType);
        ligne3.add(boutonVerser);

        JPanel haut = new JPanel(new GridLayout(3, 1, 5, 5));
        haut.add(ligne1);
        haut.add(ligne2);
        haut.add(ligne3);

        add(haut, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);

        comboCandidat.addActionListener(this);
        boutonActualiser.addActionListener(this);
        boutonVerser.addActionListener(this);

        actualiser();
    }

    public void actionPerformed(ActionEvent e) {
        Object source = e.getSource();
        if (source == comboCandidat) {
            rafraichir();
        } else if (source == boutonActualiser) {
            actualiser();
        } else if (source == boutonVerser) {
            enregistrerVersement();
        }
    }

    private void enregistrerVersement() {
        Candidat candidat = (Candidat) comboCandidat.getSelectedItem();
        if (candidat == null) {
            Messages.erreur(this, "Choisissez d'abord un candidat.");
            return;
        }
        try {
            Paiement p = new Paiement();
            p.setCandidatId(candidat.getId());
            p.setMontant(Double.parseDouble(champMontant.getText().trim()));
            p.setMode((String) comboMode.getSelectedItem());
            p.setType((String) comboType.getSelectedItem());

            paiementService.enregistrerVersement(p);

            champMontant.setText("");
            rafraichir();
            Messages.info(this, "Versement enregistré.");
        } catch (NumberFormatException ex) {
            Messages.erreur(this, "Le montant doit être un nombre (ex : 25000).");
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

    /** Affiche les montants et l'historique du candidat choisi. */
    private void rafraichir() {
        modele.setRowCount(0);
        Candidat choisi = (Candidat) comboCandidat.getSelectedItem();
        if (choisi == null) {
            labelTotal.setText("-");
            labelVerse.setText("-");
            labelReste.setText("-");
            return;
        }
        try {
            int id = choisi.getId();
            Candidat c = candidatService.trouver(id);   // données à jour
            labelTotal.setText((long) c.getMontantTotal() + " FCFA");
            labelVerse.setText((long) paiementService.totalVerse(id) + " FCFA");
            labelReste.setText((long) paiementService.resteAPayer(id) + " FCFA");

            for (Paiement p : paiementService.historique(id)) {
                modele.addRow(new Object[]{p.getDatePaiement(), (long) p.getMontant() + " FCFA",
                        p.getMode(), p.getType()});
            }
        } catch (Exception ex) {
            Messages.erreur(this, ex.getMessage());
        }
    }
}
