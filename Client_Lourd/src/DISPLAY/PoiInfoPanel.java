import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

import DATA.POI;
import DATA.Session;
import JOB.Response;
import JOB.GestionPOI;

public class PoiInfoPanel extends JPanel {

    // Attributs
    private JLabel titleLabel;
    private JLabel categoryLabel;
    private JTextArea descriptionArea;
    private JLabel distanceLabel;
    private JLabel pmrLabel;
    private JComboBox<String> noteCombo;
    private JButton noteBtn;

    // Constructeur
    public PoiInfoPanel(CardLayout cardLayout, JPanel mainContainer, NavigationListener navListener) {
        setLayout(new BorderLayout());
        setBackground(AppStyle.BG_COLOR);

        // Assemblage de l'interface
        add(new HeaderPanel(navListener), BorderLayout.NORTH);
        add(new JScrollPane(createCenterPanel(navListener)), BorderLayout.CENTER);
        add(new FooterPanel(), BorderLayout.SOUTH);

        // Chargement des données à l'affichage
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
        gbc.insets = new Insets(10, 50, 20, 50);

        // Section A : Titre du POI
        gbc.gridy = 0;
        gbc.insets = new Insets(10, 0, 30, 0);
        centerPanel.add(createTitleSection(), gbc);

        // Section B : Boite d'informations
        gbc.gridy = 1;
        centerPanel.add(createInfoBoxWrapper(), gbc);

        // Section C : Barre d'action
        gbc.gridy = 2;
        centerPanel.add(createActionPanel(navListener), gbc);

        return centerPanel;
    }

    private JPanel createTitleSection() {
        JPanel titleWrapper = new JPanel(new GridLayout(2, 1));
        titleWrapper.setBackground(AppStyle.BG_COLOR);

        titleLabel = new JLabel("Chargement...", SwingConstants.CENTER);
        titleLabel.setFont(AppStyle.FONT_TITLE);
        titleLabel.setForeground(AppStyle.TITLE_COLOR);

        categoryLabel = new JLabel("...", SwingConstants.CENTER);
        categoryLabel.setFont(new Font("Arial", Font.ITALIC, 18));
        categoryLabel.setForeground(Color.GRAY);

        titleWrapper.add(titleLabel);
        titleWrapper.add(categoryLabel);

        return titleWrapper;
    }

    private JPanel createInfoBoxWrapper() {
        JPanel infoBox = new JPanel(new BorderLayout());
        infoBox.setBackground(AppStyle.BG_COLOR);
        infoBox.setBorder(new AppStyle.RoundedBorder(AppStyle.TITLE_COLOR));
        infoBox.setPreferredSize(new Dimension(800, 300));

        infoBox.add(createInfosContent(), BorderLayout.CENTER);

        JPanel boxWrapper = new JPanel(new FlowLayout(FlowLayout.CENTER));
        boxWrapper.setBackground(AppStyle.BG_COLOR);
        boxWrapper.add(infoBox);

        return boxWrapper;
    }

    private JPanel createActionPanel(NavigationListener navListener) {
        JPanel actionPanel = new JPanel(new BorderLayout());
        actionPanel.setBackground(AppStyle.BG_COLOR);
        actionPanel.setPreferredSize(new Dimension(800, 50));

        // Gauche : Retour
        JLabel backLink = new JLabel("← Retour");
        backLink.setFont(AppStyle.FONT_LINK);
        backLink.setForeground(AppStyle.TITLE_COLOR);
        backLink.setCursor(new Cursor(Cursor.HAND_CURSOR));

        backLink.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (navListener != null) {
                    if (Session.currentItineraire == null) {
                        navListener.navigateTo("CITY_INFO");
                    } else {
                        navListener.navigateTo("POI_LIST");
                    }
                }
            }
        });

        // Droite : Notation
        JPanel ratingPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 0));
        ratingPanel.setBackground(AppStyle.BG_COLOR);

        String[] notes = {"Note...", "1", "2", "3", "4", "5"};
        noteCombo = new JComboBox<>(notes);
        noteCombo.setFont(new Font("Arial", Font.PLAIN, 16));
        noteCombo.setForeground(Color.DARK_GRAY);
        noteCombo.setBackground(Color.WHITE);
        noteCombo.setPreferredSize(new Dimension(100, 45));
        noteCombo.setBorder(new LineBorder(AppStyle.TITLE_COLOR, 1));

        noteBtn = new JButton("Noter");
        AppStyle.styleOrangeButton(noteBtn, new Dimension(120, 45));
        noteBtn.addActionListener(e -> performRating());

        ratingPanel.add(noteCombo);
        ratingPanel.add(noteBtn);

        actionPanel.add(backLink, BorderLayout.WEST);
        actionPanel.add(ratingPanel, BorderLayout.EAST);

        JPanel actionWrapper = new JPanel(new FlowLayout(FlowLayout.CENTER));
        actionWrapper.setBackground(AppStyle.BG_COLOR);
        actionWrapper.add(actionPanel);

        return actionWrapper;
    }

    private JPanel createInfosContent() {
        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setBackground(AppStyle.BG_COLOR);
        content.setBorder(new EmptyBorder(30, 40, 30, 40));

        // Description
        JLabel descTitle = new JLabel("Description :");
        descTitle.setFont(new Font("Arial", Font.BOLD, 16));
        descTitle.setForeground(AppStyle.TITLE_COLOR);
        descTitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        descriptionArea = new JTextArea("Aucune description disponible.");
        descriptionArea.setFont(new Font("Arial", Font.PLAIN, 16));
        descriptionArea.setForeground(Color.DARK_GRAY);
        descriptionArea.setBackground(AppStyle.BG_COLOR);
        descriptionArea.setLineWrap(true);
        descriptionArea.setWrapStyleWord(true);
        descriptionArea.setEditable(false);
        descriptionArea.setAlignmentX(Component.LEFT_ALIGNMENT);
        descriptionArea.setMaximumSize(new Dimension(700, 100));

        // Infos Techniques
        JPanel specsPanel = new JPanel(new GridLayout(1, 2));
        specsPanel.setBackground(AppStyle.BG_COLOR);
        specsPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        specsPanel.setMaximumSize(new Dimension(700, 50));

        distanceLabel = new JLabel("Distance : N/A");
        distanceLabel.setFont(new Font("Arial", Font.PLAIN, 16));
        distanceLabel.setIcon(AppStyle.loadIcon(AppStyle.IMG_ROUTE, 24, 24));

        pmrLabel = new JLabel("Accessibilité : Inconnue");
        pmrLabel.setFont(new Font("Arial", Font.PLAIN, 16));

        specsPanel.add(distanceLabel);
        specsPanel.add(pmrLabel);

        content.add(descTitle);
        content.add(Box.createVerticalStrut(10));
        content.add(descriptionArea);
        content.add(Box.createVerticalStrut(30));
        content.add(new JSeparator());
        content.add(Box.createVerticalStrut(20));
        content.add(specsPanel);

        return content;
    }

    // Méthodes de logique métier
    private void updateUIFromSession() {
        POI p = Session.currentPOI;

        if (p != null) {
            titleLabel.setText((p.getNom() != null) ? p.getNom() : "POI Sans Nom");
            categoryLabel.setText(p.getType());
            descriptionArea.setText("Découvrez ce lieu d'intérêt situé dans la ville.");

            if (p.getDistanceDepuisLeCentre() != null) {
                distanceLabel.setText(String.format("Distance du centre : %.2f km", p.getDistanceDepuisLeCentre()));
            } else {
                distanceLabel.setText("Distance du centre : N/A");
            }

            if (p.isAccessiblePMR()) {
                pmrLabel.setText("Accessible PMR");
                pmrLabel.setForeground(new Color(0, 150, 0));
                pmrLabel.setIcon(UIManager.getIcon("OptionPane.informationIcon"));
            } else {
                pmrLabel.setText("Non accessible PMR");
                pmrLabel.setForeground(Color.GRAY);
                pmrLabel.setIcon(null);
            }
        } else {
            titleLabel.setText("Aucun POI sélectionné");
        }
        noteCombo.setSelectedIndex(0);
        noteBtn.setEnabled(true);
    }

    private void performRating() {
        if (Session.currentPOI == null) {
            JOptionPane.showMessageDialog(this, "Erreur : Aucun POI sélectionné.", "Erreur", JOptionPane.ERROR_MESSAGE);
            return;
        }

        String selected = (String) noteCombo.getSelectedItem();
        if ("Note...".equals(selected) || selected == null) {
            JOptionPane.showMessageDialog(this, "Veuillez sélectionner une note.", "Information", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int note;
        try {
            note = Integer.parseInt(selected);
        } catch (NumberFormatException ex) {
            return;
        }

        noteBtn.setEnabled(false);
        noteBtn.setText("Envoi...");

        new Thread(() -> {
            Response response = GestionPOI.noterPOI(Session.currentPOI, note);

            SwingUtilities.invokeLater(() -> {
                noteBtn.setEnabled(true);
                noteBtn.setText("Noter");

                if (response.isOk()) {
                    JOptionPane.showMessageDialog(this, "Succès ! Votre note de " + note + "/5 a été enregistrée.");
                    noteCombo.setSelectedIndex(0);
                } else {
                    String msg = (response.getMessage() != null) ? response.getMessage() : "Erreur inconnue";
                    JOptionPane.showMessageDialog(this, "Erreur : " + msg, "Erreur", JOptionPane.ERROR_MESSAGE);
                }
            });
        }).start();
    }
}