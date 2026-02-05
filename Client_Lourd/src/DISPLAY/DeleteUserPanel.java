import javax.swing.*;
import java.awt.*;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

import DATA.Session;
import JOB.GestionCompte;
import JOB.Response;

public class DeleteUserPanel extends JPanel {

    // Attributs
    private JLabel titleLabel;
    private JCheckBox confirmCheck;
    private JButton deleteBtn;
    private NavigationListener navListener;

    // Constructeur
    public DeleteUserPanel(CardLayout cardLayout, JPanel mainContainer, NavigationListener navListener) {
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
                updateUserInfo();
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
        titleLabel = new JLabel("Supprimer Le Compte de ...", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 28));
        titleLabel.setForeground(AppStyle.TITLE_COLOR);

        gbc.gridy = 0;
        gbc.insets = new Insets(0, 0, 40, 0);
        centerPanel.add(titleLabel, gbc);

        // Checkbox de confirmation
        confirmCheck = new JCheckBox("Confirmer la Suppression");
        AppStyle.styleCheckbox(confirmCheck);
        confirmCheck.setFont(new Font("Arial", Font.PLAIN, 18));
        confirmCheck.setForeground(Color.DARK_GRAY);

        gbc.gridy = 1;
        gbc.insets = new Insets(0, 0, 20, 0);
        centerPanel.add(confirmCheck, gbc);

        // Bouton de suppression
        deleteBtn = new JButton("Supprimer le Compte");
        AppStyle.styleOrangeButton(deleteBtn, new Dimension(300, 50));
        deleteBtn.addActionListener(e -> performDelete());

        gbc.gridy = 2;
        gbc.insets = new Insets(0, 0, 15, 0);
        centerPanel.add(deleteBtn, gbc);

        // Lien d'annulation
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

        gbc.gridy = 3;
        centerPanel.add(cancelLink, gbc);

        return centerPanel;
    }

    // Méthodes de logique métier
    private void updateUserInfo() {
        confirmCheck.setSelected(false);

        if (Session.userToDelete != null) {
            String login = Session.userToDelete.getLogin();
            titleLabel.setText("<html><center>Supprimer Le Compte<br>de " + login + "</center></html>");
        } else {
            titleLabel.setText("Aucun compte sélectionné");
        }
    }

    private void performDelete() {
        if (!confirmCheck.isSelected()) {
            JOptionPane.showMessageDialog(this, "Veuillez cocher la case pour confirmer.", "Validation requise", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (Session.userToDelete == null) {
            JOptionPane.showMessageDialog(this, "Erreur interne : Aucun utilisateur sélectionné.", "Erreur", JOptionPane.ERROR_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
                "Supprimer " + Session.userToDelete.getLogin() + " ?",
                "Confirmation",
                JOptionPane.YES_NO_OPTION);

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        new Thread(() -> {
            try {
                Response response = GestionCompte.suppressionCompte(Session.userToDelete.getId());

                SwingUtilities.invokeLater(() -> {
                    if (response.isOk()) {
                        JOptionPane.showMessageDialog(this, "Compte supprimé avec succès.");
                        if (navListener != null) navListener.navigateTo("ADMIN_PANEL");
                    } else {
                        String msg = (response.getMessage() != null) ? response.getMessage() : "Erreur inconnue";
                        JOptionPane.showMessageDialog(this, "Erreur API : " + msg, "Erreur", JOptionPane.ERROR_MESSAGE);
                    }
                });
            } catch (Exception e) {
                e.printStackTrace();
            }
        }).start();
    }
}