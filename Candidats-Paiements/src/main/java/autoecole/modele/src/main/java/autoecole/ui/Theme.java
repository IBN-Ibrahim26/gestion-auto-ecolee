package autoecole.ui;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JProgressBar;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.UIManager;
import javax.swing.border.Border;
import javax.swing.border.TitledBorder;
import javax.swing.plaf.ColorUIResource;
import javax.swing.plaf.FontUIResource;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Insets;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.Enumeration;
import java.util.List;
import java.util.Locale;

/**
 * Palette et réglages visuels sobres pour l'ensemble de l'application Swing.
 * Centralise les couleurs, polices et styles de composants pour une présentation cohérente.
 */
public final class Theme {

    // Palette principale : ardoise / bleu marine sobre et fond clair neutre
    public static final Color BG_APP = new Color(243, 245, 248);
    public static final Color BG_CARD = Color.WHITE;
    public static final Color BG_HEADER = new Color(25, 45, 71);
    public static final Color BG_SUBTLE = new Color(235, 239, 245);
    public static final Color BG_TABLE_ALT = new Color(248, 249, 251);

    public static final Color BORDER = new Color(214, 219, 227);
    public static final Color BORDER_STRONG = new Color(184, 192, 204);

    public static final Color ACCENT = new Color(30, 58, 95);
    public static final Color ACCENT_HOVER = new Color(21, 43, 72);
    public static final Color ACCENT_LIGHT = new Color(228, 235, 244);

    public static final Color TEXT_PRIMARY = new Color(31, 36, 45);
    public static final Color TEXT_SECONDARY = new Color(92, 100, 112);
    public static final Color TEXT_ON_DARK = new Color(244, 246, 249);
    public static final Color TEXT_MUTED_DARK = new Color(190, 201, 216);

    public static final Color SUCCESS = new Color(46, 111, 64);
    public static final Color WARNING = new Color(166, 107, 25);
    public static final Color DANGER = new Color(158, 42, 43);

    // Polices
    public static final Font FONT_BASE = new Font("SansSerif", Font.PLAIN, 13);
    public static final Font FONT_SMALL = new Font("SansSerif", Font.PLAIN, 12);
    public static final Font FONT_BOLD = new Font("SansSerif", Font.BOLD, 13);
    public static final Font FONT_TITLE = new Font("SansSerif", Font.BOLD, 20);
    public static final Font FONT_SUBTITLE = new Font("SansSerif", Font.PLAIN, 13);
    public static final Font FONT_KPI = new Font("SansSerif", Font.BOLD, 22);
    public static final Font FONT_SECTION = new Font("SansSerif", Font.BOLD, 13);

    private Theme() {
    }

    /** Applique le thème global via UIManager avant l'ouverture des fenêtres. */
    public static void installerLookAndFeel() {
        Locale.setDefault(Locale.FRANCE);
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception ignored) {
            // Conserve le Look & Feel par défaut si indisponible
        }

        // Libellés français pour toutes les boîtes de dialogue Swing
        UIManager.put("OptionPane.yesButtonText", "Oui");
        UIManager.put("OptionPane.noButtonText", "Non");
        UIManager.put("OptionPane.cancelButtonText", "Annuler");
        UIManager.put("OptionPane.okButtonText", "OK");
        UIManager.put("OptionPane.inputDialogTitle", "Saisie");
        UIManager.put("OptionPane.messageDialogTitle", "Message");
        UIManager.put("OptionPane.buttonMinimumWidth", 76);
        UIManager.put("OptionPane.buttonPadding", 8);

        // Supprime les dégradés 3D de Metal pour un rendu plat et propre
        List<Object> plat = List.of(0.0, 0.0, new ColorUIResource(Color.WHITE),
                new ColorUIResource(Color.WHITE), new ColorUIResource(Color.WHITE));
        UIManager.put("Button.gradient", plat);
        UIManager.put("CheckBox.gradient", plat);
        UIManager.put("RadioButton.gradient", plat);
        UIManager.put("ScrollBar.gradient", plat);
        UIManager.put("Slider.gradient", plat);
        UIManager.put("ToggleButton.gradient", plat);
        UIManager.put("MenuBar.gradient", plat);
        UIManager.put("TabbedPane.contentAreaColor", new ColorUIResource(BG_APP));

        // Police par défaut homogène
        FontUIResource fontRes = new FontUIResource(FONT_BASE);
        Enumeration<Object> cles = UIManager.getDefaults().keys();
        while (cles.hasMoreElements()) {
            Object cle = cles.nextElement();
            if (UIManager.get(cle) instanceof FontUIResource) {
                UIManager.put(cle, fontRes);
            }
        }

        // Fonds et textes
        UIManager.put("Panel.background", new ColorUIResource(BG_APP));
        UIManager.put("OptionPane.background", new ColorUIResource(BG_CARD));
        UIManager.put("OptionPane.messageForeground", new ColorUIResource(TEXT_PRIMARY));
        UIManager.put("OptionPane.buttonAreaBorder", BorderFactory.createEmptyBorder(10, 0, 0, 0));
        UIManager.put("OptionPane.messageAreaBorder", BorderFactory.createEmptyBorder(4, 4, 4, 4));
        UIManager.put("OptionPane.border", BorderFactory.createEmptyBorder(14, 18, 14, 18));
        UIManager.put("Label.foreground", new ColorUIResource(TEXT_PRIMARY));
        UIManager.put("Viewport.background", new ColorUIResource(BG_CARD));
        UIManager.put("ScrollPane.background", new ColorUIResource(BG_CARD));
        UIManager.put("ScrollPane.border", BorderFactory.createLineBorder(BORDER));

        // Boutons par défaut (secondaires sobres)
        UIManager.put("Button.background", new ColorUIResource(BG_CARD));
        UIManager.put("Button.foreground", new ColorUIResource(TEXT_PRIMARY));
        UIManager.put("Button.select", new ColorUIResource(BG_SUBTLE));
        UIManager.put("Button.focus", new ColorUIResource(new Color(0, 0, 0, 0)));
        UIManager.put("Button.border", BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_STRONG),
                BorderFactory.createEmptyBorder(6, 14, 6, 14)));

        // Champs de saisie
        Border bordureChamp = BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_STRONG),
                BorderFactory.createEmptyBorder(5, 8, 5, 8));
        UIManager.put("TextField.background", new ColorUIResource(BG_CARD));
        UIManager.put("TextField.foreground", new ColorUIResource(TEXT_PRIMARY));
        UIManager.put("TextField.caretForeground", new ColorUIResource(ACCENT));
        UIManager.put("TextField.border", bordureChamp);
        UIManager.put("PasswordField.background", new ColorUIResource(BG_CARD));
        UIManager.put("PasswordField.foreground", new ColorUIResource(TEXT_PRIMARY));
        UIManager.put("PasswordField.caretForeground", new ColorUIResource(ACCENT));
        UIManager.put("PasswordField.border", bordureChamp);
        UIManager.put("ComboBox.background", new ColorUIResource(BG_CARD));
        UIManager.put("ComboBox.foreground", new ColorUIResource(TEXT_PRIMARY));
        UIManager.put("ComboBox.selectionBackground", new ColorUIResource(ACCENT_LIGHT));
        UIManager.put("ComboBox.selectionForeground", new ColorUIResource(TEXT_PRIMARY));
        UIManager.put("ComboBox.border", BorderFactory.createLineBorder(BORDER_STRONG));
        UIManager.put("CheckBox.background", new ColorUIResource(BG_APP));
        UIManager.put("CheckBox.foreground", new ColorUIResource(TEXT_PRIMARY));

        // Menus
        UIManager.put("MenuBar.background", new ColorUIResource(BG_CARD));
        UIManager.put("MenuBar.border", BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER));
        UIManager.put("Menu.background", new ColorUIResource(BG_CARD));
        UIManager.put("Menu.foreground", new ColorUIResource(TEXT_PRIMARY));
        UIManager.put("Menu.selectionBackground", new ColorUIResource(ACCENT_LIGHT));
        UIManager.put("Menu.selectionForeground", new ColorUIResource(ACCENT));
        UIManager.put("MenuItem.background", new ColorUIResource(BG_CARD));
        UIManager.put("MenuItem.foreground", new ColorUIResource(TEXT_PRIMARY));
        UIManager.put("MenuItem.selectionBackground", new ColorUIResource(ACCENT_LIGHT));
        UIManager.put("MenuItem.selectionForeground", new ColorUIResource(ACCENT));
        UIManager.put("MenuItem.border", BorderFactory.createEmptyBorder(4, 8, 4, 12));
        UIManager.put("PopupMenu.border", BorderFactory.createLineBorder(BORDER));

        // Onglets
        UIManager.put("TabbedPane.background", new ColorUIResource(BG_APP));
        UIManager.put("TabbedPane.foreground", new ColorUIResource(TEXT_SECONDARY));
        UIManager.put("TabbedPane.selected", new ColorUIResource(BG_CARD));
        UIManager.put("TabbedPane.selectedForeground", new ColorUIResource(ACCENT));
        UIManager.put("TabbedPane.contentBorderInsets", new Insets(0, 0, 0, 0));
        UIManager.put("TabbedPane.tabInsets", new Insets(8, 16, 8, 16));
        UIManager.put("TabbedPane.tabAreaInsets", new Insets(6, 8, 0, 8));
        UIManager.put("TabbedPane.light", new ColorUIResource(BORDER));
        UIManager.put("TabbedPane.highlight", new ColorUIResource(BG_CARD));
        UIManager.put("TabbedPane.shadow", new ColorUIResource(BORDER));
        UIManager.put("TabbedPane.darkShadow", new ColorUIResource(BORDER));
        UIManager.put("TabbedPane.focus", new ColorUIResource(new Color(0, 0, 0, 0)));

        // Tableaux
        UIManager.put("Table.background", new ColorUIResource(BG_CARD));
        UIManager.put("Table.foreground", new ColorUIResource(TEXT_PRIMARY));
        UIManager.put("Table.gridColor", new ColorUIResource(new Color(232, 236, 241)));
        UIManager.put("Table.selectionBackground", new ColorUIResource(ACCENT_LIGHT));
        UIManager.put("Table.selectionForeground", new ColorUIResource(TEXT_PRIMARY));
        UIManager.put("Table.focusCellHighlightBorder", BorderFactory.createEmptyBorder(0, 6, 0, 6));
        UIManager.put("TableHeader.background", new ColorUIResource(BG_SUBTLE));
        UIManager.put("TableHeader.foreground", new ColorUIResource(TEXT_PRIMARY));
        UIManager.put("TableHeader.font", new FontUIResource(FONT_BOLD));
        UIManager.put("TableHeader.cellBorder", BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 1, BORDER),
                BorderFactory.createEmptyBorder(8, 8, 8, 8)));

        // Bordures titrées sobres
        UIManager.put("TitledBorder.titleColor", new ColorUIResource(ACCENT));
        UIManager.put("TitledBorder.font", new FontUIResource(FONT_SECTION));
        UIManager.put("TitledBorder.border", BorderFactory.createLineBorder(BORDER));

        // Barres de progression
        UIManager.put("ProgressBar.background", new ColorUIResource(BG_SUBTLE));
        UIManager.put("ProgressBar.foreground", new ColorUIResource(ACCENT));
        UIManager.put("ProgressBar.selectionForeground", new ColorUIResource(Color.WHITE));
        UIManager.put("ProgressBar.selectionBackground", new ColorUIResource(TEXT_PRIMARY));
        UIManager.put("ProgressBar.border", BorderFactory.createLineBorder(BORDER));

        // Barres de défilement
        UIManager.put("ScrollBar.background", new ColorUIResource(BG_APP));
        UIManager.put("ScrollBar.thumb", new ColorUIResource(BORDER_STRONG));
        UIManager.put("ScrollBar.track", new ColorUIResource(BG_APP));
    }

    /** Bouton principal (action phare : connexion, validation, rafraîchissement principal). */
    public static void styliserBoutonPrimaire(JButton bouton) {
        bouton.setBackground(ACCENT);
        bouton.setForeground(Color.WHITE);
        bouton.setFont(FONT_BOLD);
        bouton.setFocusPainted(false);
        bouton.setOpaque(true);
        bouton.setBorderPainted(false);
        bouton.setBorder(BorderFactory.createEmptyBorder(8, 18, 8, 18));
        bouton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        bouton.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                if (bouton.isEnabled()) {
                    bouton.setBackground(ACCENT_HOVER);
                }
            }

            @Override
            public void mouseExited(MouseEvent e) {
                bouton.setBackground(ACCENT);
            }
        });
    }

    /** Bordure titrée propre avec marges internes confortables. */
    public static Border creerBordureSection(String titre) {
        TitledBorder tb = BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(BORDER),
                " " + titre + " ");
        tb.setTitleFont(FONT_SECTION);
        tb.setTitleColor(ACCENT);
        return BorderFactory.createCompoundBorder(
                tb,
                BorderFactory.createEmptyBorder(10, 12, 12, 12));
    }

    /** Style sobre pour un tableau : hauteur de ligne confortable et zébrage léger. */
    public static void styliserTable(JTable table) {
        table.setRowHeight(28);
        table.setShowVerticalLines(false);
        table.setIntercellSpacing(new Dimension(0, 1));
        table.setFillsViewportHeight(true);

        JTableHeader header = table.getTableHeader();
        if (header != null) {
            header.setReorderingAllowed(false);
            header.setPreferredSize(new Dimension(header.getPreferredSize().width, 32));
        }

        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object value,
                                                           boolean isSelected, boolean hasFocus,
                                                           int row, int column) {
                Component c = super.getTableCellRendererComponent(t, value, isSelected, hasFocus, row, column);
                if (c instanceof JComponent jc) {
                    jc.setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
                }
                if (isSelected) {
                    c.setBackground(ACCENT_LIGHT);
                    c.setForeground(TEXT_PRIMARY);
                } else {
                    c.setBackground(row % 2 == 0 ? BG_CARD : BG_TABLE_ALT);
                    c.setForeground(TEXT_PRIMARY);
                }
                return c;
            }
        });
    }

    /** Barre de progression sobre avec couleur personnalisée. */
    public static JProgressBar creerBarreProgression(Color couleur) {
        JProgressBar bar = new JProgressBar(0, 100);
        bar.setStringPainted(true);
        bar.setForeground(couleur);
        bar.setBackground(BG_SUBTLE);
        bar.setFont(FONT_SMALL.deriveFont(Font.BOLD));
        bar.setPreferredSize(new Dimension(220, 22));
        bar.setBorder(BorderFactory.createLineBorder(BORDER));
        return bar;
    }

    /** Libellé discret de pied de carte ou sous-titre. */
    public static JLabel creerLabelSecondaire(String texte) {
        JLabel label = new JLabel(texte);
        label.setFont(FONT_SMALL);
        label.setForeground(TEXT_SECONDARY);
        return label;
    }

    /** Libellé de titre aligné à gauche. */
    public static JLabel creerTitre(String texte) {
        JLabel label = new JLabel(texte, SwingConstants.LEFT);
        label.setFont(FONT_TITLE);
        label.setForeground(TEXT_PRIMARY);
        return label;
    }
}
