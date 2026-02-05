import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;

import DATA.Itineraire;
import DATA.Session;
import DATA.Ville;
import JOB.GestionItineraire;

public class ItineraryDetailsPanel extends JPanel {

    // Attributs
    private JLabel titleLabel;
    private JLabel subtitleLabel;
    private JPanel stepsContainer;

    // Constructeur
    public ItineraryDetailsPanel(CardLayout cardLayout, JPanel mainContainer, NavigationListener navListener) {
        setLayout(new BorderLayout());
        setBackground(AppStyle.BG_COLOR);

        // Assemblage de l'interface
        add(new HeaderPanel(navListener), BorderLayout.NORTH);
        add(createCenterPanel(navListener), BorderLayout.CENTER);
        add(new FooterPanel(), BorderLayout.SOUTH);

        // Gestionnaire d'événements (Chargement des données à l'affichage)
        this.addComponentListener(new ComponentAdapter() {
            @Override
            public void componentShown(ComponentEvent e) {
                updateUIFromSession();
            }
        });
    }

    // Méthodes de création d'interface
    private JPanel createCenterPanel(NavigationListener navListener) {
        JPanel centerPanel = new JPanel(new GridBagLayout());
        centerPanel.setBackground(AppStyle.BG_COLOR);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.weightx = 1.0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(10, 50, 10, 50);

        // Section A : Titre & Sous-titre
        gbc.gridy = 0;
        centerPanel.add(createTitleSection(), gbc);

        // Section B : Feuille de route (Liste des villes)
        gbc.gridy = 1;
        gbc.insets = new Insets(30, 50, 30, 50);
        centerPanel.add(createRouteBox(), gbc);

        // Section C : Boutons d'action
        gbc.gridy = 2;
        gbc.insets = new Insets(0, 50, 20, 50);
        centerPanel.add(createButtonsPanel(navListener), gbc);

        // Section D : Lien Retour
        gbc.gridy = 3;
        centerPanel.add(createBackLink(navListener), gbc);

        return centerPanel;
    }

    private JPanel createTitleSection() {
        JPanel titleSection = new JPanel();
        titleSection.setLayout(new BoxLayout(titleSection, BoxLayout.Y_AXIS));
        titleSection.setBackground(AppStyle.BG_COLOR);

        titleLabel = new JLabel("Chargement...", SwingConstants.CENTER);
        titleLabel.setFont(AppStyle.FONT_TITLE);
        titleLabel.setForeground(AppStyle.TITLE_COLOR);
        titleLabel.setIcon(AppStyle.loadIcon(AppStyle.IMG_ROUTE, 40, 40));
        titleLabel.setIconTextGap(15);
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        subtitleLabel = new JLabel("...", SwingConstants.CENTER);
        subtitleLabel.setFont(new Font("Arial", Font.PLAIN, 20));
        subtitleLabel.setForeground(Color.DARK_GRAY);
        subtitleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        titleSection.add(titleLabel);
        titleSection.add(Box.createVerticalStrut(10));
        titleSection.add(subtitleLabel);

        return titleSection;
    }

    private JPanel createRouteBox() {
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

        // Conteneur dynamique pour la liste des villes
        stepsContainer = new JPanel();
        stepsContainer.setLayout(new BoxLayout(stepsContainer, BoxLayout.Y_AXIS));
        stepsContainer.setBackground(AppStyle.BG_COLOR);

        JScrollPane scrollPane = new JScrollPane(stepsContainer);
        scrollPane.setBorder(null);
        scrollPane.getViewport().setBackground(AppStyle.BG_COLOR);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);

        routeBox.add(boxTitle, BorderLayout.NORTH);
        routeBox.add(Box.createVerticalStrut(20), BorderLayout.CENTER);
        routeBox.add(scrollPane, BorderLayout.CENTER);

        routeBoxWrapper.add(routeBox);
        return routeBoxWrapper;
    }

    private JPanel createButtonsPanel(NavigationListener navListener) {
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 30, 0));
        btnPanel.setBackground(AppStyle.BG_COLOR);

        JButton poiBtn = new JButton("POI de l'Itinéraire");
        styleButton(poiBtn, AppStyle.TITLE_COLOR);

        JButton deleteBtn = new JButton("Supprimer des Favoris");
        styleButton(deleteBtn, AppStyle.ORANGE_BTN);

        poiBtn.addActionListener(e -> {
            if (navListener != null) navListener.navigateTo("POI_LIST");
        });

        deleteBtn.addActionListener(e -> performDelete(navListener));

        btnPanel.add(poiBtn);
        btnPanel.add(deleteBtn);
        return btnPanel;
    }

    private JPanel createBackLink(NavigationListener navListener) {
        JPanel backWrapper = new JPanel(new FlowLayout(FlowLayout.LEFT));
        backWrapper.setBackground(AppStyle.BG_COLOR);
        backWrapper.setPreferredSize(new Dimension(800, 40));

        JLabel backLink = new JLabel("← Retour");
        backLink.setFont(AppStyle.FONT_LINK);
        backLink.setForeground(AppStyle.TITLE_COLOR);
        backLink.setCursor(new Cursor(Cursor.HAND_CURSOR));

        backLink.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (navListener != null) navListener.navigateTo("MY_ITINERARIES");
            }
        });

        backWrapper.add(backLink);

        JPanel backCenterContainer = new JPanel(new FlowLayout(FlowLayout.CENTER));
        backCenterContainer.setBackground(AppStyle.BG_COLOR);
        backCenterContainer.add(backWrapper);

        return backCenterContainer;
    }

    // Méthodes de logique métier
    private void updateUIFromSession() {
        Itineraire current = Session.currentItineraire;
        stepsContainer.removeAll();

        if (current == null) {
            titleLabel.setText("Aucun itinéraire sélectionné");
            subtitleLabel.setText("");
        } else {
            // Mise à jour Titre
            String nom = (current.getNom() != null) ? current.getNom() : "Itinéraire #" + current.getId();
            titleLabel.setText("Itinéraire : " + nom);

            // Mise à jour Liste des étapes
            List<Ville> villes = current.getVilles();

            if (villes != null && !villes.isEmpty()) {
                String depart = villes.get(0).getNom();
                String arrivee = villes.get(villes.size() - 1).getNom();
                subtitleLabel.setText("De " + depart + " à " + arrivee);

                int stepNum = 1;
                for (Ville v : villes) {
                    addCityStep(stepNum, v.getNom());
                    stepNum++;
                }
            } else {
                subtitleLabel.setText("Détails non disponibles");
                stepsContainer.add(new JLabel("Aucune étape trouvée."));
            }
        }
        stepsContainer.revalidate();
        stepsContainer.repaint();
    }

    private void addCityStep(int number, String cityName) {
        JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT));
        row.setBackground(AppStyle.BG_COLOR);

        JLabel bullet = new JLabel("•");
        bullet.setFont(new Font("Arial", Font.BOLD, 20));
        bullet.setForeground(AppStyle.TITLE_COLOR);
        bullet.setBorder(new EmptyBorder(0, 0, 0, 10));

        JLabel text = new JLabel(number + ". " + cityName);
        text.setFont(new Font("Arial", Font.PLAIN, 16));
        text.setForeground(Color.DARK_GRAY);

        row.add(bullet);
        row.add(text);

        stepsContainer.add(row);
        stepsContainer.add(Box.createVerticalStrut(5));
    }

    private void performDelete(NavigationListener navListener) {
        if (Session.currentItineraire == null) return;

        int response = JOptionPane.showConfirmDialog(this,
                "Voulez-vous vraiment supprimer cet itinéraire des favoris ?",
                "Confirmation",
                JOptionPane.YES_NO_OPTION);

        if (response == JOptionPane.YES_OPTION) {
            new Thread(() -> {
                Boolean success = GestionItineraire.supprimerFavoris(Session.currentItineraire);

                SwingUtilities.invokeLater(() -> {
                    if (success) {
                        JOptionPane.showMessageDialog(this, "Itinéraire supprimé.");
                        Session.currentItineraire = null;
                        if (navListener != null) navListener.navigateTo("MY_ITINERARIES");
                    } else {
                        JOptionPane.showMessageDialog(this, "Erreur lors de la suppression.", "Erreur", JOptionPane.ERROR_MESSAGE);
                    }
                });
            }).start();
        }
    }

    // Méthodes utilitaires de style
    private void styleButton(JButton btn, Color color) {
        btn.setFont(new Font("Arial", Font.PLAIN, 18));
        btn.setForeground(Color.WHITE);
        btn.setBackground(color);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setOpaque(true);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(280, 50));
    }
}