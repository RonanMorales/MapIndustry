import javax.swing.*;
import javax.swing.border.Border;
import java.awt.*;

public class AppStyle {

    // Constantes : Couleurs
    public static final Color HEADER_BG = new Color(176, 196, 194);
    public static final Color BG_COLOR = Color.WHITE;
    public static final Color TEXT_COLOR = new Color(30, 30, 30);
    public static final Color TITLE_COLOR = new Color(68, 114, 112);
    public static final Color ORANGE_BTN = new Color(235, 97, 46);
    public static final Color TEAL_BTN = new Color(129, 177, 175);

    // Constantes : Polices
    public static final Font FONT_TITLE = new Font("Arial", Font.BOLD, 36);
    public static final Font FONT_SUBTITLE = new Font("Arial", Font.BOLD, 24);
    public static final Font FONT_INPUT = new Font("Arial", Font.PLAIN, 18);
    public static final Font FONT_LINK = new Font("Arial", Font.PLAIN, 16);
    public static final Font FONT_NAV = new Font("Arial", Font.PLAIN, 16);
    public static final Font FONT_LABEL = new Font("Arial", Font.PLAIN, 24);
    public static final Font FONT_BUTTON = new Font("Arial", Font.BOLD, 20);

    // Constantes : Chemins d'images
    public static final String IMG_LOGO = "/img/logo.png";
    public static final String IMG_MAP = "/img/map.png";
    public static final String IMG_SEARCH = "/img/search_icon.png";
    public static final String IMG_ROUTE = "/img/route_icon.png";
    public static final String IMG_PROFILE = "/img/profile_icon.png";
    public static final String IMG_SETTINGS = "/img/deroulant.png";
    public static final String IMG_PENCIL = "/img/pencil_icon.png";

    // Méthodes Utilitaires : Chargement
    public static ImageIcon loadIcon(String path, int width, int height) {
        java.net.URL url = AppStyle.class.getResource(path);
        if (url == null)
            return null;
        return new ImageIcon(new ImageIcon(url).getImage().getScaledInstance(width, height, Image.SCALE_SMOOTH));
    }

    // Méthodes Utilitaires : Style des composants
    public static void styleCheckbox(JCheckBox box) {
        box.setFont(new Font("Arial", Font.PLAIN, 15));
        box.setForeground(Color.GRAY);
        box.setBackground(BG_COLOR);
        box.setFocusPainted(false);
        box.setAlignmentX(Component.CENTER_ALIGNMENT);
        box.setCursor(new Cursor(Cursor.HAND_CURSOR));
    }

    public static void styleTextField(JTextField field, Dimension size) {
        field.setFont(FONT_INPUT);
        field.setForeground(Color.GRAY);
        field.setBorder(new RoundedBorder(TITLE_COLOR));
        if (size != null) {
            field.setMaximumSize(size);
            field.setPreferredSize(size);
        }
    }

    public static void styleOrangeButton(JButton btn, Dimension size) {
        btn.setFont(FONT_BUTTON);
        btn.setForeground(Color.WHITE);
        btn.setBackground(ORANGE_BTN);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setOpaque(true);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setAlignmentX(Component.CENTER_ALIGNMENT);

        if (size != null) {
            btn.setMaximumSize(size);
            btn.setPreferredSize(size);
        }
    }

    public static JLabel createLink(String text) {
        JLabel label = new JLabel(text);
        label.setFont(FONT_LINK);
        label.setForeground(TITLE_COLOR);
        label.setAlignmentX(Component.CENTER_ALIGNMENT);
        label.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return label;
    }

    // Classes Internes
    public static class RoundedBorder implements Border {
        private Color color;

        // Constructeur
        public RoundedBorder(Color color) {
            this.color = color;
        }

        @Override
        public void paintBorder(Component c, Graphics g, int x, int y, int width, int height) {
            g.setColor(color);
            g.drawRoundRect(x, y, width - 1, height - 1, 15, 15);
        }

        @Override
        public Insets getBorderInsets(Component c) {
            return new Insets(10, 10, 10, 15);
        }

        @Override
        public boolean isBorderOpaque() {
            return false;
        }
    }
}