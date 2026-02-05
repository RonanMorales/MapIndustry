import javax.swing.*;
import java.awt.*;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

import DATA.Itineraire;
import DATA.Session;
import JOB.GestionItineraire;

public class AddItineraryToFavoritesPanel extends JPanel {

    // Attributs
    private JTextField nameField;
    private JLabel subtitleLabel;

    // Constructeur
    public AddItineraryToFavoritesPanel(CardLayout cardLayout, JPanel mainContainer, NavigationListener navListener) {
        setLayout(new BorderLayout());
        setBackground(AppStyle.BG_COLOR);

        // Assemblage de l'interface
        add(new HeaderPanel(navListener), BorderLayout.NORTH);
        add(createCenterPanel(navListener), BorderLayout.CENTER);
        add(new FooterPanel(), BorderLayout.SOUTH);

        // Gestionnaire d'événements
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
        gbc.insets = new Insets(10, 0, 10, 0);

        // Titre
        JLabel titleLabel = new JLabel("Ajouter L'itinéraire au Favoris", SwingConstants.CENTER);
        titleLabel.setFont(AppStyle.FONT_TITLE);
        titleLabel.setForeground(AppStyle.TITLE_COLOR);

        gbc.gridy = 0;
        gbc.insets = new Insets(0, 0, 15, 0);
        centerPanel.add(titleLabel, gbc);

        // Sous-titre
        subtitleLabel = new JLabel("Chargement...", SwingConstants.CENTER);
        subtitleLabel.setFont(new Font("Arial", Font.PLAIN, 20));
        subtitleLabel.setForeground(Color.DARK_GRAY);

        gbc.gridy = 1;
        gbc.insets = new Insets(0, 0, 40, 0);
        centerPanel.add(subtitleLabel, gbc);

        // Champ de saisie
        nameField = new JTextField("Nom de votre itinéraire");
        AppStyle.styleTextField(nameField, new Dimension(350, 50));

        nameField.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (nameField.getText().equals("Nom de votre itinéraire")) {
                    nameField.setText("");
                    nameField.setForeground(AppStyle.TEXT_COLOR);
                }
            }
        });

        gbc.gridy = 2;
        gbc.insets = new Insets(0, 0, 20, 0);
        centerPanel.add(nameField, gbc);

        // Bouton d'action
        JButton saveBtn = new JButton("Enregistrer");
        AppStyle.styleOrangeButton(saveBtn, new Dimension(350, 55));

        saveBtn.addActionListener(e -> performSave(navListener));

        gbc.gridy = 3;
        gbc.insets = new Insets(0, 0, 20, 0);
        centerPanel.add(saveBtn, gbc);

        // Lien d'annulation
        JLabel cancelLink = AppStyle.createLink("<html><center>←<br>Annuler</center></html>");

        cancelLink.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (navListener != null) navListener.navigateTo("SEARCH_ITINERARY");
            }
        });

        JPanel linkWrapper = new JPanel(new FlowLayout(FlowLayout.LEFT));
        linkWrapper.setBackground(AppStyle.BG_COLOR);
        linkWrapper.setPreferredSize(new Dimension(350, 60));
        linkWrapper.add(cancelLink);

        gbc.gridy = 4;
        centerPanel.add(linkWrapper, gbc);

        return centerPanel;
    }

    // Méthodes de logique métier
    private void updateUIFromSession() {
        Itineraire current = Session.currentItineraire;
        nameField.setText("Nom de votre itinéraire");
        nameField.setForeground(Color.GRAY);

        if (current != null) {
            String villeDepart = "Départ";
            String villeArrivee = "Arrivée";

            if (current.getRoutes() != null && !current.getRoutes().isEmpty()) {
                if (current.getRoutes().get(0).getVilleDepart() != null) {
                    villeDepart = current.getRoutes().get(0).getVilleDepart().getNom();
                }
                int lastIndex = current.getRoutes().size() - 1;
                if (current.getRoutes().get(lastIndex).getVilleArrivee() != null) {
                    villeArrivee = current.getRoutes().get(lastIndex).getVilleArrivee().getNom();
                }
            } else if (current.getVilles() != null && !current.getVilles().isEmpty()) {
                villeDepart = current.getVilles().get(0).getNom();
                villeArrivee = current.getVilles().get(current.getVilles().size() - 1).getNom();
            }

            subtitleLabel.setText("Itinéraire de " + villeDepart + " à " + villeArrivee);
        } else {
            subtitleLabel.setText("Aucun itinéraire sélectionné");
        }
    }

    private void performSave(NavigationListener navListener) {
        String nomSaisi = nameField.getText().trim();

        if (Session.currentItineraire == null) {
            JOptionPane.showMessageDialog(this, "Aucun itinéraire n'a été calculé.", "Erreur", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (nomSaisi.isEmpty() || nomSaisi.equals("Nom de votre itinéraire")) {
            JOptionPane.showMessageDialog(this, "Veuillez donner un nom à votre itinéraire.", "Attention", JOptionPane.WARNING_MESSAGE);
            return;
        }

        new Thread(() -> {
            Boolean succes = GestionItineraire.ajouterFavoris(Session.currentItineraire, nomSaisi);

            SwingUtilities.invokeLater(() -> {
                if (succes) {
                    JOptionPane.showMessageDialog(this, "Itinéraire ajouté aux favoris !");
                    if (navListener != null) navListener.navigateTo("MY_ITINERARIES");
                } else {
                    JOptionPane.showMessageDialog(this, "Erreur lors de l'enregistrement.", "Erreur", JOptionPane.ERROR_MESSAGE);
                }
            });
        }).start();
    }
}