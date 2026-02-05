import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.MatteBorder;
import java.awt.*;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;

import DATA.CompteItem;
import DATA.Session;
import JOB.GestionCompte;

public class AccountManagementPanel extends JPanel {

    // Attributs
    private JPanel accountsContainer;
    private NavigationListener navListener;

    // Constructeur
    public AccountManagementPanel(CardLayout cardLayout, JPanel mainContainer, NavigationListener navListener) {
        this.navListener = navListener;

        setLayout(new BorderLayout());
        setBackground(AppStyle.BG_COLOR);

        // Assemblage de l'interface
        add(new HeaderPanel(navListener), BorderLayout.NORTH);
        add(new JScrollPane(createCenterPanel()), BorderLayout.CENTER);
        add(new FooterPanel(), BorderLayout.SOUTH);

        // Gestionnaire d'événements
        this.addComponentListener(new ComponentAdapter() {
            @Override
            public void componentShown(ComponentEvent e) {
                chargerDonnees();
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
        gbc.insets = new Insets(20, 0, 20, 0);

        JLabel titleLabel = new JLabel("Gestion des Comptes", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 32));
        titleLabel.setForeground(AppStyle.TITLE_COLOR);

        gbc.gridy = 0;
        gbc.insets = new Insets(10, 0, 30, 0);
        centerPanel.add(titleLabel, gbc);

        JPanel tableBox = new JPanel(new BorderLayout());
        tableBox.setBackground(Color.WHITE);
        tableBox.setBorder(new AppStyle.RoundedBorder(AppStyle.TITLE_COLOR));
        tableBox.setPreferredSize(new Dimension(600, 300));

        tableBox.add(createTableHeader(), BorderLayout.NORTH);

        accountsContainer = new JPanel();
        accountsContainer.setLayout(new BoxLayout(accountsContainer, BoxLayout.Y_AXIS));
        accountsContainer.setBackground(Color.WHITE);

        JScrollPane internalScroll = new JScrollPane(accountsContainer);
        internalScroll.setBorder(null);
        internalScroll.getViewport().setBackground(Color.WHITE);

        tableBox.add(internalScroll, BorderLayout.CENTER);

        JPanel boxWrapper = new JPanel(new FlowLayout(FlowLayout.CENTER));
        boxWrapper.setBackground(AppStyle.BG_COLOR);
        boxWrapper.add(tableBox);

        gbc.gridy = 1;
        gbc.insets = new Insets(0, 0, 0, 0);
        centerPanel.add(boxWrapper, gbc);

        return centerPanel;
    }

    private JPanel createTableHeader() {
        JPanel header = new JPanel(new GridBagLayout());
        header.setBackground(Color.WHITE);
        header.setBorder(new MatteBorder(0, 0, 3, 0, AppStyle.TITLE_COLOR));
        header.setPreferredSize(new Dimension(600, 40));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.CENTER;
        gbc.insets = new Insets(5, 10, 5, 10);

        gbc.gridx = 0; gbc.weightx = 0.15; header.add(createHeaderLabel("Id"), gbc);
        gbc.gridx = 1; gbc.weightx = 0.45; header.add(createHeaderLabel("login"), gbc);
        gbc.gridx = 2; gbc.weightx = 0.20; header.add(createHeaderLabel("estAdmin"), gbc);
        gbc.gridx = 3; gbc.weightx = 0.20; header.add(new JLabel(""), gbc);

        return header;
    }

    private JLabel createHeaderLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(new Font("Arial", Font.BOLD, 18));
        lbl.setForeground(AppStyle.TITLE_COLOR);
        return lbl;
    }

    // Méthodes de gestion des données
    private void chargerDonnees() {
        accountsContainer.removeAll();
        JLabel loading = new JLabel("Chargement des comptes...");
        loading.setBorder(new EmptyBorder(10, 10, 10, 10));
        accountsContainer.add(loading);
        accountsContainer.revalidate();
        accountsContainer.repaint();

        new Thread(() -> {
            List<CompteItem> comptes = GestionCompte.recuperationComptes();

            SwingUtilities.invokeLater(() -> {
                accountsContainer.removeAll();

                if (comptes == null) {
                    JLabel err = new JLabel("Erreur : Impossible de récupérer les comptes.");
                    err.setForeground(Color.RED);
                    err.setBorder(new EmptyBorder(10, 10, 10, 10));
                    accountsContainer.add(err);
                } else if (comptes.isEmpty()) {
                    JLabel empty = new JLabel("Aucun compte trouvé.");
                    empty.setBorder(new EmptyBorder(10, 10, 10, 10));
                    accountsContainer.add(empty);
                } else {
                    for (CompteItem c : comptes) {
                        accountsContainer.add(createAccountRow(c));
                    }
                }
                accountsContainer.revalidate();
                accountsContainer.repaint();
            });
        }).start();
    }

    private JPanel createAccountRow(CompteItem c) {
        JPanel row = new JPanel(new GridBagLayout());
        row.setBackground(Color.WHITE);
        row.setBorder(new MatteBorder(0, 0, 2, 0, AppStyle.TITLE_COLOR));
        row.setMaximumSize(new Dimension(600, 45));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.CENTER;
        gbc.insets = new Insets(5, 10, 5, 10);

        // Affichage des informations
        gbc.gridx = 0; gbc.weightx = 0.15;
        String idStr = c.getId() != null ? String.valueOf(c.getId()) : "-";
        JLabel lblId = new JLabel(idStr);
        lblId.setFont(new Font("Arial", Font.PLAIN, 16));
        lblId.setForeground(Color.GRAY);
        row.add(lblId, gbc);

        gbc.gridx = 1; gbc.weightx = 0.45;
        JLabel lblLogin = new JLabel(c.getLogin());
        lblLogin.setFont(new Font("Arial", Font.PLAIN, 16));
        lblLogin.setForeground(Color.DARK_GRAY);
        row.add(lblLogin, gbc);

        gbc.gridx = 2; gbc.weightx = 0.20;
        JLabel lblAdmin = new JLabel(String.valueOf(c.estAdmin()));
        lblAdmin.setFont(new Font("Arial", Font.PLAIN, 16));
        lblAdmin.setForeground(Color.GRAY);
        row.add(lblAdmin, gbc);

        // Boutons d'action
        gbc.gridx = 3; gbc.weightx = 0.20;
        JPanel actionsPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 0));
        actionsPanel.setBackground(Color.WHITE);

        JLabel editIcon = new JLabel();
        ImageIcon iconEdit = loadIcon("img/modif_compte.png", 24, 24); 
        if (iconEdit != null) editIcon.setIcon(iconEdit);
        else editIcon.setText("EDIT");
        editIcon.setCursor(new Cursor(Cursor.HAND_CURSOR));

        JLabel deleteIcon = new JLabel();
        ImageIcon iconDelete = loadIcon("img/supp_compte.png", 24, 24);
        if (iconDelete != null) deleteIcon.setIcon(iconDelete);
        else deleteIcon.setText("SUPP");
        deleteIcon.setCursor(new Cursor(Cursor.HAND_CURSOR));

        editIcon.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                Session.userToEdit = c;
                if (navListener != null) {
                    navListener.navigateTo("EDIT_USER_ADMIN");
                }
            }
        });

        deleteIcon.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                Session.userToDelete = c;
                if (navListener != null) {
                    navListener.navigateTo("DELETE_USER_ADMIN");
                }
            }
        });

        actionsPanel.add(editIcon);
        actionsPanel.add(deleteIcon);
        row.add(actionsPanel, gbc);

        return row;
    }

    private ImageIcon loadIcon(String path, int width, int height) {
        try {
            ImageIcon icon = null;

            java.net.URL imgURL = getClass().getClassLoader().getResource(path);
            icon = new ImageIcon(imgURL);
    
            // Vérification si l'image a bien été chargée
            if (icon.getImageLoadStatus() != MediaTracker.COMPLETE) {
                System.err.println("Erreur : Image non trouvée ou corrompue -> " + path);
                return null;
            }
    
            // Redimensionnement
            Image img = icon.getImage();
            Image newImg = img.getScaledInstance(width, height, Image.SCALE_SMOOTH);
            return new ImageIcon(newImg);
    
        } catch (Exception e) {
            System.err.println("Exception lors du chargement de l'image : " + path);
            e.printStackTrace();
            return null;
        }
    }
}