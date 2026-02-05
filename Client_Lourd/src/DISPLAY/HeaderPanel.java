import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.AncestorEvent;
import javax.swing.event.AncestorListener;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

import DATA.Compte;
import DATA.Ville;

public class HeaderPanel extends JPanel {

    // Attributs
    private NavigationListener navListener;
    private CustomIconComponent btnSettings;

    // Constructeur
    public HeaderPanel(NavigationListener navListener) {
        this.navListener = navListener;

        // Configuration du panneau
        setLayout(new BorderLayout());
        setBackground(AppStyle.HEADER_BG);
        setPreferredSize(new Dimension(1000, 70));
        setBorder(new EmptyBorder(0, 20, 0, 20));

        // Assemblage des sections
        add(createLeftPanel(), BorderLayout.WEST);
        add(createRightPanel(), BorderLayout.EAST);

        // Gestionnaire de visibilité pour le bouton Admin
        setupAdminVisibilityListener();
    }

    // Création de la section Gauche (Logo, Navigation, Recherche)
    private JPanel createLeftPanel() {
        JPanel leftPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 15));
        leftPanel.setOpaque(false);

        // Logo
        JLabel logo = new JLabel(AppStyle.loadIcon(AppStyle.IMG_LOGO, 50, 50));
        logo.setCursor(new Cursor(Cursor.HAND_CURSOR));
        logo.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (navListener != null) navListener.navigateTo("MAIN_APP");
            }
        });

        // Bouton Itinéraire
        CustomIconComponent btnItineraire = createNavComponent("Itinéraire", AppStyle.IMG_ROUTE);
        btnItineraire.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (navListener != null) navListener.navigateTo("SEARCH_ITINERARY");
            }
        });

        // Barre de Recherche
        JLabel searchIcon = new JLabel(AppStyle.loadIcon(AppStyle.IMG_SEARCH, 25, 25));
        AutoCompleteTextField searchBar = new AutoCompleteTextField("Rechercher une ville...", selectedCity -> {
            Ville.ville = selectedCity;
            if (navListener != null) navListener.navigateTo("CITY_INFO");
        });
        searchBar.setPreferredSize(new Dimension(200, 35));
        searchBar.setOpaque(false);
        searchBar.setBorder(null);
        searchBar.setForeground(Color.BLACK);
        searchBar.setFont(new Font("Arial", Font.PLAIN, 13));
        
        searchBar.addActionListener(e -> {
            if (navListener != null) navListener.navigateTo("CITY_INFO");
        });

        // Bouton Admin (Caché par défaut)
        btnSettings = createNavComponent("Gestion Comptes", AppStyle.IMG_SETTINGS);
        btnSettings.setVisible(false);
        btnSettings.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (navListener != null) navListener.navigateTo("ADMIN_PANEL");
            }
        });

        // Ajout des composants
        leftPanel.add(logo);
        leftPanel.add(btnItineraire);
        leftPanel.add(searchIcon);
        leftPanel.add(searchBar);
        leftPanel.add(btnSettings);

        return leftPanel;
    }

    // Création de la section Droite (Menu Profil)
    private JPanel createRightPanel() {
        JPanel rightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 15));
        rightPanel.setOpaque(false);

        JLabel profilLabel = new JLabel("Profil ▼");
        profilLabel.setFont(AppStyle.FONT_NAV);
        profilLabel.setCursor(new Cursor(Cursor.HAND_CURSOR));

        // Menu déroulant
        JPopupMenu profileMenu = new JPopupMenu();
        profileMenu.setBackground(AppStyle.HEADER_BG);
        profileMenu.setBorder(BorderFactory.createLineBorder(Color.DARK_GRAY));

        JMenuItem itemRoutes = createMenuItem("Mes Itinéraires");
        JMenuItem itemEdit = createMenuItem("Modifier mon Compte");
        JMenuItem itemLogout = createMenuItem("Se Déconnecter");

        // Actions du menu
        itemRoutes.addActionListener(e -> {
            if (navListener != null) navListener.navigateTo("MY_ITINERARIES");
        });

        itemEdit.addActionListener(e -> {
            if (navListener != null) navListener.navigateTo("EDIT_ACCOUNT");
        });

        itemLogout.addActionListener(e -> {
            Compte.id = null;
            Compte.estAdmin = false;
            if (navListener != null) navListener.navigateTo("LOGIN");
        });

        profileMenu.add(itemRoutes);
        profileMenu.add(itemEdit);
        profileMenu.addSeparator();
        profileMenu.add(itemLogout);

        // Affichage du menu au clic
        profilLabel.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                profileMenu.show(profilLabel, 0, profilLabel.getHeight());
            }
        });

        rightPanel.add(profilLabel);
        return rightPanel;
    }

    // Gestionnaire de visibilité Admin
    private void setupAdminVisibilityListener() {
        this.addAncestorListener(new AncestorListener() {
            @Override
            public void ancestorAdded(AncestorEvent event) {
                if (Compte.estAdmin != null && Compte.estAdmin) {
                    btnSettings.setVisible(true);
                } else {
                    btnSettings.setVisible(false);
                }
                revalidate();
                repaint();
            }

            @Override
            public void ancestorRemoved(AncestorEvent event) {}

            @Override
            public void ancestorMoved(AncestorEvent event) {}
        });
    }

    // Méthodes utilitaires
    private JMenuItem createMenuItem(String text) {
        JMenuItem item = new JMenuItem(text);
        item.setBackground(AppStyle.HEADER_BG);
        item.setFont(AppStyle.FONT_NAV);
        return item;
    }

    private CustomIconComponent createNavComponent(String text, String iconPath) {
        CustomIconComponent comp = new CustomIconComponent(text, iconPath, 25);
        comp.setFont(AppStyle.FONT_NAV);
        comp.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return comp;
    }
}