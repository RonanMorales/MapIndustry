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
import JOB.GestionItineraire;

public class MyItinerariesPanel extends JPanel {

    // Attributs
    private JPanel listContainer;
    private NavigationListener navListener;

    // Constructeur
    public MyItinerariesPanel(CardLayout cardLayout, JPanel mainContainer, NavigationListener navListener) {
        this.navListener = navListener;

        setLayout(new BorderLayout());
        setBackground(AppStyle.BG_COLOR);

        // Assemblage de l'interface
        add(new HeaderPanel(navListener), BorderLayout.NORTH);
        add(createCenterPanel(), BorderLayout.CENTER);
        add(new FooterPanel(), BorderLayout.SOUTH);

        // Chargement des données à l'affichage
        this.addComponentListener(new ComponentAdapter() {
            @Override
            public void componentShown(ComponentEvent e) {
                chargerFavoris();
            }
        });
    }

    // Méthodes de création d'interface
    private JPanel createCenterPanel() {
        JPanel centerPanel = new JPanel(new GridBagLayout());
        centerPanel.setBackground(AppStyle.BG_COLOR);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.weightx = 1.0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(20, 50, 20, 50);

        // Section A : En-tête (Titre + Bouton Créer)
        JPanel topRow = new JPanel(new BorderLayout());
        topRow.setBackground(AppStyle.BG_COLOR);

        JPanel titleWrapper = new JPanel(new FlowLayout(FlowLayout.CENTER));
        titleWrapper.setBackground(AppStyle.BG_COLOR);
        JLabel titleLabel = new JLabel("Mes Itinéraires");
        titleLabel.setFont(AppStyle.FONT_TITLE);
        titleLabel.setForeground(AppStyle.TITLE_COLOR);
        titleLabel.setIcon(AppStyle.loadIcon(AppStyle.IMG_MAP, 45, 45));
        titleLabel.setIconTextGap(15);
        titleWrapper.add(titleLabel);

        JButton createBtn = new JButton("Créer un Itinéraire");
        createBtn.setFont(new Font("Arial", Font.PLAIN, 16));
        createBtn.setForeground(Color.WHITE);
        createBtn.setBackground(AppStyle.TITLE_COLOR);
        createBtn.setFocusPainted(false);
        createBtn.setBorderPainted(false);
        createBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        createBtn.setPreferredSize(new Dimension(180, 40));
        
        createBtn.addActionListener(e -> {
            if (navListener != null) navListener.navigateTo("SEARCH_ITINERARY");
        });

        JPanel btnWrapper = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        btnWrapper.setBackground(AppStyle.BG_COLOR);
        btnWrapper.add(createBtn);

        JPanel dummyLeft = new JPanel();
        dummyLeft.setBackground(AppStyle.BG_COLOR);
        dummyLeft.setPreferredSize(new Dimension(190, 40));

        topRow.add(dummyLeft, BorderLayout.WEST);
        topRow.add(titleWrapper, BorderLayout.CENTER);
        topRow.add(btnWrapper, BorderLayout.EAST);

        gbc.gridy = 0;
        centerPanel.add(topRow, gbc);

        // Section B : Liste des favoris
        JPanel listBox = new JPanel(new BorderLayout());
        listBox.setBackground(AppStyle.BG_COLOR);
        listBox.setBorder(BorderFactory.createCompoundBorder(
                new AppStyle.RoundedBorder(AppStyle.TITLE_COLOR),
                new EmptyBorder(20, 30, 20, 30)
        ));
        listBox.setPreferredSize(new Dimension(800, 400));

        JLabel boxTitle = new JLabel("Liste de vos Itinéraires");
        boxTitle.setFont(new Font("Arial", Font.BOLD, 22));
        boxTitle.setForeground(AppStyle.TITLE_COLOR);

        // Conteneur dynamique
        listContainer = new JPanel();
        listContainer.setLayout(new BoxLayout(listContainer, BoxLayout.Y_AXIS));
        listContainer.setBackground(AppStyle.BG_COLOR);

        JLabel loading = new JLabel("Chargement de vos itinéraires...");
        loading.setForeground(Color.GRAY);
        listContainer.add(loading);

        JScrollPane scrollPane = new JScrollPane(listContainer);
        scrollPane.setBorder(null);
        scrollPane.getViewport().setBackground(AppStyle.BG_COLOR);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);

        listBox.add(boxTitle, BorderLayout.NORTH);
        listBox.add(Box.createVerticalStrut(20), BorderLayout.CENTER);
        listBox.add(scrollPane, BorderLayout.CENTER);

        JPanel listWrapper = new JPanel(new FlowLayout(FlowLayout.CENTER));
        listWrapper.setBackground(AppStyle.BG_COLOR);
        listWrapper.add(listBox);

        gbc.gridy = 1;
        centerPanel.add(listWrapper, gbc);

        return centerPanel;
    }

    // Méthodes de logique métier
    private void chargerFavoris() {
        listContainer.removeAll();
        listContainer.add(new JLabel("Récupération de vos favoris..."));
        listContainer.revalidate();
        listContainer.repaint();

        new Thread(() -> {
            List<Itineraire> favoris = GestionItineraire.recupererFavoris();
            SwingUtilities.invokeLater(() -> afficherFavoris(favoris));
        }).start();
    }

    private void afficherFavoris(List<Itineraire> favoris) {
        listContainer.removeAll();

        if (favoris == null || favoris.isEmpty()) {
            JLabel empty = new JLabel("Vous n'avez aucun itinéraire favori pour le moment.");
            empty.setFont(new Font("Arial", Font.ITALIC, 16));
            empty.setForeground(Color.GRAY);
            empty.setAlignmentX(Component.CENTER_ALIGNMENT);
            listContainer.add(empty);
        } else {
            for (Itineraire iti : favoris) {
                listContainer.add(createItineraryItem(iti));
                listContainer.add(Box.createVerticalStrut(15));
            }
        }

        listContainer.revalidate();
        listContainer.repaint();
    }

    private JPanel createItineraryItem(Itineraire iti) {
        JPanel itemPanel = new JPanel(new BorderLayout());
        itemPanel.setBackground(Color.WHITE);
        itemPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200), 1),
                new EmptyBorder(15, 20, 15, 20)
        ));
        itemPanel.setMaximumSize(new Dimension(720, 70));
        itemPanel.setCursor(new Cursor(Cursor.HAND_CURSOR));

        // Infos Itinéraire
        String nomAffichage = (iti.getNom() != null && !iti.getNom().isEmpty()) ? iti.getNom() : "Itinéraire #" + iti.getId();
        JLabel nameLabel = new JLabel(nomAffichage);
        nameLabel.setFont(new Font("Arial", Font.BOLD, 18));
        nameLabel.setForeground(AppStyle.TITLE_COLOR);

        String detailsText = "Cliquez pour voir les détails >";
        if (iti.getVilles() != null && !iti.getVilles().isEmpty()) {
            String depart = iti.getVilles().get(0).getNom();
            String arrivee = iti.getVilles().get(iti.getVilles().size() - 1).getNom();
            detailsText = depart + " ➝ " + arrivee;
        }

        JLabel detailsLabel = new JLabel(detailsText);
        detailsLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        detailsLabel.setForeground(Color.GRAY);

        JPanel textPanel = new JPanel(new GridLayout(2, 1));
        textPanel.setOpaque(false);
        textPanel.add(nameLabel);
        textPanel.add(detailsLabel);

        JLabel icon = new JLabel(AppStyle.loadIcon(AppStyle.IMG_ROUTE, 30, 30));
        icon.setBorder(new EmptyBorder(0, 0, 0, 15));

        itemPanel.add(icon, BorderLayout.WEST);
        itemPanel.add(textPanel, BorderLayout.CENTER);

        // Interaction
        itemPanel.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                Session.currentItineraire = iti;
                if (navListener != null) navListener.navigateTo("ITINERARY_DETAILS");
            }

            @Override
            public void mouseEntered(MouseEvent e) {
                itemPanel.setBackground(new Color(245, 245, 245));
                itemPanel.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(AppStyle.ORANGE_BTN, 1),
                        new EmptyBorder(15, 20, 15, 20)
                ));
            }

            @Override
            public void mouseExited(MouseEvent e) {
                itemPanel.setBackground(Color.WHITE);
                itemPanel.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(new Color(200, 200, 200), 1),
                        new EmptyBorder(15, 20, 15, 20)
                ));
            }
        });

        return itemPanel;
    }
}