package autoecole.ui;

import autoecole.modele.Candidat;
import autoecole.service.CandidatService;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.List;

/** Écran d'inscription et de gestion des candidats. */
public class PanneauCandidats extends JPanel implements ActionListener, ListSelectionListener {

    private CandidatService service = new CandidatService();

    // Champs du formulaire
    private JTextField champNom = new JTextField();
    private JTextField champPrenom = new JTextField();
    private JTextField champTelephone = new JTextField();
    private JTextField champAdresse = new JTextField();
    private JTextField champNaissance = new JTextField();
    private JComboBox<String> comboCategorie = new JComboBox<>(new String[]{"A", "B", "C", "D"});
    private JTextField champMontant = new JTextField();

    // Boutons
    private JButton boutonInscrire = new JButton("Inscrire");
    private JButton boutonModifier = new JButton("Modifier");
    private JButton boutonSupprimer = new JButton("Supprimer");
    private JButton boutonVider = new JButton("Vider le formulaire");
    private JTextField champRecherche = new JTextField(15);
    private JButton boutonRechercher = new JButton("Rechercher");
    private JButton boutonTout = new JButton("Tout afficher");

    // Tableau
    private DefaultTableModel modele = new DefaultTableModel(
            new String[]{"ID", "Nom", "Prénom", "Téléphone", "Catégorie", "Inscription", "Montant total", "Statut"}, 0);
    private JTable table = new JTable(modele);

    private List<Candidat> liste = new ArrayList<>();   // candidats affichés dans le tableau
    private int idSelectionne = -1;                     // -1 = aucun candidat choisi

    public PanneauCandidats() {
        setLayout(new BorderLayout(10, 10));
        table.setDefaultEditor(Object.class, null);   // empêche de modifier les cases du tableau

        // Formulaire (4 lignes, 4 colonnes)
        JPanel formulaire = new JPanel(new GridLayout(4, 4, 8, 8));
        formulaire.add(new JLabel("Nom :"));
        formulaire.add(champNom);
        formulaire.add(new JLabel("Prénom :"));
        formulaire.add(champPrenom);
        formulaire.add(new JLabel("Téléphone :"));
        formulaire.add(champTelephone);
        formulaire.add(new JLabel("Adresse :"));
        formulaire.add(champAdresse);
        formulaire.add(new JLabel("Date de naissance :"));
        formulaire.add(champNaissance);
        formulaire.add(new JLabel("Catégorie de permis :"));
        formulaire.add(comboCategorie);
        formulaire.add(new JLabel("Montant total (FCFA) :"));
        formulaire.add(champMontant);

        // Boutons du formulaire
        JPanel boutons = new JPanel(new FlowLayout(FlowLayout.LEFT));
        boutons.add(boutonInscrire);
        boutons.add(boutonModifier);
        boutons.add(boutonSupprimer);
        boutons.add(boutonVider);

        JPanel haut = new JPanel(new BorderLayout());
        haut.add(formulaire, BorderLayout.CENTER);
        haut.add(boutons, BorderLayout.SOUTH);

        // Recherche
        JPanel recherche = new JPanel(new FlowLayout(FlowLayout.LEFT));
        recherche.add(new JLabel("Nom ou prénom :"));
        recherche.add(champRecherche);
        recherche.add(boutonRechercher);
        recherche.add(boutonTout);

        JPanel centre = new JPanel(new BorderLayout());
        centre.add(recherche, BorderLayout.NORTH);
        centre.add(new JScrollPane(table), BorderLayout.CENTER);

        add(haut, BorderLayout.NORTH);
        add(centre, BorderLayout.CENTER);

        // On "écoute" les boutons et le tableau
        boutonInscrire.addActionListener(this);
        boutonModifier.addActionListener(this);
        boutonSupprimer.addActionListener(this);
        boutonVider.addActionListener(this);
        boutonRechercher.addActionListener(this);
        boutonTout.addActionListener(this);
        table.getSelectionModel().addListSelectionListener(this);

        actualiser();
    }

    /** Appelée quand on clique sur un bouton. */
    public void actionPerformed(ActionEvent e) {
        Object bouton = e.getSource();
        if (bouton == boutonInscrire) {
            inscrire();
        } else if (bouton == boutonModifier) {
            modifier();
        } else if (bouton == boutonSupprimer) {
            supprimer();
        } else if (bouton == boutonVider) {
            viderFormulaire();
        } else if (bouton == boutonRechercher) {
            rechercher();
        } else if (bouton == boutonTout) {
            actualiser();
        }
    }

    /** Appelée quand on clique sur une ligne du tableau : on remplit le formulaire. */
    public void valueChanged(ListSelectionEvent e) {
        int ligne = table.getSelectedRow();
        if (!e.getValueIsAdjusting() && ligne >= 0) {
            Candidat c = liste.get(ligne);
            idSelectionne = c.getId();
            champNom.setText(c.getNom());
            champPrenom.setText(c.getPrenom());
            champTelephone.setText(c.getTelephone());
            champAdresse.setText(c.getAdresse());
            champNaissance.setText(c.getDateNaissance());
            comboCategorie.setSelectedItem(c.getCategoriePermis());
            champMontant.setText(String.valueOf((long) c.getMontantTotal()));
        }
    }

    private void inscrire() {
        try {
            Candidat c = lireFormulaire();
            service.inscrire(c);
            Messages.info(this, "Candidat inscrit avec succès.");
            viderFormulaire();
            actualiser();
        } catch (NumberFormatException ex) {
            Messages.erreur(this, "Le montant total doit être un nombre (ex : 150000).");
        } catch (Exception ex) {
            Messages.erreur(this, ex.getMessage());
        }
    }

    private void modifier() {
        if (idSelectionne == -1) {
            Messages.erreur(this, "Cliquez d'abord sur un candidat dans le tableau.");
            return;
        }
        try {
            Candidat c = lireFormulaire();
            c.setId(idSelectionne);
            service.modifier(c);
            Messages.info(this, "Candidat modifié.");
            actualiser();
        } catch (NumberFormatException ex) {
            Messages.erreur(this, "Le montant total doit être un nombre (ex : 150000).");
        } catch (Exception ex) {
            Messages.erreur(this, ex.getMessage());
        }
    }

    private void supprimer() {
        if (idSelectionne == -1) {
            Messages.erreur(this, "Cliquez d'abord sur un candidat dans le tableau.");
            return;
        }
        int reponse = JOptionPane.showConfirmDialog(this, "Supprimer ce candidat ?", "Confirmation",
                JOptionPane.YES_NO_OPTION);
        if (reponse != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            service.supprimer(idSelectionne);
            Messages.info(this, "Candidat supprimé.");
            viderFormulaire();
            actualiser();
        } catch (Exception ex) {
            Messages.erreur(this, ex.getMessage());
        }
    }

    private void rechercher() {
        try {
            afficher(service.rechercher(champRecherche.getText().trim()));
        } catch (Exception ex) {
            Messages.erreur(this, ex.getMessage());
        }
    }

    /** Recharge tous les candidats dans le tableau. */
    public void actualiser() {
        try {
            afficher(service.lister());
        } catch (Exception ex) {
            Messages.erreur(this, ex.getMessage());
        }
    }

    /** Affiche une liste de candidats dans le tableau. */
    private void afficher(List<Candidat> candidats) {
        liste = candidats;
        modele.setRowCount(0);   // vide le tableau
        for (Candidat c : candidats) {
            modele.addRow(new Object[]{c.getId(), c.getNom(), c.getPrenom(), c.getTelephone(),
                    c.getCategoriePermis(), c.getDateInscription(), (long) c.getMontantTotal() + " FCFA",
                    c.getStatut()});
        }
    }

    /** Crée un Candidat avec ce qui est écrit dans le formulaire. */
    private Candidat lireFormulaire() {
        Candidat c = new Candidat();
        c.setNom(champNom.getText().trim());
        c.setPrenom(champPrenom.getText().trim());
        c.setTelephone(champTelephone.getText().trim());
        c.setAdresse(champAdresse.getText().trim());
        c.setDateNaissance(champNaissance.getText().trim());
        c.setCategoriePermis((String) comboCategorie.getSelectedItem());
        c.setMontantTotal(Double.parseDouble(champMontant.getText().trim()));   // erreur si ce n'est pas un nombre
        return c;
    }

    private void viderFormulaire() {
        idSelectionne = -1;
        champNom.setText("");
        champPrenom.setText("");
        champTelephone.setText("");
        champAdresse.setText("");
        champNaissance.setText("");
        comboCategorie.setSelectedIndex(0);
        champMontant.setText("");
        table.clearSelection();
    }
}
