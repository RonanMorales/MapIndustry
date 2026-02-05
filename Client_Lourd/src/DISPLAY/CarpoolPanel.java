import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.Locale;

import DATA.Ville;
import JOB.GestionCovoiturage;

public class CarpoolPanel extends JPanel {

    // Attributs
    private Ville selectedVilleDepart;
    private Ville selectedVilleArrivee;
    private JLabel resultInfo;

    // Constructeur
    public CarpoolPanel() {
        setLayout(null);
        setBackground(AppStyle.BG_COLOR);
        setSize(1000, 450);

        initUI();
    }

    // Initialisation de l'interface
    private void initUI() {
        add(createSeparator());
        add(createTitle());
        add(createSearchBarPanel());
        add(createResultPanel());
    }

    // Création du séparateur
    private JSeparator createSeparator() {
        JSeparator sep = new JSeparator();
        sep.setForeground(AppStyle.TITLE_COLOR);
        sep.setBounds(100, 0, 800, 10);
        return sep;
    }

    // Création du titre
    private JLabel createTitle() {
        JLabel searchTitle = new JLabel("<html><center>Rechercher point central de<br>covoiturage</center></html>", SwingConstants.CENTER);
        searchTitle.setFont(AppStyle.FONT_TITLE);
        searchTitle.setForeground(AppStyle.TITLE_COLOR);
        searchTitle.setBounds(0, 50, 1000, 80);
        return searchTitle;
    }

    // Création de la barre de recherche
    private JPanel createSearchBarPanel() {
        JPanel searchBarPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        searchBarPanel.setBackground(AppStyle.BG_COLOR);
        searchBarPanel.setBorder(new AppStyle.RoundedBorder(AppStyle.TITLE_COLOR));
        searchBarPanel.setBounds(200, 150, 600, 60);

        // Champ Départ
        AutoCompleteTextField fieldDepart = new AutoCompleteTextField("Départ", cityString -> {
            new Thread(() -> {
                Ville v = GestionCovoiturage.rechercherVilleParNom((String) cityString);
                if (v != null) {
                    this.selectedVilleDepart = v;
                }
            }).start();
        });
        fieldDepart.setPreferredSize(new Dimension(140, 30));
        fieldDepart.setFont(new Font("Arial", Font.PLAIN, 18));

        // Champ Arrivée
        AutoCompleteTextField fieldArrivee = new AutoCompleteTextField("Arrivée", cityString -> {
            new Thread(() -> {
                Ville v = GestionCovoiturage.rechercherVilleParNom((String) cityString);
                if (v != null) {
                    this.selectedVilleArrivee = v;
                }
            }).start();
        });
        fieldArrivee.setPreferredSize(new Dimension(140, 30));
        fieldArrivee.setFont(new Font("Arial", Font.PLAIN, 18));

        // Icônes et Bouton
        JLabel iconDepart = new JLabel(AppStyle.loadIcon(AppStyle.IMG_SEARCH, 24, 24));
        JLabel iconArrivee = new JLabel(AppStyle.loadIcon(AppStyle.IMG_SEARCH, 24, 24));

        JButton searchBtn = new JButton(AppStyle.loadIcon(AppStyle.IMG_SEARCH, 30, 30));
        searchBtn.setBorderPainted(false);
        searchBtn.setContentAreaFilled(false);
        searchBtn.setFocusPainted(false);
        searchBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));

        searchBtn.addActionListener(e -> performSearch());

        // Assemblage
        searchBarPanel.add(Box.createHorizontalStrut(10));
        searchBarPanel.add(iconDepart);
        searchBarPanel.add(fieldDepart);
        searchBarPanel.add(new JLabel("   "));
        searchBarPanel.add(iconArrivee);
        searchBarPanel.add(fieldArrivee);
        searchBarPanel.add(Box.createHorizontalStrut(20));
        searchBarPanel.add(searchBtn);

        return searchBarPanel;
    }

    // Création du panneau de résultats
    private JPanel createResultPanel() {
        JPanel resultPanel = new JPanel();
        resultPanel.setLayout(new BoxLayout(resultPanel, BoxLayout.Y_AXIS));
        resultPanel.setBackground(AppStyle.BG_COLOR);
        resultPanel.setBorder(BorderFactory.createCompoundBorder(
                new AppStyle.RoundedBorder(AppStyle.TITLE_COLOR),
                new EmptyBorder(15, 20, 15, 20)));
        resultPanel.setBounds(200, 230, 600, 150);

        JLabel resultTitle = new JLabel("Point de Rassemblement");
        resultTitle.setFont(new Font("Arial", Font.BOLD, 20));
        resultTitle.setForeground(AppStyle.TITLE_COLOR);
        resultTitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        resultInfo = new JLabel("Veuillez sélectionner deux villes...");
        resultInfo.setFont(new Font("Arial", Font.PLAIN, 16));
        resultInfo.setForeground(Color.DARK_GRAY);
        resultInfo.setAlignmentX(Component.LEFT_ALIGNMENT);

        resultPanel.add(resultTitle);
        resultPanel.add(Box.createRigidArea(new Dimension(0, 15)));
        resultPanel.add(resultInfo);

        return resultPanel;
    }

    // Logique de recherche
    private void performSearch() {
        if (selectedVilleDepart == null || selectedVilleArrivee == null) {
            JOptionPane.showMessageDialog(this, "Veuillez sélectionner une ville de départ et d'arrivée valide (attendez que la ville soit reconnue).");
            return;
        }

        resultInfo.setText("Calcul en cours...");

        new Thread(() -> {
            Double[] coords = GestionCovoiturage.calculerPointDeRencontre(selectedVilleDepart, selectedVilleArrivee);

            SwingUtilities.invokeLater(() -> {
                if (coords != null && (coords[0] != 0.0 || coords[1] != 0.0)) {
                    String resultText = String.format(Locale.US,
                            "<html>Coordonnées du centre :<br><b>Latitude :</b> %.5f<br><b>Longitude :</b> %.5f</html>",
                            coords[0], coords[1]);
                    resultInfo.setText(resultText);
                } else {
                    resultInfo.setText("Impossible de calculer le point central (Erreur API).");
                }
            });
        }).start();
    }
}