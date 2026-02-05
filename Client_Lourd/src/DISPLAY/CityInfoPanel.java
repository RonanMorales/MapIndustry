import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.MatteBorder;
import java.awt.*;
import java.awt.event.*;
import java.util.List;

import DATA.POI;
import DATA.Ville;
import DATA.Session;
import JOB.GestionPOI;
import JOB.RechercheVille;

public class CityInfoPanel extends JPanel {

    // Attributs
    private final NavigationListener navListener;
    private JLabel cityNameLabel;
    private JPanel infoContainer;
    private JPanel poiContainer;

    // Constructeur
    public CityInfoPanel(CardLayout cardLayout, JPanel mainContainer, NavigationListener navListener) {
        this.navListener = navListener;

        setLayout(new BorderLayout());
        setBackground(AppStyle.BG_COLOR);

        // Assemblage de l'interface
        add(new HeaderPanel(navListener), BorderLayout.NORTH);

        JScrollPane scrollPane = new JScrollPane(createCenterPanel());
        scrollPane.setBorder(null);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        add(scrollPane, BorderLayout.CENTER);

        add(new FooterPanel(), BorderLayout.SOUTH);

        // Gestionnaire d'événements
        initDataLoadingListener();
    }

    // Méthodes de création d'interface
    private JPanel createCenterPanel() {
        JPanel centerPanel = new JPanel(new GridBagLayout());
        centerPanel.setBackground(AppStyle.BG_COLOR);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.weightx = 1.0;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Section Titre
        gbc.gridy = 0;
        gbc.insets = new Insets(10, 50, 30, 50);
        centerPanel.add(createTitleRow(), gbc);

        // Section Informations
        gbc.gridy = 1;
        gbc.insets = new Insets(0, 50, 20, 50);
        infoContainer = createDynamicContainer("Chargement des coordonnées...");
        centerPanel.add(createBox("Informations", null, infoContainer), gbc);

        // Section POI
        gbc.gridy = 2;
        poiContainer = createDynamicContainer("En attente...");
        centerPanel.add(createBox("POI", new String[]{"Trier", "Filtrer"}, poiContainer), gbc);

        // Bouton Retour
        gbc.gridy = 3;
        centerPanel.add(createBackButton(), gbc);

        return centerPanel;
    }

    private JPanel createTitleRow() {
        JPanel titleRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 0));
        titleRow.setBackground(AppStyle.BG_COLOR);

        cityNameLabel = new JLabel("Chargement...");
        cityNameLabel.setFont(AppStyle.FONT_TITLE);
        cityNameLabel.setForeground(AppStyle.TITLE_COLOR);

        JLabel searchType = new JLabel("Ville");
        searchType.setFont(new Font("Arial", Font.PLAIN, 20));
        searchType.setForeground(Color.GRAY);
        searchType.setIcon(AppStyle.loadIcon(AppStyle.IMG_SEARCH, 24, 24));
        searchType.setIconTextGap(8);

        titleRow.add(cityNameLabel);
        titleRow.add(searchType);
        return titleRow;
    }

    private JPanel createBackButton() {
        JPanel wrapper = new JPanel(new FlowLayout(FlowLayout.LEFT));
        wrapper.setBackground(AppStyle.BG_COLOR);
        wrapper.setPreferredSize(new Dimension(800, 40));

        JLabel backLink = new JLabel("← Retour");
        backLink.setFont(AppStyle.FONT_LINK);
        backLink.setForeground(AppStyle.TITLE_COLOR);
        backLink.setCursor(new Cursor(Cursor.HAND_CURSOR));
        backLink.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (navListener != null) navListener.navigateTo("MAIN_APP");
            }
        });

        wrapper.add(backLink);

        JPanel container = new JPanel(new FlowLayout(FlowLayout.CENTER));
        container.setBackground(AppStyle.BG_COLOR);
        container.add(wrapper);
        return container;
    }

    private JPanel createDynamicContainer(String defaultText) {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(AppStyle.BG_COLOR);

        JLabel loading = new JLabel(defaultText);
        loading.setFont(new Font("Arial", Font.ITALIC, 14));
        loading.setForeground(Color.GRAY);
        panel.add(loading);

        return panel;
    }

    private JPanel createBox(String title, String[] options, JComponent contentComponent) {
        JPanel box = new JPanel(new BorderLayout());
        box.setBackground(AppStyle.BG_COLOR);
        box.setBorder(new AppStyle.RoundedBorder(AppStyle.TITLE_COLOR));

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(AppStyle.BG_COLOR);
        header.setBorder(BorderFactory.createCompoundBorder(
                new MatteBorder(0, 0, 2, 0, AppStyle.TITLE_COLOR),
                new EmptyBorder(10, 20, 10, 20)
        ));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 22));
        titleLabel.setForeground(AppStyle.TITLE_COLOR);
        header.add(titleLabel, BorderLayout.WEST);

        if (options != null) {
            JPanel optionsPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 20, 0));
            optionsPanel.setBackground(AppStyle.BG_COLOR);
            for (String opt : options) {
                JLabel optLabel = new JLabel(opt);
                optLabel.setFont(new Font("Arial", Font.PLAIN, 18));
                optLabel.setForeground(AppStyle.TITLE_COLOR);
                optLabel.setCursor(new Cursor(Cursor.HAND_CURSOR));
                optionsPanel.add(optLabel);
            }
            header.add(optionsPanel, BorderLayout.EAST);
        }

        JPanel contentWrapper = new JPanel(new BorderLayout());
        contentWrapper.setBackground(AppStyle.BG_COLOR);
        contentWrapper.setBorder(new EmptyBorder(15, 20, 15, 20));
        if (contentComponent != null) {
            contentWrapper.add(contentComponent, BorderLayout.CENTER);
        }

        box.add(header, BorderLayout.NORTH);
        box.add(contentWrapper, BorderLayout.CENTER);

        JPanel wrapper = new JPanel(new FlowLayout(FlowLayout.CENTER));
        wrapper.setBackground(AppStyle.BG_COLOR);
        wrapper.add(box);

        return wrapper;
    }

    // Méthodes de gestion des données
    private void initDataLoadingListener() {
        this.addComponentListener(new ComponentAdapter() {
            @Override
            public void componentShown(ComponentEvent e) {
                if (Ville.ville != null && !Ville.ville.isEmpty()) {
                    cityNameLabel.setText(Ville.ville);
                    chargerDonnees(Ville.ville);
                } else {
                    cityNameLabel.setText("Aucune ville");
                    resetDisplays("Veuillez effectuer une recherche.");
                }
            }
        });
    }

    private void chargerDonnees(String nomVille) {
        resetDisplays("Chargement des données...");

        new Thread(() -> {
            RechercheVille rechercheJob = new RechercheVille();
            List<Ville> villes = rechercheJob.rechercherVille(nomVille);

            if (villes != null && !villes.isEmpty()) {
                Ville villeObjet = villes.get(0);
                List<POI> listePOI = GestionPOI.recupererPOI(villeObjet);

                SwingUtilities.invokeLater(() -> {
                    updateInfoDisplay(villeObjet);
                    updatePoiDisplay(listePOI);
                });
            } else {
                SwingUtilities.invokeLater(() -> resetDisplays("Ville introuvable."));
            }
        }).start();
    }

    private void updateInfoDisplay(Ville v) {
        infoContainer.removeAll();
        addInfoLabel("Latitude : " + (v.getLatitude() != null ? v.getLatitude() : "N/A"));
        infoContainer.add(Box.createVerticalStrut(5));
        addInfoLabel("Longitude : " + (v.getLongitude() != null ? v.getLongitude() : "N/A"));
        refreshPanel(infoContainer);
    }

    private void addInfoLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Arial", Font.PLAIN, 16));
        label.setForeground(Color.DARK_GRAY);
        infoContainer.add(label);
    }

    private void updatePoiDisplay(List<POI> pois) {
        poiContainer.removeAll();

        if (pois != null && !pois.isEmpty()) {
            for (POI p : pois) {
                JPanel row = new JPanel(new BorderLayout());
                row.setBackground(AppStyle.BG_COLOR);
                row.setBorder(BorderFactory.createCompoundBorder(
                        new MatteBorder(0, 0, 1, 0, Color.LIGHT_GRAY),
                        new EmptyBorder(10, 5, 10, 5)
                ));
                row.setCursor(new Cursor(Cursor.HAND_CURSOR));

                // Panneau Gauche : Nom et Catégorie
                JPanel leftPanel = new JPanel(new GridLayout(2, 1));
                leftPanel.setBackground(AppStyle.BG_COLOR);

                String nomStr = (p.getNom() != null) ? p.getNom() : "Nom inconnu";
                JLabel nameLabel = new JLabel(nomStr);
                nameLabel.setFont(new Font("Arial", Font.BOLD, 16));
                nameLabel.setForeground(AppStyle.TITLE_COLOR);

                String catStr = p.getType();
                JLabel catLabel = new JLabel(catStr);
                catLabel.setFont(new Font("Arial", Font.ITALIC, 13));
                catLabel.setForeground(Color.GRAY);

                leftPanel.add(nameLabel);
                leftPanel.add(catLabel);

                // Panneau Droite : Distance, Note, Accessibilité
                JPanel rightPanel = new JPanel(new GridLayout(2, 1));
                rightPanel.setBackground(AppStyle.BG_COLOR);

                JPanel notePanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 5, 0));
                notePanel.setBackground(AppStyle.BG_COLOR);

                double note = p.getNoteMoyenne();
                JLabel starIcon = new JLabel("★");
                JLabel noteLabel;

                if (note > 0) {
                    starIcon.setForeground(new Color(255, 200, 0));
                    starIcon.setFont(new Font("SansSerif", Font.BOLD, 16));
                    noteLabel = new JLabel(String.format("%.1f", note));
                    noteLabel.setFont(new Font("Arial", Font.BOLD, 14));
                    noteLabel.setForeground(Color.DARK_GRAY);
                } else {
                    starIcon.setForeground(Color.LIGHT_GRAY);
                    starIcon.setFont(new Font("SansSerif", Font.PLAIN, 16));
                    noteLabel = new JLabel("-");
                    noteLabel.setFont(new Font("Arial", Font.ITALIC, 14));
                    noteLabel.setForeground(Color.LIGHT_GRAY);
                    noteLabel.setToolTipText("Aucune note pour ce lieu");
                }

                notePanel.add(starIcon);
                notePanel.add(noteLabel);

                JPanel distPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 5, 0));
                distPanel.setBackground(AppStyle.BG_COLOR);

                String distStr = (p.getDistanceDepuisLeCentre() != null) ? String.format("%.2f km", p.getDistanceDepuisLeCentre()) : "";
                JLabel distLabel = new JLabel(distStr);
                distLabel.setFont(new Font("Arial", Font.PLAIN, 13));

                distPanel.add(distLabel);
                if (p.isAccessiblePMR()) {
                    JLabel pmrLabel = new JLabel("♿");
                    pmrLabel.setToolTipText("Accessible PMR");
                    distPanel.add(pmrLabel);
                }

                rightPanel.add(notePanel);
                rightPanel.add(distPanel);

                row.add(leftPanel, BorderLayout.CENTER);
                row.add(rightPanel, BorderLayout.EAST);

                // Interaction au clic
                row.addMouseListener(new MouseAdapter() {
                    @Override
                    public void mouseClicked(MouseEvent e) {
                        Session.currentPOI = p;
                        if (navListener != null) {
                            navListener.navigateTo("POI_INFO");
                        }
                    }

                    @Override
                    public void mouseEntered(MouseEvent e) {
                        Color hoverColor = new Color(245, 245, 245);
                        row.setBackground(hoverColor);
                        leftPanel.setBackground(hoverColor);
                        rightPanel.setBackground(hoverColor);
                        notePanel.setBackground(hoverColor);
                        distPanel.setBackground(hoverColor);
                    }

                    @Override
                    public void mouseExited(MouseEvent e) {
                        row.setBackground(AppStyle.BG_COLOR);
                        leftPanel.setBackground(AppStyle.BG_COLOR);
                        rightPanel.setBackground(AppStyle.BG_COLOR);
                        notePanel.setBackground(AppStyle.BG_COLOR);
                        distPanel.setBackground(AppStyle.BG_COLOR);
                    }
                });

                poiContainer.add(row);
            }
        } else {
            JLabel empty = new JLabel("Aucun point d'intérêt trouvé.");
            empty.setFont(new Font("Arial", Font.ITALIC, 14));
            poiContainer.add(empty);
        }
        refreshPanel(poiContainer);
    }

    private void resetDisplays(String message) {
        resetSinglePanel(infoContainer, message);
        resetSinglePanel(poiContainer, message);
    }

    private void resetSinglePanel(JPanel panel, String message) {
        panel.removeAll();
        JLabel lbl = new JLabel(message);
        lbl.setFont(new Font("Arial", Font.ITALIC, 14));
        panel.add(lbl);
        refreshPanel(panel);
    }

    private void refreshPanel(JPanel panel) {
        panel.revalidate();
        panel.repaint();
    }
}