import javax.swing.*;

public class CustomIconComponent extends JLabel {

    // Constructeur
    public CustomIconComponent(String text, String iconPath, int iconSize) {
        super(text);

        // Application du style
        setFont(AppStyle.FONT_LABEL);
        setIcon(AppStyle.loadIcon(iconPath, iconSize, iconSize));

        // Configuration de la disposition
        setHorizontalTextPosition(JLabel.RIGHT);
        setIconTextGap(10);
    }
}