import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

import DATA.Session;
import JOB.GestionCompte;

public class LoginPanel extends JPanel {

    private CardLayout cardLayout;
    private JPanel mainContainer;
    private JTextField loginField;
    private JPasswordField mdpField;

    public LoginPanel(CardLayout cardLayout, JPanel mainContainer) {
        this.cardLayout = cardLayout;
        this.mainContainer = mainContainer;

        setLayout(new GridBagLayout()); 
        setBackground(AppStyle.BG_COLOR);

        add(createContentPanel());
    }

    private JPanel createContentPanel() {
        JPanel contentPanel = new JPanel();
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
        contentPanel.setBackground(AppStyle.BG_COLOR);
        contentPanel.setBorder(new EmptyBorder(20, 20, 20, 20));

        // Titre
        JLabel titleLabel = new JLabel("Connectez-Vous à Maps Industry");
        titleLabel.setFont(AppStyle.FONT_SUBTITLE);
        titleLabel.setForeground(AppStyle.TITLE_COLOR);
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Champs
        Dimension fieldSize = new Dimension(350, 50);
        
        loginField = new JTextField();
        AppStyle.styleTextField(loginField, fieldSize); 

        mdpField = new JPasswordField();
        AppStyle.styleTextField(mdpField, fieldSize); 

        // Bouton
        JButton connectBtn = new JButton("Se Connecter");
        AppStyle.styleOrangeButton(connectBtn, fieldSize);
        connectBtn.addActionListener(e -> performLogin());

        // Lien
        JLabel createAccountLabel = AppStyle.createLink("<html><u>Créer un<br>Compte</u></html>"); 
        createAccountLabel.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                cardLayout.show(mainContainer, "SIGNUP");
            }
        });

        // Assemblage
        contentPanel.add(titleLabel);
        contentPanel.add(Box.createRigidArea(new Dimension(0, 30)));
        contentPanel.add(loginField);
        contentPanel.add(Box.createRigidArea(new Dimension(0, 20)));
        contentPanel.add(mdpField);
        contentPanel.add(Box.createRigidArea(new Dimension(0, 30)));
        contentPanel.add(connectBtn);
        contentPanel.add(Box.createRigidArea(new Dimension(0, 20)));
        contentPanel.add(createAccountLabel);

        return contentPanel;
    }

    private void performLogin() {
        String loginText = loginField.getText();
        String passwordText = new String(mdpField.getPassword());

        Session.token = GestionCompte.authentification(loginText, passwordText);

        if (Session.token != null) {
            System.out.println("Connexion réussie.");
            cardLayout.show(mainContainer, "MAIN_APP");
        } else {
            JOptionPane.showMessageDialog(this, "Email ou mot de passe incorrect");
        }
    }
}