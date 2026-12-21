package autoecole.ui;

import autoecole.dao.UtilisateurDao;
import autoecole.exceptions.UtilisateurException;
import autoecole.modele.RoleUtilisateur;
import autoecole.modele.Utilisateur;
import autoecole.service.UtilisateurService;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.sql.SQLException;
import java.util.List;

public class AdministrationPanel extends JPanel {

    private final UtilisateurDao utilisateurDao;
    private final UtilisateurService utilisateurService;

    private final JTextField champNom = new JTextField();
    private final JTextField champPrenom = new JTextField();
    private final JTextField champLogin = new JTextField();
    private final JPasswordField champMotDePasse = new JPasswordField();
    private final JComboBox<RoleUtilisateur> comboRole = new JComboBox<>(RoleUtilisateur.values());
    private final JCheckBox caseActif = new JCheckBox("Actif", true);

    private final DefaultTableModel modeleTable;
    private final JTable table;
    private Integer idSelectionne = null;

    public AdministrationPanel() {
        this.utilisateurDao = new UtilisateurDao();
        this.utilisateurService = new UtilisateurService(utilisateurDao);

        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Formulaire
        JPanel panneauForm = new JPanel(new GridLayout(3, 4, 8, 6));
        panneauForm.setBorder(BorderFactory.createTitledBorder("Gestion des utilisateurs"));
        panneauForm.add(new JLabel("Nom :"));
        panneauForm.add(champNom);
        panneauForm.add(new JLabel("Prénom :"));
        panneauForm.add(champPrenom);
        panneauForm.add(new JLabel("Login :"));
        panneauForm.add(champLogin);
        panneauForm.add(new JLabel("Mot de passe :"));
        panneauForm.add(champMotDePasse);
        panneauForm.add(new JLabel("Rôle :"));
        panneauForm.add(comboRole);
        panneauForm.add(new JLabel("Statut :"));
        panneauForm.add(caseActif);

        // Boutons
        JPanel panneauBoutons = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 4));
        JButton btnAjouter = new JButton("Ajouter");
        JButton btnModifier = new JButton("Modifier");
        JButton btnSupprimer = new JButton("Supprimer");
        JButton btnResetMdp = new JButton("Réinitialiser mot de passe");
        JButton btnToggleActif = new JButton("Activer/Désactiver");
        JButton btnRafraichir = new JButton("Rafraîchir");

        btnAjouter.addActionListener(e -> ajouter());
        btnModifier.addActionListener(e -> modifier());
        btnSupprimer.addActionListener(e -> supprimer());
        btnResetMdp.addActionListener(e -> reinitialiserMotDePasse());
        btnToggleActif.addActionListener(e -> basculerActif());
        btnRafraichir.addActionListener(e -> rafraichir());

        panneauBoutons.add(btnAjouter);
        panneauBoutons.add(btnModifier);
        panneauBoutons.add(btnSupprimer);
        panneauBoutons.add(btnResetMdp);
        panneauBoutons.add(btnToggleActif);
        panneauBoutons.add(btnRafraichir);

        JPanel haut = new JPanel(new BorderLayout(4, 4));
        haut.add(panneauForm, BorderLayout.CENTER);
        haut.add(panneauBoutons, BorderLayout.SOUTH);
        add(haut, BorderLayout.NORTH);

        // Table
        modeleTable = new DefaultTableModel(
                new Object[]{"ID", "Nom", "Prénom", "Login", "Rôle", "Actif", "Dernière connexion"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(modeleTable);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                chargerSelection();
            }
        });
        add(new JScrollPane(table), BorderLayout.CENTER);

        rafraichir();
    }

    private void rafraichir() {
        try {
            List<Utilisateur> utilisateurs = utilisateurService.listerTous();
            modeleTable.setRowCount(0);
            for (Utilisateur u : utilisateurs) {
                modeleTable.addRow(new Object[]{
                        u.getId(),
                        u.getNom(),
                        u.getPrenom(),
                        u.getLogin(),
                        u.getRole().name(),
                        u.isActif() ? "Oui" : "Non",
                        u.getDerniereConnexion() == null ? "-" : u.getDerniereConnexion()
                });
            }
        } catch (SQLException ex) {
            Messages.erreur(this, "Erreur lors du chargement : " + ex.getMessage());
        }
    }

    private void chargerSelection() {
        int ligne = table.getSelectedRow();
        if (ligne < 0) {
            idSelectionne = null;
            return;
        }
        idSelectionne = (Integer) modeleTable.getValueAt(ligne, 0);
        champNom.setText(String.valueOf(modeleTable.getValueAt(ligne, 1)));
        champPrenom.setText(String.valueOf(modeleTable.getValueAt(ligne, 2)));
        champLogin.setText(String.valueOf(modeleTable.getValueAt(ligne, 3)));
        comboRole.setSelectedItem(RoleUtilisateur.valueOf(String.valueOf(modeleTable.getValueAt(ligne, 4))));
        caseActif.setSelected("Oui".equals(modeleTable.getValueAt(ligne, 5)));
        champMotDePasse.setText("");
    }

    private void ajouter() {
        try {
            String mdp = new String(champMotDePasse.getPassword());
            RoleUtilisateur role = (RoleUtilisateur) comboRole.getSelectedItem();
            utilisateurService.creer(
                    champNom.getText(), champPrenom.getText(), champLogin.getText(), mdp, role);
            viderFormulaire();
            rafraichir();
            Messages.info(this, "Utilisateur ajouté.");
        } catch (UtilisateurException | SQLException ex) {
            Messages.erreur(this, ex.getMessage());
        }
    }

    private void modifier() {
        if (idSelectionne == null) {
            Messages.erreur(this, "Veuillez sélectionner un utilisateur.");
            return;
        }
        try {
            String mdp = new String(champMotDePasse.getPassword());
            RoleUtilisateur role = (RoleUtilisateur) comboRole.getSelectedItem();
            utilisateurService.modifier(
                    idSelectionne,
                    champNom.getText(),
                    champPrenom.getText(),
                    champLogin.getText(),
                    mdp,
                    role,
                    caseActif.isSelected());
            rafraichir();
            Messages.info(this, "Utilisateur modifié.");
        } catch (UtilisateurException | SQLException ex) {
            Messages.erreur(this, ex.getMessage());
        }
    }

    private void supprimer() {
        if (idSelectionne == null) {
            Messages.erreur(this, "Veuillez sélectionner un utilisateur.");
            return;
        }
        int choix = JOptionPane.showConfirmDialog(
                this, "Supprimer cet utilisateur ?", "Confirmation", JOptionPane.YES_NO_OPTION);
        if (choix != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            utilisateurService.supprimer(idSelectionne);
            viderFormulaire();
            rafraichir();
            Messages.info(this, "Utilisateur supprimé.");
        } catch (UtilisateurException | SQLException ex) {
            Messages.erreur(this, ex.getMessage());
        }
    }

    private void reinitialiserMotDePasse() {
        if (idSelectionne == null) {
            Messages.erreur(this, "Veuillez sélectionner un utilisateur.");
            return;
        }
        JPasswordField champNouveau = new JPasswordField();
        int ok = JOptionPane.showConfirmDialog(
                this, champNouveau, "Nouveau mot de passe (min. 6 caractères)", JOptionPane.OK_CANCEL_OPTION);
        if (ok != JOptionPane.OK_OPTION) {
            return;
        }
        try {
            Utilisateur u = utilisateurDao.trouverParId(idSelectionne);
            if (u == null) {
                Messages.erreur(this, "Utilisateur introuvable.");
                return;
            }
            utilisateurService.modifier(
                    u.getId(), u.getNom(), u.getPrenom(), u.getLogin(),
                    new String(champNouveau.getPassword()), u.getRole(), u.isActif());
            rafraichir();
            Messages.info(this, "Mot de passe réinitialisé.");
        } catch (UtilisateurException | SQLException ex) {
            Messages.erreur(this, ex.getMessage());
        }
    }

    private void basculerActif() {
        if (idSelectionne == null) {
            Messages.erreur(this, "Veuillez sélectionner un utilisateur.");
            return;
        }
        try {
            Utilisateur u = utilisateurDao.trouverParId(idSelectionne);
            if (u == null) {
                Messages.erreur(this, "Utilisateur introuvable.");
                return;
            }
            utilisateurService.modifier(
                    u.getId(), u.getNom(), u.getPrenom(), u.getLogin(),
                    "", u.getRole(), !u.isActif());
            rafraichir();
            Messages.info(this, u.isActif() ? "Utilisateur désactivé." : "Utilisateur activé.");
        } catch (UtilisateurException | SQLException ex) {
            Messages.erreur(this, ex.getMessage());
        }
    }

    private void viderFormulaire() {
        idSelectionne = null;
        champNom.setText("");
        champPrenom.setText("");
        champLogin.setText("");
        champMotDePasse.setText("");
        comboRole.setSelectedIndex(0);
        caseActif.setSelected(true);
        table.clearSelection();
    }
}
