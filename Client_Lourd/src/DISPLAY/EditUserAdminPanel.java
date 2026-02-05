import javax.swing.*;
import java.awt.*;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

import DATA.Session;
import JOB.GestionCompte;
import JOB.Response;

public class EditUserAdminPanel extends JPanel {

    // Attributs
    private JTextField loginField;
    private JTextField nomField;
    private JTextField mdpField;
    private JLabel titleLabel;
    private NavigationListener navListener;

    // Constructeur
    public EditUserAdminPanel(CardLayout cardLayout, JPanel mainContainer, NavigationListener navListener) {
        this.navListener = navListener;

        setLayout(new BorderLayout());
        setBackground(AppStyle.BG_COLOR);

        // Assemblage de l'interface
        add(new HeaderPanel(navListener), BorderLayout.NORTH);
        add(createCenterPanel(), BorderLayout.CENTER);
        add(new FooterPanel(), BorderLayout.SOUTH);

        // Gestionnaire d'événements
        this.addComponentListener(new ComponentAdapter() {
            @Override
            public void componentShown(ComponentEvent e) {
                fillForm();
            }
        });
    }

    // Méthodes de création d'interface
    private JPanel createCenterPanel() {
        JPanel centerPanel = new JPanel(new GridBagLayout());
        centerPanel.setBackground(AppStyle.BG_COLOR);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.insets = new Insets(10, 0, 10, 0);
        gbc.anchor = GridBagConstraints.CENTER;

        // Titre
        titleLabel = new JLabel("Modifier Le Compte", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 28));
        titleLabel.setForeground(AppStyle.TITLE_COLOR);

        gbc.gridy = 0;
        gbc.insets = new Insets(0, 0, 30, 0);
        centerPanel.add(titleLabel, gbc);

        Dimension fieldSize = new Dimension(350, 50);

        // Champ Login
        loginField = new JTextField();
        AppStyle.styleTextField(loginField, fieldSize);
        loginField.setBorder(BorderFactory.createTitledBorder(new AppStyle.RoundedBorder(AppStyle.TITLE_COLOR), "login"));

        gbc.gridy = 1;
        centerPanel.add(loginField, gbc);

        // Champ Nom
        nomField = new JTextField();
        AppStyle.styleTextField(nomField, fieldSize);
        nomField.setBorder(BorderFactory.createTitledBorder(new AppStyle.RoundedBorder(AppStyle.TITLE_COLOR), "nom"));

        gbc.gridy = 2;
        centerPanel.add(nomField, gbc);

        // Champ Mot de passe
        mdpField = new JTextField();
        AppStyle.styleTextField(mdpField, fieldSize);
        mdpField.setBorder(BorderFactory.createTitledBorder(new AppStyle.RoundedBorder(AppStyle.TITLE_COLOR), "mdp"));

        gbc.gridy = 3;
        gbc.insets = new Insets(0, 0, 30, 0);
        centerPanel.add(mdpField, gbc);

        // Bouton Enregistrer
        JButton saveBtn = new JButton("Enregistrer");
        AppStyle.styleOrangeButton(saveBtn, new Dimension(350, 55));
        saveBtn.addActionListener(e -> performUpdate());

        gbc.gridy = 4;
        gbc.insets = new Insets(0, 0, 15, 0);
        centerPanel.add(saveBtn, gbc);

        // Lien Annuler
        JLabel cancelLink = new JLabel("← Annuler");
        cancelLink.setFont(new Font("Arial", Font.PLAIN, 16));
        cancelLink.setForeground(AppStyle.TITLE_COLOR);
        cancelLink.setCursor(new Cursor(Cursor.HAND_CURSOR));

        cancelLink.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (navListener != null) navListener.navigateTo("ADMIN_PANEL");
            }
        });

        gbc.gridy = 5;
        centerPanel.add(cancelLink, gbc);

        return centerPanel;
    }

    // Méthodes de logique métier
    private void fillForm() {
        if (Session.userToEdit != null) {
            String login = Session.userToEdit.getLogin();
            titleLabel.setText("<html><center>Modifier Le Compte<br>de " + login + "</center></html>");

            loginField.setText(login);
            nomField.setText("");
            mdpField.setText("");
        }
    }

    private void performUpdate() {
        if (Session.userToEdit == null) return;

        String newLogin = loginField.getText();
        String newNom = nomField.getText();
        String newMdp = mdpField.getText();

        if (newLogin.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Le login ne peut pas être vide.");
            return;
        }

        new Thread(() -> {
            Response response = GestionCompte.modificationCompte(
                    Session.userToEdit.getId(),
                    newLogin,
                    newNom,
                    newMdp
            );

            SwingUtilities.invokeLater(() -> {
                if (response.isOk()) {
                    JOptionPane.showMessageDialog(this, "Compte modifié avec succès !");
                    if (navListener != null) navListener.navigateTo("ADMIN_PANEL");
                } else {
                    JOptionPane.showMessageDialog(this, "Erreur : " + response.getMessage());
                }
            });
        }).start();
    }
}