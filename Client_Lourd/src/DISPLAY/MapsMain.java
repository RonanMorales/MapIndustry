import java.awt.*;
import javax.swing.*;

public class MapsMain extends JFrame {

    private CardLayout cardLayout;
    private JPanel mainContainer;

    public MapsMain() {
        setTitle("Maps Industry");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1000, 700);
        setLocationRelativeTo(null);

        cardLayout = new CardLayout();
        mainContainer = new JPanel(cardLayout);

        NavigationListener navListener = new NavigationListener() {
            @Override
            public void navigateTo(String viewName) {
                cardLayout.show(mainContainer, viewName);
            }
        };

        // --- INSTANCIATION DES PAGES ---
        LoginPanel loginPanel = new LoginPanel(cardLayout, mainContainer);
        SignUpPanel signUpPanel = new SignUpPanel(cardLayout, mainContainer);
        MainAppPanel mainAppPanel = new MainAppPanel(navListener);
        EditAccountPanel editAccountPanel = new EditAccountPanel(cardLayout, mainContainer, navListener);
        DeleteAccountPanel deleteAccountPanel = new DeleteAccountPanel(cardLayout, mainContainer, navListener);
        SearchItineraryPanel searchItineraryPanel = new SearchItineraryPanel(cardLayout, mainContainer, navListener);
        MyItinerariesPanel myItinerariesPanel = new MyItinerariesPanel(cardLayout, mainContainer, navListener);
        ItineraryDetailsPanel itineraryDetailsPanel = new ItineraryDetailsPanel(cardLayout, mainContainer, navListener);
        AddItineraryToFavoritesPanel addFavoritePanel = new AddItineraryToFavoritesPanel(cardLayout, mainContainer, navListener);
        PoiItineraryPanel poiItineraryPanel = new PoiItineraryPanel(cardLayout, mainContainer, navListener);
        CityInfoPanel cityInfoPanel = new CityInfoPanel(cardLayout, mainContainer, navListener);
        PoiInfoPanel poiInfoPanel = new PoiInfoPanel(cardLayout, mainContainer, navListener);
        AccountManagementPanel adminPanel = new AccountManagementPanel(cardLayout, mainContainer, navListener);
        DeleteUserPanel deleteUserAdminPanel = new DeleteUserPanel(cardLayout, mainContainer, navListener);
        EditUserAdminPanel editUserAdminPanel = new EditUserAdminPanel(cardLayout, mainContainer, navListener);


        // --- ENREGISTREMENT ---
        mainContainer.add(loginPanel, "LOGIN");
        mainContainer.add(signUpPanel, "SIGNUP");
        mainContainer.add(mainAppPanel, "MAIN_APP");
        mainContainer.add(editAccountPanel, "EDIT_ACCOUNT");
        mainContainer.add(deleteAccountPanel, "DELETE_ACCOUNT");
        mainContainer.add(searchItineraryPanel, "SEARCH_ITINERARY");
        mainContainer.add(myItinerariesPanel, "MY_ITINERARIES");
        mainContainer.add(itineraryDetailsPanel, "ITINERARY_DETAILS");
        mainContainer.add(addFavoritePanel, "ADD_FAVORITE");
        mainContainer.add(poiItineraryPanel, "POI_LIST");
        mainContainer.add(cityInfoPanel, "CITY_INFO");
        mainContainer.add(poiInfoPanel, "POI_INFO");
        mainContainer.add(editUserAdminPanel, "EDIT_USER_ADMIN");
        
        // ADMIN ROUTES
        mainContainer.add(adminPanel, "ADMIN_PANEL");
        
        // --- AJOUT : Enregistrement de la route ---
        mainContainer.add(deleteUserAdminPanel, "DELETE_USER_ADMIN");

        cardLayout.show(mainContainer, "LOGIN");

        add(mainContainer);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new MapsMain().setVisible(true);
        });
    }
}