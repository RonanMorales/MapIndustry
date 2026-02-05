import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.awt.event.*;
import java.util.List;
import java.util.function.Consumer;

import DATA.Ville;
import JOB.RechercheVille;

public class AutoCompleteTextField extends JTextField {

    // Attributs
    private final JPopupMenu suggestionPopup;
    private final JList<String> suggestionsList;
    private final String placeholder;
    private final Consumer<String> onSelectionAction;

    // Constructeur
    public AutoCompleteTextField(String placeholder, Consumer<String> onSelectionAction) {
        super(placeholder);
        this.placeholder = placeholder;
        this.onSelectionAction = onSelectionAction;

        // Configuration de l'UI
        this.setFont(new Font("Arial", Font.PLAIN, 14));
        this.setForeground(Color.GRAY);
        this.setBackground(AppStyle.BG_COLOR);
        this.setBorder(null);

        // Initialisation des composants
        this.suggestionPopup = new JPopupMenu();
        this.suggestionPopup.setFocusable(false);
        this.suggestionsList = new JList<>();
        this.suggestionPopup.add(new JScrollPane(suggestionsList));

        // Configuration des écouteurs
        setupPlaceholderBehavior();
        setupSelectionBehavior();
        setupAutoCompletionBehavior();
    }

    // Gestion du Placeholder
    private void setupPlaceholderBehavior() {
        this.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                if (getText().equals(placeholder)) {
                    setText("");
                    setForeground(Color.BLACK);
                }
            }

            @Override
            public void focusLost(FocusEvent e) {
                if (getText().isEmpty()) {
                    suggestionPopup.setVisible(false);
                    setForeground(Color.GRAY);
                    setText(placeholder);
                }
            }
        });
    }

    // Gestion de la sélection
    private void setupSelectionBehavior() {
        suggestionsList.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 1) {
                    String selectedCity = suggestionsList.getSelectedValue();
                    if (selectedCity != null) {
                        setText(selectedCity);
                        setForeground(Color.BLACK);
                        suggestionPopup.setVisible(false);

                        if (onSelectionAction != null) {
                            onSelectionAction.accept(selectedCity);
                        }
                    }
                }
            }
        });
    }

    // Logique d'auto-complétion et API
    private void setupAutoCompletionBehavior() {
        this.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { updateSuggestions(); }
            public void removeUpdate(DocumentEvent e) { updateSuggestions(); }
            public void changedUpdate(DocumentEvent e) { updateSuggestions(); }

            private void updateSuggestions() {
                String text = getText();

                if (text.trim().isEmpty() || text.equals(placeholder)) {
                    SwingUtilities.invokeLater(() -> suggestionPopup.setVisible(false));
                    return;
                }

                new Thread(() -> {
                    List<Ville> resultats = RechercheVille.rechercherVille(text);

                    SwingUtilities.invokeLater(() -> {
                        if (!isShowing() || !getText().equals(text)) return;

                        if (resultats != null && !resultats.isEmpty()) {
                            String[] nomsVilles = new String[resultats.size()];
                            for (int i = 0; i < resultats.size(); i++) {
                                String nom = resultats.get(i).getNom();
                                nomsVilles[i] = (nom != null) ? nom : "";
                            }

                            suggestionsList.setListData(nomsVilles);
                            suggestionPopup.setPopupSize(getWidth(), 100);
                            suggestionPopup.show(AutoCompleteTextField.this, 0, getHeight());
                            requestFocusInWindow();
                        } else {
                            suggestionPopup.setVisible(false);
                        }
                    });
                }).start();
            }
        });
    }
}