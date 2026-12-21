package autoecole.ui;

import autoecole.service.StatistiquesService;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.SwingConstants;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.sql.SQLException;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;

/** Panneau du tableau de bord affichant les indicateurs clés de l'auto-école. */
public class TableauDeBordPanel extends JPanel {

    private final StatistiquesService service;

    private final JLabel valCandidats = creerValeur();
    private final JLabel valMoniteurs = creerValeur();
    private final JLabel valVehicules = creerValeur();
    private final JLabel valSeances = creerValeur();
    private final JLabel valTauxGlobal = creerValeur();
    private final JLabel valEncaisse = creerValeur();
    private final JLabel valRestant = creerValeur();
    private final JLabel valAnnulees = creerValeur();

    private final JProgressBar barGlobal = Theme.creerBarreProgression(Theme.ACCENT);
    private final JProgressBar barCode = Theme.creerBarreProgression(Theme.ACCENT);
    private final JProgressBar barConduite = Theme.creerBarreProgression(Theme.ACCENT);
    private final JProgressBar barRecouvrement = Theme.creerBarreProgression(Theme.SUCCESS);

    public TableauDeBordPanel() {
        this.service = new StatistiquesService();

        setLayout(new BorderLayout(16, 16));
        setBackground(Theme.BG_APP);
        setBorder(BorderFactory.createEmptyBorder(18, 20, 18, 20));

        // En-tête
        JPanel entete = new JPanel(new BorderLayout());
        entete.setBackground(Theme.BG_APP);
        entete.add(Theme.creerTitre("Tableau de bord"), BorderLayout.WEST);

        JButton btnRafraichir = new JButton("Rafraîchir");
        Theme.styliserBoutonPrimaire(btnRafraichir);
        btnRafraichir.addActionListener(e -> rafraichir());
        JPanel panneauBtn = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        panneauBtn.setBackground(Theme.BG_APP);
        panneauBtn.add(btnRafraichir);
        entete.add(panneauBtn, BorderLayout.EAST);
        add(entete, BorderLayout.NORTH);

        // Grille de cartes KPI
        JPanel grilleKpi = new JPanel(new GridLayout(2, 4, 14, 14));
        grilleKpi.setBackground(Theme.BG_APP);
        grilleKpi.add(creerCarte("Candidats", valCandidats));
        grilleKpi.add(creerCarte("Moniteurs actifs / total", valMoniteurs));
        grilleKpi.add(creerCarte("Véhicules dispo / total", valVehicules));
        grilleKpi.add(creerCarte("Séances planifiées / terminées", valSeances));
        grilleKpi.add(creerCarte("Séances annulées", valAnnulees));
        grilleKpi.add(creerCarte("Taux de réussite global", valTauxGlobal));
        grilleKpi.add(creerCarte("Montant encaissé", valEncaisse));
        grilleKpi.add(creerCarte("Reste à payer", valRestant));

        // Barres de progression dans une carte sobre
        JPanel panneauBarres = new JPanel(new GridLayout(4, 2, 16, 12));
        panneauBarres.setBackground(Theme.BG_CARD);
        panneauBarres.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.BORDER),
                BorderFactory.createEmptyBorder(16, 20, 16, 20)));
        panneauBarres.add(creerLabelBarre("Réussite globale"));
        panneauBarres.add(barGlobal);
        panneauBarres.add(creerLabelBarre("Réussite CODE"));
        panneauBarres.add(barCode);
        panneauBarres.add(creerLabelBarre("Réussite CONDUITE"));
        panneauBarres.add(barConduite);
        panneauBarres.add(creerLabelBarre("Recouvrement (encaissé / dû)"));
        panneauBarres.add(barRecouvrement);

        JPanel blocBarres = new JPanel(new BorderLayout(0, 8));
        blocBarres.setBackground(Theme.BG_APP);
        JLabel titreSection = new JLabel("Indicateurs de performance");
        titreSection.setFont(Theme.FONT_SECTION);
        titreSection.setForeground(Theme.TEXT_SECONDARY);
        blocBarres.add(titreSection, BorderLayout.NORTH);
        blocBarres.add(panneauBarres, BorderLayout.CENTER);

        JPanel centre = new JPanel(new BorderLayout(16, 20));
        centre.setBackground(Theme.BG_APP);
        centre.add(grilleKpi, BorderLayout.CENTER);
        centre.add(blocBarres, BorderLayout.SOUTH);
        add(centre, BorderLayout.CENTER);

        rafraichir();
    }

    public void rafraichir() {
        try {
            valCandidats.setText(String.valueOf(service.totalCandidats()));
            valMoniteurs.setText(service.moniteursActifs() + " / " + service.totalMoniteurs());
            valVehicules.setText(service.vehiculesDisponibles() + " / " + service.totalVehicules());
            valSeances.setText(service.seancesPlanifiees() + " / " + service.seancesTerminees());
            valAnnulees.setText(String.valueOf(service.seancesAnnulees()));

            double tGlobal = service.tauxReussiteGlobal();
            double tCode = service.tauxReussiteCode();
            double tConduite = service.tauxReussiteConduite();
            double tRecouv = service.tauxRecouvrement();

            valTauxGlobal.setText(formaterPourcent(tGlobal));
            valEncaisse.setText(formaterMontant(service.montantTotalEncaisse()));
            valRestant.setText(formaterMontant(service.montantRestantAPayer()));

            majBarre(barGlobal, tGlobal);
            majBarre(barCode, tCode);
            majBarre(barConduite, tConduite);
            majBarre(barRecouvrement, tRecouv);
        } catch (SQLException ex) {
            Messages.erreur(this, "Erreur lors du chargement des statistiques : " + ex.getMessage());
        }
    }

    private JPanel creerCarte(String titre, JLabel valeur) {
        JPanel carte = new JPanel(new BorderLayout(4, 8));
        carte.setBackground(Theme.BG_CARD);
        carte.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.BORDER),
                BorderFactory.createEmptyBorder(14, 16, 14, 16)));
        JLabel labelTitre = new JLabel(titre, SwingConstants.LEFT);
        labelTitre.setFont(Theme.FONT_SMALL);
        labelTitre.setForeground(Theme.TEXT_SECONDARY);
        carte.add(labelTitre, BorderLayout.NORTH);
        carte.add(valeur, BorderLayout.CENTER);
        return carte;
    }

    private static JLabel creerValeur() {
        JLabel label = new JLabel("0", SwingConstants.LEFT);
        label.setFont(Theme.FONT_KPI);
        label.setForeground(Theme.TEXT_PRIMARY);
        return label;
    }

    private static JLabel creerLabelBarre(String texte) {
        JLabel label = new JLabel(texte);
        label.setFont(Theme.FONT_BASE);
        label.setForeground(Theme.TEXT_PRIMARY);
        return label;
    }

    private static void majBarre(JProgressBar bar, double valeur) {
        int pct = (int) Math.round(Math.max(0.0, Math.min(100.0, valeur)));
        bar.setValue(pct);
        bar.setString(formaterPourcent(valeur));
    }

    private static String formaterPourcent(double valeur) {
        return String.format(Locale.FRANCE, "%.1f %%", valeur);
    }

    public static String formaterMontant(double montant) {
        DecimalFormatSymbols symbols = new DecimalFormatSymbols(Locale.FRANCE);
        symbols.setGroupingSeparator(' ');
        DecimalFormat df = new DecimalFormat("#,##0", symbols);
        return df.format(Math.round(montant)) + " FCFA";
    }
}
