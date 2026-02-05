import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.MatteBorder;
import java.awt.*;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;

import DATA.Itineraire;
import DATA.POI;
import DATA.Session;
import JOB.GestionPOI;
import JOB.TriesPoi;
import JOB.FiltresPOI;

public class PoiItineraryPanel extends JPanel {

    // Attributs
    private JPanel poiContainer;
    private NavigationListener navListener;
    
    // Listes pour la gestion des filtres
    private List<POI> originalPoisList = new ArrayList<>();
    private List<POI> currentPoisList = new ArrayList<>();

    // Constructeur
    public PoiItineraryPanel(CardLayout cardLayout, JPanel mainContainer, NavigationListener navListener) {
        this.navListener = navListener;
        
        setLayout(new BorderLayout());
        setBackground(AppStyle.BG_COLOR);

        add(new HeaderPanel(navListener), BorderLayout.NORTH);

        JScrollPane scrollPane = new JScrollPane(createCenterPanel());
        scrollPane.setBorder(null);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        add(scrollPane, BorderLayout.CENTER);

        add(new FooterPanel(), BorderLayout.SOUTH);

        this.addComponentListener(new ComponentAdapter() {
            @Override
            public void componentShown(ComponentEvent e) {
                chargerLesPOIs();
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
        gbc.insets = new Insets(20, 50, 20, 50);

        // Titre
        JLabel titleLabel = new JLabel("POI de L'itinéraire", SwingConstants.CENTER);
        titleLabel.setFont(AppStyle.FONT_TITLE);
        titleLabel.setForeground(AppStyle.TITLE_COLOR);
        titleLabel.setIcon(AppStyle.loadIcon(AppStyle.IMG_MAP, 45, 45));
        titleLabel.setIconTextGap(15);

        gbc.gridy = 0;
        gbc.insets = new Insets(0, 0, 30, 0);
        centerPanel.add(titleLabel, gbc);

        // Cadre Principal
        JPanel poiBox = new JPanel(new BorderLayout());
        poiBox.setBackground(AppStyle.BG_COLOR);
        poiBox.setBorder(new AppStyle.RoundedBorder(AppStyle.TITLE_COLOR));
        poiBox.setPreferredSize(new Dimension(600, 400));

        // En-tête de la boite (Retour + Filtres)
        poiBox.add(createBoxHeader(), BorderLayout.NORTH);

        // Liste des POI
        poiContainer = new JPanel();
        poiContainer.setLayout(new BoxLayout(poiContainer, BoxLayout.Y_AXIS));
        poiContainer.setBackground(AppStyle.BG_COLOR);
        poiContainer.setBorder(new EmptyBorder(10, 10, 10, 10));

        JLabel loading = new JLabel("Chargement des POI...");
        loading.setForeground(Color.GRAY);
        poiContainer.add(loading);

        JScrollPane internalScroll = new JScrollPane(poiContainer);
        internalScroll.setBorder(null);
        internalScroll.getViewport().setBackground(AppStyle.BG_COLOR);
        internalScroll.getVerticalScrollBar().setUnitIncrement(16);

        poiBox.add(internalScroll, BorderLayout.CENTER);

        gbc.gridy = 1;
        centerPanel.add(poiBox, gbc);

        return centerPanel;
    }

    private JPanel createBoxHeader() {
        JPanel boxHeader = new JPanel(new BorderLayout());
        boxHeader.setBackground(AppStyle.BG_COLOR);
        boxHeader.setBorder(BorderFactory.createCompoundBorder(
                new MatteBorder(0, 0, 2, 0, AppStyle.TITLE_COLOR),
                new EmptyBorder(10, 15, 10, 15)
        ));

        // Gauche : Retour + Titre
        JPanel leftHeader = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 0));
        leftHeader.setBackground(AppStyle.BG_COLOR);

        JLabel backLink = new JLabel("<html>← Retour</html>");
        backLink.setFont(new Font("Arial", Font.PLAIN, 18));
        backLink.setForeground(AppStyle.TITLE_COLOR);
        backLink.setCursor(new Cursor(Cursor.HAND_CURSOR));
        backLink.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if(navListener != null) navListener.navigateTo("ITINERARY_DETAILS");
            }
        });

        JLabel poiTitle = new JLabel("Points d'Intérêt");
        poiTitle.setFont(new Font("Arial", Font.BOLD, 20));
        poiTitle.setForeground(AppStyle.TITLE_COLOR);
        leftHeader.add(backLink);
        leftHeader.add(poiTitle);

        // Droite : Trier & Filtrer
        JPanel rightHeader = new JPanel(new FlowLayout(FlowLayout.RIGHT, 20, 0));
        rightHeader.setBackground(AppStyle.BG_COLOR);

        JLabel sortLabel = new JLabel("Trier ▼");
        sortLabel.setFont(new Font("Arial", Font.BOLD, 16));
        sortLabel.setForeground(AppStyle.ORANGE_BTN);
        sortLabel.setCursor(new Cursor(Cursor.HAND_CURSOR));
        sortLabel.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                afficherMenuTri(e.getComponent());
            }
        });

        JLabel filterLabel = new JLabel("Filtrer ▼");
        filterLabel.setFont(new Font("Arial", Font.BOLD, 16));
        filterLabel.setForeground(AppStyle.TITLE_COLOR);
        filterLabel.setCursor(new Cursor(Cursor.HAND_CURSOR));
        filterLabel.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                afficherMenuFiltre(e.getComponent());
            }
        });

        rightHeader.add(sortLabel);
        rightHeader.add(Box.createHorizontalStrut(20));
        rightHeader.add(filterLabel);

        boxHeader.add(leftHeader, BorderLayout.WEST);
        boxHeader.add(rightHeader, BorderLayout.EAST);

        return boxHeader;
    }

    // Gestion des Menus Contextuels
    private void afficherMenuTri(Component invoker) {
        JPopupMenu popup = new JPopupMenu();
        JMenuItem triCroissant = new JMenuItem("Note Croissante (1 -> 5)");
        triCroissant.addActionListener(e -> appliquerTri(TriesPoi.NOTE_CROISSANTE));
        JMenuItem triDecroissant = new JMenuItem("Note Décroissante (5 -> 1)");
        triDecroissant.addActionListener(e -> appliquerTri(TriesPoi.NOTE_DECROISSANTE));

        popup.add(triDecroissant);
        popup.add(triCroissant);
        popup.show(invoker, 0, invoker.getHeight());
    }

    private void afficherMenuFiltre(Component invoker) {
        JPopupMenu popup = new JPopupMenu();

        JMenuItem tout = new JMenuItem("Tout afficher");
        tout.addActionListener(e -> appliquerFiltre(FiltresPOI.TOUT));
        
        JMenuItem culture = new JMenuItem("Culture (Musées, Histoire)");
        culture.addActionListener(e -> appliquerFiltre(FiltresPOI.CULTURE));

        JMenuItem nature = new JMenuItem("Nature (Parcs, Jardins)");
        nature.addActionListener(e -> appliquerFiltre(FiltresPOI.NATURE));
        
        JMenuItem resto = new JMenuItem("Restauration");
        resto.addActionListener(e -> appliquerFiltre(FiltresPOI.RESTAURATION));

        JMenuItem pmr = new JMenuItem("Accessible PMR uniquement");
        pmr.addActionListener(e -> appliquerFiltre(FiltresPOI.ACCESSIBLE_PMR));

        popup.add(tout);
        popup.add(new JSeparator());
        popup.add(culture);
        popup.add(nature);
        popup.add(resto);
        popup.add(new JSeparator());
        popup.add(pmr);

        popup.show(invoker, 0, invoker.getHeight());
    }

    // Logique Métier (Tri, Filtre, Chargement)
    private void appliquerTri(TriesPoi typeTri) {
        if (currentPoisList == null || currentPoisList.isEmpty()) return;
        // currentPoisList = GestionPOI.trierPOI(currentPoisList, typeTri); // Décommenter quand implémenté
        afficherListePOIs(currentPoisList);
    }

    private void appliquerFiltre(FiltresPOI filtre) {
        if (originalPoisList == null || originalPoisList.isEmpty()) return;
        List<POI> resultatsFiltres = GestionPOI.filtrerPOI(originalPoisList, filtre);
        currentPoisList = resultatsFiltres;
        afficherListePOIs(currentPoisList);
    }

    private void chargerLesPOIs() {
        if (Session.currentItineraire == null) {
            updateListDisplay(null, "Aucun itinéraire sélectionné.");
            return;
        }
        poiContainer.removeAll();
        poiContainer.add(new JLabel("Recherche des points d'intérêt..."));
        poiContainer.revalidate();
        poiContainer.repaint();

        new Thread(() -> {
            List<POI> resultats = GestionPOI.recupererPOI(Session.currentItineraire);
            
            SwingUtilities.invokeLater(() -> {
                if (resultats == null || resultats.isEmpty()) {
                    updateListDisplay(null, "Aucun POI trouvé.");
                } else {
                    originalPoisList = resultats;
                    currentPoisList = resultats;
                    afficherListePOIs(currentPoisList);
                }
            });
        }).start();
    }

    private void updateListDisplay(List<POI> pois, String message) {
        poiContainer.removeAll();
        if (message != null) {
            JLabel lbl = new JLabel(message);
            lbl.setFont(new Font("Arial", Font.ITALIC, 16));
            lbl.setForeground(Color.GRAY);
            lbl.setAlignmentX(Component.CENTER_ALIGNMENT);
            poiContainer.add(lbl);
        }
        poiContainer.revalidate();
        poiContainer.repaint();
    }

    private void afficherListePOIs(List<POI> pois) {
        poiContainer.removeAll();

        String txt = pois.isEmpty() ? "Aucun résultat pour ce filtre" : pois.size() + " points d'intérêt";
        JLabel countLabel = new JLabel(txt);
        countLabel.setFont(new Font("Arial", Font.BOLD, 14));
        countLabel.setForeground(AppStyle.TITLE_COLOR);
        countLabel.setBorder(new EmptyBorder(0, 0, 10, 0));
        poiContainer.add(countLabel);

        for (POI p : pois) {
            poiContainer.add(createPoiItem(p));
        }

        poiContainer.revalidate();
        poiContainer.repaint();
    }

    private JPanel createPoiItem(POI p) {
        JPanel row = new JPanel(new BorderLayout());
        row.setBackground(AppStyle.BG_COLOR);
        row.setBorder(BorderFactory.createCompoundBorder(
                new MatteBorder(0, 0, 1, 0, Color.LIGHT_GRAY),
                new EmptyBorder(10, 5, 10, 5)
        ));
        row.setMaximumSize(new Dimension(600, 70));
        row.setCursor(new Cursor(Cursor.HAND_CURSOR));

        // Gauche : Infos
        JPanel leftPanel = new JPanel(new GridLayout(2, 1));
        leftPanel.setBackground(AppStyle.BG_COLOR);

        String nomStr = (p.getNom() != null) ? p.getNom() : "Nom inconnu";
        JLabel nameLabel = new JLabel(nomStr);
        nameLabel.setFont(new Font("Arial", Font.BOLD, 16));
        nameLabel.setForeground(AppStyle.TITLE_COLOR);

        JLabel catLabel = new JLabel(p.getType());
        catLabel.setFont(new Font("Arial", Font.ITALIC, 13));
        catLabel.setForeground(Color.GRAY);

        leftPanel.add(nameLabel);
        leftPanel.add(catLabel);

        // Droite : Note & Distance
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

        // Interaction
        row.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                Session.currentPOI = p;
                if (navListener != null) navListener.navigateTo("POI_INFO");
            }
            @Override
            public void mouseEntered(MouseEvent e) {
                Color hover = new Color(245, 245, 245);
                row.setBackground(hover);
                leftPanel.setBackground(hover);
                rightPanel.setBackground(hover);
                notePanel.setBackground(hover);
                distPanel.setBackground(hover);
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

        return row;
    }
}