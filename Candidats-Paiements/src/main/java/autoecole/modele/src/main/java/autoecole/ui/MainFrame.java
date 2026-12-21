package autoecole.ui;

import autoecole.modele.RoleUtilisateur;
import autoecole.modele.Utilisateur;
import autoecole.planning.ui.PanneauPlanning;

import javax.swing.BorderFactory;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import java.awt.BorderLayout;

/** Fenêtre principale de l'application avec navigation par onglets et menus. */
public class MainFrame extends JFrame {

    private final Utilisateur utilisateurConnecte;
    private final JTabbedPane onglets;
    private int indexAdministration = -1;

    public MainFrame(Utilisateur utilisateurConnecte) {
        this.utilisateurConnecte = utilisateurConnecte;

        setTitle("Gestion Auto-École");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1200, 700);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        onglets = new JTabbedPane();
        onglets.addTab("Tableau de bord", new TableauDeBordPanel());
        onglets.addTab("Candidats", new PanneauCandidats());
        onglets.addTab("Paiements", new PanneauPaiements());
        onglets.addTab("Examens", new PanneauExamens());
        onglets.addTab("Planning", new PanneauPlanning());

        boolean estAdmin = utilisateurConnecte != null
                && utilisateurConnecte.getRole() == RoleUtilisateur.ADMIN;
        if (estAdmin) {
            indexAdministration = onglets.getTabCount();
            onglets.addTab("Administration", new AdministrationPanel());
        }

        setJMenuBar(construireMenuBar(estAdmin));
        add(construireBandeauSuperieur(), BorderLayout.NORTH);
        add(onglets, BorderLayout.CENTER);
        add(construireBarreEtat(), BorderLayout.SOUTH);
    }

    private JPanel construireBandeauSuperieur() {
        JPanel bandeau = new JPanel(new BorderLayout());
        bandeau.setBackground(Theme.BG_HEADER);
        bandeau.setBorder(BorderFactory.createEmptyBorder(12, 18, 12, 18));

        JLabel titre = new JLabel("Auto-École — Gestion administrative");
        titre.setFont(new java.awt.Font("SansSerif", java.awt.Font.BOLD, 16));
        titre.setForeground(Theme.TEXT_ON_DARK);
        bandeau.add(titre, BorderLayout.WEST);

        if (utilisateurConnecte != null) {
            JLabel utilisateur = new JLabel(
                    utilisateurConnecte.getPrenom() + " " + utilisateurConnecte.getNom()
                            + "  ·  " + utilisateurConnecte.getRole().name());
            utilisateur.setFont(Theme.FONT_SMALL);
            utilisateur.setForeground(Theme.TEXT_MUTED_DARK);
            bandeau.add(utilisateur, BorderLayout.EAST);
        }
        return bandeau;
    }

    private JMenuBar construireMenuBar(boolean estAdmin) {
        JMenuBar barreMenu = new JMenuBar();

        // Fichier
        JMenu menuFichier = new JMenu("Fichier");
        JMenuItem itemDeconnexion = new JMenuItem("Déconnexion");
        itemDeconnexion.addActionListener(e -> {
            int choix = JOptionPane.showConfirmDialog(
                    this, "Voulez-vous vous déconnecter ?", "Déconnexion", JOptionPane.YES_NO_OPTION);
            if (choix == JOptionPane.YES_OPTION) {
                Session.deconnecter(this);
            }
        });
        JMenuItem itemQuitter = new JMenuItem("Quitter");
        itemQuitter.addActionListener(e -> {
            int choix = JOptionPane.showConfirmDialog(
                    this, "Voulez-vous quitter l'application ?", "Quitter", JOptionPane.YES_NO_OPTION);
            if (choix == JOptionPane.YES_OPTION) {
                System.exit(0);
            }
        });
        menuFichier.add(itemDeconnexion);
        menuFichier.addSeparator();
        menuFichier.add(itemQuitter);

        // Administration
        JMenu menuAdmin = new JMenu("Administration");
        JMenuItem itemGestionUtilisateurs = new JMenuItem("Gestion des utilisateurs");
        itemGestionUtilisateurs.setEnabled(estAdmin);
        itemGestionUtilisateurs.addActionListener(e -> {
            if (indexAdministration >= 0) {
                onglets.setSelectedIndex(indexAdministration);
            }
        });
        JMenuItem itemTableauDeBord = new JMenuItem("Tableau de bord");
        itemTableauDeBord.addActionListener(e -> onglets.setSelectedIndex(0));
        menuAdmin.add(itemGestionUtilisateurs);
        menuAdmin.add(itemTableauDeBord);

        // Aide
        JMenu menuAide = new JMenu("Aide");
        JMenuItem itemAPropos = new JMenuItem("À propos");
        itemAPropos.addActionListener(e -> JOptionPane.showMessageDialog(
                this,
                "Projet L2 TDSI - Option MCS\n"
                        + "UCAD - FST - Département Mathématiques et Informatique\n\n"
                        + "Réalisé par :\n"
                        + "- Pape Samba Mbodji (candidats, paiements, examens)\n"
                        + "- Papa Diouldé Mamadou Thioube (planning, moniteurs, véhicules)\n"
                        + "- Khadija Diallo (infrastructure, authentification, tableau de bord)\n\n"
                        + "Année universitaire 2025-2026",
                "Gestion d'une Auto-École",
                JOptionPane.INFORMATION_MESSAGE));
        menuAide.add(itemAPropos);

        barreMenu.add(menuFichier);
        barreMenu.add(menuAdmin);
        barreMenu.add(menuAide);
        return barreMenu;
    }

    private JPanel construireBarreEtat() {
        JPanel barre = new JPanel(new BorderLayout());
        barre.setBackground(Theme.BG_CARD);
        barre.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, Theme.BORDER),
                BorderFactory.createEmptyBorder(5, 14, 5, 14)));
        String texte = utilisateurConnecte == null
                ? "Non connecté"
                : "Connecté : " + utilisateurConnecte.getPrenom() + " "
                + utilisateurConnecte.getNom() + " (" + utilisateurConnecte.getRole().name() + ")";
        JLabel labelGauche = new JLabel(texte);
        labelGauche.setFont(Theme.FONT_SMALL);
        labelGauche.setForeground(Theme.TEXT_SECONDARY);
        barre.add(labelGauche, BorderLayout.WEST);

        JLabel labelDroite = new JLabel("UCAD - L2 TDSI");
        labelDroite.setFont(Theme.FONT_SMALL);
        labelDroite.setForeground(Theme.TEXT_SECONDARY);
        barre.add(labelDroite, BorderLayout.EAST);
        return barre;
    }
}
