import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

import DATA.Compte;
import JOB.GestionCompte;

public class EditAccountPanel extends JPanel {

    // Attributs
    private CardLayout cardLayout;
    private JPanel mainContainer;
    private JTextField loginField;
    private JTextField nomField;
    private JPasswordField mdpField;

    // Constructeur
    public EditAccountPanel(CardLayout cardLayout, JPanel mainContainer, NavigationListener navListener) {
        this.cardLayout = cardLayout;
        this.mainContainer = mainContainer;

        setLayout(new BorderLayout());
        setBackground(AppStyle.BG_COLOR);

        // Assemblage de l'interface
        add(new HeaderPanel(navListener), BorderLayout.NORTH);
        add(createCenterPanel(), BorderLayout.CENTER);
        add(new FooterPanel(), BorderLayout.SOUTH);
    }

    // Méthodes de création d'interface
    private JPanel createCenterPanel() {
        JPanel centerWrapper = new JPanel(new GridBagLayout());
        centerWrapper.setBackground(AppStyle.BG_COLOR);

        JPanel contentPanel = new JPanel();
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
        contentPanel.setBackground(AppStyle.BG_COLOR);
        contentPanel.setBorder(new EmptyBorder(20, 20, 20, 20));
        contentPanel.setPreferredSize(new Dimension(400, 550));

        // Titre
        JLabel titleLabel = new JLabel("Modifier Mon Compte");
        titleLabel.setFont(AppStyle.FONT_TITLE);
        titleLabel.setForeground(AppStyle.TITLE_COLOR);
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Champs de saisie
        Dimension fieldSize = new Dimension(350, 55);

        loginField = new JTextField("Login");
        AppStyle.styleTextField(loginField, fieldSize);

        nomField = new JTextField("Nom");
        AppStyle.styleTextField(nomField, fieldSize);

        mdpField = new JPasswordField("");
        AppStyle.styleTextField(mdpField, fieldSize); // JPasswordField hérite de JTextField, le style s'applique

        // Bouton Enregistrer
        JButton saveBtn = new JButton("Enregistrer");
        AppStyle.styleOrangeButton(saveBtn, fieldSize);
        saveBtn.addActionListener(e -> performSave());

        // Bas de page (Annuler / Supprimer)
        JPanel bottomContainer = createBottomActionsPanel();

        // Assemblage du contenu
        contentPanel.add(titleLabel);
        contentPanel.add(Box.createRigidArea(new Dimension(0, 40)));
        contentPanel.add(loginField);
        contentPanel.add(Box.createRigidArea(new Dimension(0, 20)));
        contentPanel.add(nomField);
        contentPanel.add(Box.createRigidArea(new Dimension(0, 20)));
        contentPanel.add(mdpField);
        contentPanel.add(Box.createRigidArea(new Dimension(0, 40)));
        contentPanel.add(saveBtn);
        contentPanel.add(Box.createRigidArea(new Dimension(0, 30)));
        contentPanel.add(bottomContainer);

        centerWrapper.add(contentPanel);
        return centerWrapper;
    }

    private JPanel createBottomActionsPanel() {
        JPanel bottomContainer = new JPanel(new BorderLayout());
        bottomContainer.setBackground(AppStyle.BG_COLOR);
        bottomContainer.setMaximumSize(new Dimension(350, 60));

        // Lien Annuler
        JLabel cancelLink = new JLabel("<html>←<br>Annuler</html>");
        cancelLink.setFont(AppStyle.FONT_LINK);
        cancelLink.setForeground(AppStyle.TITLE_COLOR);
        cancelLink.setCursor(new Cursor(Cursor.HAND_CURSOR));
        cancelLink.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                cardLayout.show(mainContainer, "MAIN_APP");
            }
        });

        // Bouton Supprimer (Style spécifique Teal)
        JButton deleteBtn = new JButton("<html><center>Supprimer mon<br>Compte</center></html>");
        deleteBtn.setFont(new Font("Arial", Font.PLAIN, 16));
        deleteBtn.setForeground(AppStyle.TITLE_COLOR);
        deleteBtn.setBackground(AppStyle.TEAL_BTN);
        deleteBtn.setFocusPainted(false);
        deleteBtn.setBorder(BorderFactory.createCompoundBorder(
                new AppStyle.RoundedBorder(AppStyle.TITLE_COLOR),
                new EmptyBorder(5, 15, 5, 15)));
        deleteBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        deleteBtn.setPreferredSize(new Dimension(180, 55));
        deleteBtn.addActionListener(e -> cardLayout.show(mainContainer, "DELETE_ACCOUNT"));

        bottomContainer.add(cancelLink, BorderLayout.WEST);
        bottomContainer.add(deleteBtn, BorderLayout.EAST);

        return bottomContainer;
    }

    // Méthodes de logique métier
    private void performSave() {
        String loginText = loginField.getText();
        String nameText = nomField.getText();
        String passwordText = new String(mdpField.getPassword());

        boolean noLogin = loginText.trim().isEmpty();
        boolean noName = nameText.trim().isEmpty();
        boolean noPass = passwordText.trim().isEmpty();

        if (!noLogin && !noName && !noPass) {
            GestionCompte.modificationCompte(loginText, nameText, passwordText);
        } else {
            if (noPass) {
                System.out.println("Mot de passe Obligatoire !");
            } else if (noLogin && noName && noPass) {
                // Tous les champs vides, aucune action
            } else if (noLogin && noName) {
                GestionCompte.modificationCompte(Compte.login, Compte.nom, passwordText);
            } else if (noLogin && noPass) {
                GestionCompte.modificationCompte(Compte.login, nameText, Compte.motdepasse);
            } else if (noName && noPass) {
                GestionCompte.modificationCompte(loginText, Compte.nom, Compte.motdepasse);
            } else if (noLogin) {
                GestionCompte.modificationCompte(Compte.login, nameText, passwordText);
            } else if (noName) {
                GestionCompte.modificationCompte(loginText, Compte.nom, passwordText);
            }
        }
    }
}