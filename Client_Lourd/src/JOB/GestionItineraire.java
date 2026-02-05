    
package JOB;

import java.util.ArrayList;
import java.util.List;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import java.lang.reflect.Type;

import DATA.Itineraire;
import DATA.Route;
import DATA.Ville;

public class GestionItineraire {
    
    // Classe temporaire pour désérialiser la réponse
    private class ItineraireReturn {
        List<Ville> cities;
        List<Integer> routes_id;
    }

    // Surcharge pour utiliser le critère par défaut
    public static List<Route> genererItineraire(Ville v_depart, Ville v_arrivee) {
        return genererItineraire( v_depart, v_arrivee, "distance");
    }

    public static List<Route> genererItineraire(Ville v_depart, Ville v_arrivee, String criteria) {
        // Sérialisation JSON -> {"from": 1, "to": 2, "criteria": "distance"}
        String jsonInput = "{\"from\": " + v_depart.getId() + ", \"to\": " + v_arrivee.getId() + ", \"criteria\": \"" + criteria + "\"}";

        // Appel API
        String jsonReturn = ConnectionUtils.connectionAPI(HtmlMethod.POST, "/newItinerary", jsonInput);
        System.out.println("newItinerary JsonOutput : " + jsonReturn);

        Gson gson = new Gson();
        ConnectionReturn connectionReturn = gson.fromJson(jsonReturn, ConnectionReturn.class);

        List<Route> routes = new ArrayList<>();

        if (connectionReturn != null && connectionReturn.status == 200) {
            // Désérialisation JSON
            ItineraireReturn itineraireReturn = gson.fromJson(connectionReturn.jsonOutput, ItineraireReturn.class);
            
            if (itineraireReturn != null && itineraireReturn.cities != null && itineraireReturn.routes_id != null) {
                // On boucle sur les routes_id pour créer les objets Route
                for (int i = 0; i < itineraireReturn.routes_id.size(); i++) {
                    Integer routeId = itineraireReturn.routes_id.get(i);
                    
                    Route r = new Route(routeId, 0f, 0f, 0f);

                    if (i < itineraireReturn.cities.size() - 1) {
                        r.setVilleDepart(itineraireReturn.cities.get(i));
                        r.setVilleArrivee(itineraireReturn.cities.get(i + 1));
                    }
                    
                    routes.add(r);
                }
            }
            System.out.println("Itinéraire généré avec " + routes.size() + " routes.");
        } else {
            // Gestion d'erreur
            if (connectionReturn != null && connectionReturn.jsonOutput != null) {
                Response response = gson.fromJson(connectionReturn.jsonOutput, Response.class);
                System.err.println("Erreur API : " + response.message);
            }
        }
        return routes;
    }

    public static Boolean ajouterFavoris(Itineraire i, String nom) {

        // Création de la liste de routes
        List<Integer> routeIds = new ArrayList<>();
        for(Route r : i.getRoutes()) { 
            routeIds.add(r.getId()); 
        }

        Gson gson = new Gson();
        // Sérialisation de la liste d'IDs -> {"itinerary": [1,2,4], "name": "blabla"}
        String jsonRouteIds = gson.toJson(routeIds); 

        // Construction du JSON final
        String jsonInput = "{\"itinerary\": " + jsonRouteIds + ", \"name\": \"" + nom + "\"}";

        // Appel API
        String jsonReturn = ConnectionUtils.connectionAPI(HtmlMethod.POST, "/saveFav", jsonInput);
        System.out.println("saveFav JsonOutput : " + jsonReturn);

        // Désérialisation
        ConnectionReturn connectionReturn = gson.fromJson(jsonReturn, ConnectionReturn.class);
        Response response = gson.fromJson(connectionReturn.jsonOutput, Response.class);

        if (response.ok) {
            System.out.println("Itinéraire sauvegardé avec succès.");
        } else {
            System.err.println("Erreur sauvegarde : " + response.message);
        }

        return response.ok;
    }

    public static Boolean supprimerFavoris(Itineraire i) {
        String jsonInput = "{\"itineraryId\": " + i.getId() + "}";

        String jsonReturn = ConnectionUtils.connectionAPI(HtmlMethod.DELETE, "/deleteFav", jsonInput);
        System.out.println("deleteFav JsonOutput : " + jsonReturn);

        // Désérialisation
        Gson gson = new Gson();
        ConnectionReturn connectionReturn = gson.fromJson(jsonReturn, ConnectionReturn.class);
        Response response = gson.fromJson(connectionReturn.jsonOutput, Response.class);

        if (response.ok) {
            System.out.println("Itinéraire supprimé.");
        } else {
            System.err.println("Erreur suppression : " + response.message);
        }
        return response.ok;
    }

    public static List<Itineraire> recupererFavoris() {
        // Sérialisation JSON -> Pas de paramètres
        String jsonInput = "";

        // Appel API
        String jsonReturn = ConnectionUtils.connectionAPI(HtmlMethod.GET, "/listFav", jsonInput);
        // Affiche la réponse du serveur
        System.out.println("listFav JsonOutput : " + jsonReturn);

        // Désérialisation JSON
        Gson gson = new Gson();
        ConnectionReturn connectionReturn = gson.fromJson(jsonReturn, ConnectionReturn.class);

        List<Itineraire> itineraires = new ArrayList<>();

        if (connectionReturn != null && connectionReturn.status == 200) {
            System.out.println("Liste des favoris récupérée");

            Type listType = new TypeToken<List<Itineraire>>(){}.getType();
            List<Itineraire> result = gson.fromJson(connectionReturn.jsonOutput, listType);
            
            if (result != null) {
                itineraires = result;
            }

        } else {
            // Gestion d'erreur
            if (connectionReturn != null && connectionReturn.jsonOutput != null) {
                Response response = gson.fromJson(connectionReturn.jsonOutput, Response.class);
                System.err.println("Erreur API : " + response.message);
            } else {
                System.err.println("Erreur inconnue lors de la récupération des favoris.");
            }
        }
        return itineraires;
    }
}