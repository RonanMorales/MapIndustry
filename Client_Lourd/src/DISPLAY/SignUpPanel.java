import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

import DATA.Session;
import JOB.GestionCompte;

public class SignUpPanel extends JPanel {

    private CardLayout cardLayout;
    private JPanel mainContainer;

    private JTextField loginField;
    private JPasswordField mdpField;

    public SignUpPanel(CardLayout cardLayout, JPanel mainContainer) {
        this.cardLayout = cardLayout;
        this.mainContainer = mainContainer;

        setLayout(new GridBagLayout());
        setBackground(AppStyle.BG_COLOR);

        add(createContentPanel());
    }

    // Panel central
    private JPanel createContentPanel() {
        JPanel contentPanel = new JPanel();
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
        contentPanel.setBackground(AppStyle.BG_COLOR);
        contentPanel.setBorder(new EmptyBorder(20, 20, 20, 20));

        // Titre
        JLabel titleLabel = new JLabel("Inscrivez-Vous à Maps Industry");
        titleLabel.setFont(AppStyle.FONT_SUBTITLE);
        titleLabel.setForeground(AppStyle.TITLE_COLOR);
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Champs
        Dimension fieldSize = new Dimension(350, 50);
        
        loginField = new JTextField(); 
        AppStyle.styleTextField(loginField, fieldSize);

        mdpField = new JPasswordField();
        AppStyle.styleTextField(mdpField, fieldSize);

        // Boutons
        JButton signupBtn = new JButton("S’inscrire");
        AppStyle.styleOrangeButton(signupBtn, fieldSize);
        signupBtn.addActionListener(e -> performSignUp());

        // Liens
        JLabel loginLink = AppStyle.createLink("<html><u>Se<br>Connecter</u></html>");
        loginLink.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                cardLayout.show(mainContainer, "LOGIN");
            }
        });

        // Assemblage
        contentPanel.add(titleLabel);
        contentPanel.add(Box.createRigidArea(new Dimension(0, 30)));
        contentPanel.add(loginField);
        contentPanel.add(Box.createRigidArea(new Dimension(0, 20)));
        contentPanel.add(mdpField);
        contentPanel.add(Box.createRigidArea(new Dimension(0, 30)));
        contentPanel.add(signupBtn);
        contentPanel.add(Box.createRigidArea(new Dimension(0, 20)));
        contentPanel.add(loginLink);

        return contentPanel;
    }

    // Logique du bouton créer
    private void performSignUp() {
        String loginText = loginField.getText();
        String passwordText = new String(mdpField.getPassword());

        GestionCompte.creationCompte(loginText, passwordText);

        if (Session.token != null) {
            System.out.println("Connexion réussie.");
            cardLayout.show(mainContainer, "MAIN_APP");
        } else {
            System.out.println("Échec de l'authentification.");
            JOptionPane.showMessageDialog(this, "Erreur lors de l'inscription ou de la connexion.");
        }
    }
}