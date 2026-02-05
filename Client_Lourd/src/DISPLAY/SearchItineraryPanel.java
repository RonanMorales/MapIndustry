import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.List;

import DATA.Itineraire;
import DATA.Route;
import DATA.Ville;
import DATA.Session;
import JOB.GestionItineraire;
import JOB.RechercheVille;

public class SearchItineraryPanel extends JPanel {

    // Attributs
    private String nomVilleDepart = "";
    private String nomVilleArrivee = "";
    private JPanel routeListContainer;
    private NavigationListener navListener;

    // Constructeur
    public SearchItineraryPanel(CardLayout cardLayout, JPanel mainContainer, NavigationListener navListener) {
        this.navListener = navListener;

        setLayout(new BorderLayout());
        setBackground(AppStyle.BG_COLOR);

        add(new HeaderPanel(navListener), BorderLayout.NORTH);
        add(createCenterPanel(), BorderLayout.CENTER);
        add(new FooterPanel(), BorderLayout.SOUTH);
    }

    // Méthodes de création d'interface
    private JPanel createCenterPanel() {
        JPanel centerPanel = new JPanel(new GridBagLayout());
        centerPanel.setBackground(AppStyle.BG_COLOR);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.weightx = 1.0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(10, 50, 20, 50);

        // A. En-tête (Titre + Bouton Mes Itinéraires)
        gbc.gridy = 0;
        centerPanel.add(createHeaderSection(), gbc);

        // B. Barre de recherche + Calculer
        gbc.gridy = 1;
        gbc.insets = new Insets(20, 50, 30, 50);
        centerPanel.add(createSearchSection(), gbc);

        // C. Liste des résultats
        gbc.gridy = 2;
        gbc.insets = new Insets(0, 50, 30, 50);
        centerPanel.add(createResultsSection(), gbc);

        // D. Boutons d'action (POI / Favoris)
        gbc.gridy = 3;
        centerPanel.add(createActionButtons(), gbc);

        return centerPanel;
    }

    private JPanel createHeaderSection() {
        JPanel topRow = new JPanel(new BorderLayout());
        topRow.setBackground(AppStyle.BG_COLOR);

        JPanel titleWrapper = new JPanel(new FlowLayout(FlowLayout.CENTER));
        titleWrapper.setBackground(AppStyle.BG_COLOR);
        JLabel titleLabel = new JLabel("Itinéraire");
        titleLabel.setFont(AppStyle.FONT_TITLE);
        titleLabel.setForeground(AppStyle.TITLE_COLOR);
        titleLabel.setIcon(AppStyle.loadIcon(AppStyle.IMG_ROUTE, 45, 45));
        titleLabel.setIconTextGap(15);
        titleWrapper.add(titleLabel);

        JButton myItinerariesBtn = new JButton("Mes Itinéraires");
        myItinerariesBtn.setFont(new Font("Arial", Font.PLAIN, 14));
        myItinerariesBtn.setForeground(Color.WHITE);
        myItinerariesBtn.setBackground(AppStyle.TITLE_COLOR);
        myItinerariesBtn.setFocusPainted(false);
        myItinerariesBtn.setBorderPainted(false);
        myItinerariesBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        myItinerariesBtn.setPreferredSize(new Dimension(150, 40));
        myItinerariesBtn.addActionListener(e -> {
            if (navListener != null) navListener.navigateTo("MY_ITINERARIES");
        });

        JPanel btnWrapper = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        btnWrapper.setBackground(AppStyle.BG_COLOR);
        btnWrapper.add(myItinerariesBtn);

        JPanel dummyLeft = new JPanel();
        dummyLeft.setBackground(AppStyle.BG_COLOR);
        dummyLeft.setPreferredSize(new Dimension(160, 40));

        topRow.add(dummyLeft, BorderLayout.WEST);
        topRow.add(titleWrapper, BorderLayout.CENTER);
        topRow.add(btnWrapper, BorderLayout.EAST);

        return topRow;
    }

    private JPanel createSearchSection() {
        JPanel searchRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 40, 10));
        searchRow.setBackground(AppStyle.BG_COLOR);

        JPanel departPanel = createStyledAutoSearchField("Départ", true);
        JPanel arriveePanel = createStyledAutoSearchField("Arrivée", false);
<<<<<<< HEAD
=======

        JLabel magicIcon = new JLabel(AppStyle.loadIcon(AppStyle.IMG_SETTINGS, 35, 35));
        magicIcon.setCursor(new Cursor(Cursor.HAND_CURSOR));
>>>>>>> ca5b588a092338498e29986a472c37f026b1513f

        JButton btnCalculer = new JButton("Calculer l'itinéraire");
        AppStyle.styleOrangeButton(btnCalculer, new Dimension(250, 40));
        btnCalculer.addActionListener(e -> calculerItineraire());

        searchRow.add(departPanel);
        searchRow.add(arriveePanel);
<<<<<<< HEAD
=======
        searchRow.add(magicIcon);
        searchRow.add(btnCalculer); // Note: J'ai ajouté le bouton au panel pour l'alignement
>>>>>>> ca5b588a092338498e29986a472c37f026b1513f

        // Si tu préfères le bouton en dessous, il faudrait modifier le Layout, 
        // mais ici je l'ai mis à la suite comme dans ton code original implicite.
        // Si tu veux le bouton Calculer sur une ligne séparée, dis-le moi.
        
        return searchRow;
    }

    private JPanel createResultsSection() {
        JPanel routeBoxWrapper = new JPanel(new FlowLayout(FlowLayout.CENTER));
        routeBoxWrapper.setBackground(AppStyle.BG_COLOR);

        JPanel routeBox = new JPanel(new BorderLayout());
        routeBox.setBackground(AppStyle.BG_COLOR);
        routeBox.setBorder(BorderFactory.createCompoundBorder(
                new AppStyle.RoundedBorder(AppStyle.TITLE_COLOR),
                new EmptyBorder(20, 30, 20, 30)
        ));
        routeBox.setPreferredSize(new Dimension(800, 300));

        JLabel boxTitle = new JLabel("Feuille de Route");
        boxTitle.setFont(new Font("Arial", Font.BOLD, 22));
        boxTitle.setForeground(AppStyle.TITLE_COLOR);

        routeListContainer = new JPanel();
        routeListContainer.setLayout(new BoxLayout(routeListContainer, BoxLayout.Y_AXIS));
        routeListContainer.setBackground(AppStyle.BG_COLOR);

        JLabel defaultMsg = new JLabel("Veuillez sélectionner les villes et calculer.");
        defaultMsg.setForeground(Color.GRAY);
        routeListContainer.add(defaultMsg);

        JScrollPane scrollPane = new JScrollPane(routeListContainer);
        scrollPane.setBorder(null);
        scrollPane.getViewport().setBackground(AppStyle.BG_COLOR);

        routeBox.add(boxTitle, BorderLayout.NORTH);
        routeBox.add(Box.createVerticalStrut(20), BorderLayout.CENTER);
        routeBox.add(scrollPane, BorderLayout.CENTER);

        routeBoxWrapper.add(routeBox);
        return routeBoxWrapper;
    }

    private JPanel createActionButtons() {
        JPanel bottomBtnRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 0));
        bottomBtnRow.setBackground(AppStyle.BG_COLOR);

        JButton poiBtn = new JButton("POI de l'Itinéraire");
        styleBottomButton(poiBtn, AppStyle.TITLE_COLOR);

        JButton favBtn = new JButton("Ajouter au Favoris");
        styleBottomButton(favBtn, AppStyle.ORANGE_BTN);

        poiBtn.addActionListener(e -> {
            if (Session.currentItineraire != null) {
                if (navListener != null) navListener.navigateTo("POI_LIST");
            } else {
                JOptionPane.showMessageDialog(this, "Veuillez d'abord calculer un itinéraire.");
            }
        });

        favBtn.addActionListener(e -> {
            if (Session.currentItineraire != null) {
                if (navListener != null) navListener.navigateTo("ADD_FAVORITE");
            } else {
                JOptionPane.showMessageDialog(this, "Veuillez d'abord calculer un itinéraire.");
            }
        });

        bottomBtnRow.add(poiBtn);
        bottomBtnRow.add(favBtn);

        return bottomBtnRow;
    }

    // Méthodes de logique métier
    private void calculerItineraire() {
        if (nomVilleDepart.isEmpty() || nomVilleArrivee.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Veuillez remplir les villes.");
            return;
        }

        if (nomVilleDepart.equals(nomVilleArrivee)) {
            JOptionPane.showMessageDialog(this, "Les villes doivent être différentes.");
            return;
        }

        routeListContainer.removeAll();
        routeListContainer.add(new JLabel("Calcul en cours..."));
        routeListContainer.revalidate();
        routeListContainer.repaint();

        new Thread(() -> {
            RechercheVille rechercheJob = new RechercheVille();

            List<Ville> resDepart = rechercheJob.rechercherVille(nomVilleDepart);
            Ville vDepart = (resDepart != null && !resDepart.isEmpty()) ? resDepart.get(0) : null;

            List<Ville> resArrivee = rechercheJob.rechercherVille(nomVilleArrivee);
            Ville vArrivee = (resArrivee != null && !resArrivee.isEmpty()) ? resArrivee.get(0) : null;

            if (vDepart == null || vArrivee == null) {
                SwingUtilities.invokeLater(() -> {
                    routeListContainer.removeAll();
                    routeListContainer.add(new JLabel("Erreur : Ville introuvable."));
                    routeListContainer.repaint();
                });
                return;
            }

            List<Route> cheminCalcule = GestionItineraire.genererItineraire(vDepart, vArrivee);

            SwingUtilities.invokeLater(() -> {
                if (cheminCalcule == null || cheminCalcule.isEmpty()) {
                    routeListContainer.removeAll();
                    routeListContainer.add(new JLabel("Aucun itinéraire trouvé."));
                    Session.currentItineraire = null;
                } else {
                    Itineraire nouvelItineraire = new Itineraire();
                    nouvelItineraire.setId(0); // ID temporaire
                    nouvelItineraire.setNom("Itinéraire " + nomVilleDepart + " - " + nomVilleArrivee);
                    nouvelItineraire.setRoutes(cheminCalcule);

                    Session.currentItineraire = nouvelItineraire;
                    afficherResultats(cheminCalcule);
                }
                routeListContainer.revalidate();
                routeListContainer.repaint();
            });
        }).start();
    }

    private void afficherResultats(List<Route> routes) {
        routeListContainer.removeAll();

        JLabel recap = new JLabel("<html><b>Itinéraire : " + routes.size() + " étapes</b></html>");
        recap.setFont(new Font("Arial", Font.PLAIN, 16));
        recap.setBorder(new EmptyBorder(0, 0, 10, 0));
        routeListContainer.add(recap);

        int step = 1;
        for (Route r : routes) {
            String depart = (r.getVilleDepart() != null) ? r.getVilleDepart().getNom() : "Point A";
            String arrivee = (r.getVilleArrivee() != null) ? r.getVilleArrivee().getNom() : "Point B";

            String text = step + ". " + depart + " ➝ " + arrivee;

            JLabel routeLabel = new JLabel(text);
            routeLabel.setFont(new Font("Arial", Font.PLAIN, 15));
            routeLabel.setForeground(Color.DARK_GRAY);
            routeLabel.setBorder(new EmptyBorder(5, 0, 5, 0));

            JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT));
<<<<<<< HEAD
            //row.setBackground(AppStyle.BG_COLOR);
            row.setOpaque(false);
            row.add(new JLabel(AppStyle.loadIcon(AppStyle.IMG_ROUTE, 20, 20))); 
=======
            row.setBackground(AppStyle.BG_COLOR);
            row.add(new JLabel(AppStyle.loadIcon(AppStyle.IMG_ROUTE, 20, 20)));
>>>>>>> ca5b588a092338498e29986a472c37f026b1513f
            row.add(routeLabel);

            routeListContainer.add(row);
            step++;
        }
    }

    // Méthodes utilitaires
    private JPanel createStyledAutoSearchField(String placeholder, boolean isDepart) {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        panel.setBackground(AppStyle.BG_COLOR);

        JLabel icon = new JLabel(AppStyle.loadIcon(AppStyle.IMG_SEARCH, 30, 30));

        AutoCompleteTextField field = new AutoCompleteTextField(placeholder, selectedCityName -> {
            if (isDepart) nomVilleDepart = selectedCityName;
            else nomVilleArrivee = selectedCityName;
        });

        field.setFont(new Font("Arial", Font.PLAIN, 20));
        field.setForeground(Color.DARK_GRAY);
        field.setBorder(null);
        field.setPreferredSize(new Dimension(160, 40));

        field.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                if (isDepart) nomVilleDepart = field.getText();
                else nomVilleArrivee = field.getText();
            }
        });

        panel.add(icon);
        panel.add(field);
        return panel;
    }

    private void styleBottomButton(JButton btn, Color bgColor) {
        btn.setFont(new Font("Arial", Font.PLAIN, 18));
        btn.setForeground(Color.WHITE);
        btn.setBackground(bgColor);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setOpaque(true);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(280, 50));
    }
}