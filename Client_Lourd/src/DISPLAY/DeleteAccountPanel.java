import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

import JOB.GestionCompte;

public class DeleteAccountPanel extends JPanel {

    // Attributs
    private CardLayout cardLayout;
    private JPanel mainContainer;
    private JCheckBox confirmBox;

    // Constructeur
    public DeleteAccountPanel(CardLayout cardLayout, JPanel mainContainer, NavigationListener navListener) {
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
        contentPanel.setBorder(new EmptyBorder(40, 20, 20, 20));

        // Titre
        JLabel titleLabel = new JLabel("Supprimer Mon Compte");
        titleLabel.setFont(AppStyle.FONT_TITLE);
        titleLabel.setForeground(AppStyle.TITLE_COLOR);
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Checkbox de confirmation
        confirmBox = new JCheckBox(" Confirmer la Suppression");
        AppStyle.styleCheckbox(confirmBox);

        // Bouton de suppression
        JButton deleteBtn = new JButton("Supprimer mon Compte");
        AppStyle.styleOrangeButton(deleteBtn, new Dimension(350, 55));
        deleteBtn.addActionListener(e -> performDelete());

        // Lien d'annulation
        JLabel cancelLink = AppStyle.createLink("<html>←<br>Annuler</html>");
        cancelLink.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                cardLayout.show(mainContainer, "EDIT_ACCOUNT");
            }
        });

        // Assemblage du contenu
        contentPanel.add(titleLabel);
        contentPanel.add(Box.createRigidArea(new Dimension(0, 40)));
        contentPanel.add(confirmBox);
        contentPanel.add(Box.createRigidArea(new Dimension(0, 30)));
        contentPanel.add(deleteBtn);
        contentPanel.add(Box.createRigidArea(new Dimension(0, 20)));
        contentPanel.add(cancelLink);

        centerWrapper.add(contentPanel);
        return centerWrapper;
    }

    // Méthodes de logique métier
    private void performDelete() {
        if (confirmBox.isSelected()) {
            GestionCompte.suppressionCompte();
            JOptionPane.showMessageDialog(this, "Compte supprimé avec succès.");
            cardLayout.show(mainContainer, "LOGIN");
        } else {
            JOptionPane.showMessageDialog(this, "Veuillez cocher la case pour confirmer.", "Attention", JOptionPane.WARNING_MESSAGE);
        }
    }
}