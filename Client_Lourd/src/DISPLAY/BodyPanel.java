import javax.swing.*;
import java.awt.*;
import DATA.Ville;

public class BodyPanel extends JPanel {

    // Constructeur
    public BodyPanel(NavigationListener navListener) {
        setLayout(null);
        setBackground(AppStyle.BG_COLOR);
        setPreferredSize(new Dimension(1000, 1200));

        initMapSection();
        initSearchSection(navListener);
        initCarpoolSection();
    }

    // Initialisation de la partie Carte
    private void initMapSection() {
        JLabel mainTitle = new JLabel("Maps Industry", SwingConstants.CENTER);
        mainTitle.setFont(AppStyle.FONT_TITLE);
        mainTitle.setForeground(AppStyle.TITLE_COLOR);
        mainTitle.setBounds(0, 30, 1000, 50);
        add(mainTitle);

        ImageIcon mapIcon = AppStyle.loadIcon(AppStyle.IMG_MAP, 600, 350);
        JLabel mapLabel = new JLabel(mapIcon);
        mapLabel.setBounds(200, 100, 600, 350);
        add(mapLabel);

        CustomIconComponent villeItem = new CustomIconComponent("", AppStyle.IMG_SEARCH, 50);
        villeItem.setBounds(650, 120, 150, 80);
        villeItem.setCursor(new Cursor(Cursor.HAND_CURSOR));
        add(villeItem);

        CustomIconComponent routeItem = new CustomIconComponent("", AppStyle.IMG_ROUTE, 60);
        routeItem.setBounds(150, 380, 100, 100);
        add(routeItem);
    }

    // Initialisation de la barre de recherche
    private void initSearchSection(NavigationListener navListener) {
        AutoCompleteTextField searchField = new AutoCompleteTextField("Rechercher une ville...", selectedCity -> {
            Ville.ville = selectedCity;
            if (navListener != null) {
                navListener.navigateTo("CITY_INFO");
            }
        });

        searchField.setBounds(715, 135, 165, 50);

        searchField.addActionListener(e -> {
            if (navListener != null) navListener.navigateTo("CITY_INFO");
        });

        add(searchField);
    }

    // Initialisation du panneau Covoiturage
    private void initCarpoolSection() {
        CarpoolPanel carpoolSection = new CarpoolPanel();
        carpoolSection.setBounds(0, 550, 1000, 450);
        add(carpoolSection);
    }
}