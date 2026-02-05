import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class FooterPanel extends JPanel {

    // Constructeur
    public FooterPanel() {
        // Configuration de la disposition et du style
        setLayout(new FlowLayout(FlowLayout.CENTER));
        setBackground(AppStyle.HEADER_BG);

        // Application des bordures
        setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, AppStyle.HEADER_BG),
                new EmptyBorder(15, 0, 15, 0)
        ));

        // Création et ajout du contenu
        JLabel copyright = new JLabel(" Maps Industry");
        copyright.setFont(new Font("SansSerif", Font.ITALIC, 12));
        copyright.setForeground(AppStyle.TEXT_COLOR);

        add(copyright);
    }
}