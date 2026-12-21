package autoecole.ui;

import autoecole.exceptions.AuthentificationException;
import autoecole.modele.Utilisateur;
import autoecole.service.AuthService;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.sql.SQLException;

public class LoginFrame extends JDialog {

    private final AuthService authService;
    private final JTextField champLogin;
    private final JPasswordField champMotDePasse;
    private final JLabel labelErreur;
    private Utilisateur utilisateurConnecte;

    public LoginFrame() {
        this(new AuthService());
    }

    public LoginFrame(AuthService authService) {
        super((java.awt.Frame) null, "Connexion - Auto-école", true);
        this.authService = authService;

        setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        setSize(420, 310);
        setResizable(false);
        setLocationRelativeTo(null);

        JPanel racine = new JPanel(new BorderLayout());
        racine.setBackground(Theme.BG_CARD);

        // Bandeau d'en-tête sobre
        JPanel bandeau = new JPanel(new BorderLayout(4, 4));
        bandeau.setBackground(Theme.BG_HEADER);
        bandeau.setBorder(BorderFactory.createEmptyBorder(20, 24, 18, 24));

        JLabel titre = new JLabel("Gestion d'auto-école", SwingConstants.LEFT);
        titre.setFont(new Font("SansSerif", Font.BOLD, 19));
        titre.setForeground(Theme.TEXT_ON_DARK);
        JLabel sousTitre = new JLabel("Connexion au poste administratif", SwingConstants.LEFT);
        sousTitre.setFont(Theme.FONT_SMALL);
        sousTitre.setForeground(Theme.TEXT_MUTED_DARK);

        bandeau.add(titre, BorderLayout.NORTH);
        bandeau.add(sousTitre, BorderLayout.SOUTH);
        racine.add(bandeau, BorderLayout.NORTH);

        JPanel formulaire = new JPanel(new GridBagLayout());
        formulaire.setBackground(Theme.BG_CARD);
        formulaire.setBorder(BorderFactory.createEmptyBorder(18, 24, 8, 24));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 4, 6, 4);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 0.0;
        JLabel lblLogin = new JLabel("Identifiant");
        lblLogin.setFont(Theme.FONT_BOLD);
        lblLogin.setForeground(Theme.TEXT_SECONDARY);
        formulaire.add(lblLogin, gbc);

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        champLogin = new JTextField(18);
        formulaire.add(champLogin, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.weightx = 0.0;
        JLabel lblMdp = new JLabel("Mot de passe");
        lblMdp.setFont(Theme.FONT_BOLD);
        lblMdp.setForeground(Theme.TEXT_SECONDARY);
        formulaire.add(lblMdp, gbc);

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        champMotDePasse = new JPasswordField(18);
        formulaire.add(champMotDePasse, gbc);

        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.gridwidth = 2;
        gbc.insets = new Insets(8, 4, 2, 4);
        labelErreur = new JLabel(" ", SwingConstants.CENTER);
        labelErreur.setFont(Theme.FONT_SMALL);
        labelErreur.setForeground(Theme.DANGER);
        formulaire.add(labelErreur, gbc);

        racine.add(formulaire, BorderLayout.CENTER);

        JButton boutonConnexion = new JButton("Se connecter");
        Theme.styliserBoutonPrimaire(boutonConnexion);
        boutonConnexion.addActionListener(e -> tenterConnexion());
        getRootPane().setDefaultButton(boutonConnexion);

        JPanel bas = new JPanel(new BorderLayout());
        bas.setBackground(Theme.BG_CARD);
        bas.setBorder(BorderFactory.createEmptyBorder(4, 24, 20, 24));
        bas.add(boutonConnexion, BorderLayout.CENTER);
        racine.add(bas, BorderLayout.SOUTH);

        setContentPane(racine);
    }

    public Utilisateur getUtilisateurConnecte() {
        return utilisateurConnecte;
    }

    private void tenterConnexion() {
        String login = champLogin.getText();
        String motDePasse = new String(champMotDePasse.getPassword());
        try {
            utilisateurConnecte = authService.connecter(login, motDePasse);
            dispose();
        } catch (AuthentificationException ex) {
            labelErreur.setText(ex.getMessage());
            champMotDePasse.setText("");
            champMotDePasse.requestFocusInWindow();
        } catch (SQLException ex) {
            labelErreur.setText("Erreur base de données : " + ex.getMessage());
        }
    }
}
