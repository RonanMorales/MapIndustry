package JOB;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import DATA.Compte;
import DATA.Itineraire;
import DATA.Noter;
import DATA.POI;
import DATA.Ville;
import JOB.GestionCompte.ProfileResponse;
import DATA.Route;

public class GestionPOI {
    
    public static List<POI> recupererPOI(Ville v) {
        List<POI> poi_s = new ArrayList<>();

        if (v == null) return poi_s;

        String routeAvecParam = "/pointsOfInterest?city_id=" + v.getId();
        String jsonReturn = ConnectionUtils.connectionAPI(HtmlMethod.GET, routeAvecParam, "");
        // --- AJOUTEZ CETTE LIGNE ---
        System.out.println("JSON REÇU POUR LA VILLE : " + jsonReturn); 
    
        Gson gson = new Gson();
        ConnectionReturn connectionReturn = gson.fromJson(jsonReturn, ConnectionReturn.class);
    
        if (connectionReturn != null && connectionReturn.status == 200) {
            Type listType = new TypeToken<List<POI>>(){}.getType();
            List<POI> result = gson.fromJson(connectionReturn.jsonOutput, listType);
            if (result != null) poi_s = result;
        } 
        return poi_s;
    }

    /**
     * Récupère tous les POI d'un Itinéraire.
     * Gère le cas "ROUTES" (Recherche) et le cas "VILLES" (Favoris).
     */
    public static List<POI> recupererPOI(Itineraire i) {
        List<POI> allPois = new ArrayList<>();

        // 1. Sécurité de base
        if (i == null) {
            System.err.println("Erreur : Itinéraire null.");
            return allPois;
        }

        // 2. CAS A : L'itinéraire possède des ROUTES (Cas "Recherche d'itinéraire")
        if (i.getRoutes() != null && !i.getRoutes().isEmpty()) {
            System.out.println("Récupération des POI via les ROUTES...");
            
            // Ville de départ
            Route premiereRoute = i.getRoutes().get(0);
            if (premiereRoute != null && premiereRoute.getVilleDepart() != null) {
                allPois.addAll(recupererPOI(premiereRoute.getVilleDepart()));
            }

            // Villes d'arrivée
            for (Route route : i.getRoutes()) {
                if (route != null && route.getVilleArrivee() != null) {
                    allPois.addAll(recupererPOI(route.getVilleArrivee()));
                }
            }
        } 
        // 3. CAS B : L'itinéraire possède des VILLES (Cas "Favoris" venant du JSON)
        else if (i.getVilles() != null && !i.getVilles().isEmpty()) {
            System.out.println("Récupération des POI via les VILLES (Favoris)...");
            
            for (Ville v : i.getVilles()) {
                allPois.addAll(recupererPOI(v));
            }
        } 
        // 4. CAS C : Rien du tout
        else {
            System.err.println("Attention : Tentative de récupération de POI sur un itinéraire vide (ni routes, ni villes).");
        }

        System.out.println("Total POI récupérés : " + allPois.size());
        return allPois;
    }

    // public List<POI> recupererPOI( Ville v) {
    //     // Sérialisation JSON -> {}
    //     String jsonInput = "{\"city_id\":\""+v.getId()+"\"}";

    //     // Appel API
    //     String jsonReturn = ConnectionUtils.connectionAPI(HtmlMethod.GET,"/pointsOfInterest", jsonInput);
    //     // Affiche la réponse du serveur
    //     System.out.println("pointsOfInterest JsonOutput : " + jsonReturn);

    //     // Désérialisation JSON -> -> [{poi_a},{poi_b}] ou {"ok": false, "message": "Id de la ville manquant"}
    //     Gson gson = new Gson();
    //     ConnectionReturn connectionReturn = gson.fromJson(jsonReturn, ConnectionReturn.class);

    //     List<POI> poi_s = null;
    //     if(connectionReturn.status == 200){
    //         System.out.println("Liste des POI correspondants récupérées");
    //         Type listType = new TypeToken<List<POI>>(){}.getType(); // obtenir un type de Liste de poi
    //         poi_s = gson.fromJson(connectionReturn.jsonOutput, listType);
    //     }else{
    //         Response response = gson.fromJson(connectionReturn.jsonOutput, Response.class);
    //         System.err.println(response.message);
    //     }
    //     return poi_s;
    // }

    
    // -> ajouter route récupérer toute les catégories -> pour les ajouté dynamiquement / ou parcourir tous les poi courants et récupérer leurs catégories avec la table appartenir
    // -> être open à l'ajout de filtre facilement, genre pas d'enum et de switch case dans la fonction
   /**
     * Filtre la liste des POI selon une catégorie (Thème) ou l'accessibilité.
     */
    public static List<POI> filtrerPOI(List<POI> source, FiltresPOI filtre) {
        if (source == null) return new ArrayList<>();
        
        // Si le filtre est "TOUT", on renvoie une copie de la liste complète
        if (filtre == FiltresPOI.TOUT) {
            return new ArrayList<>(source);
        }

        List<POI> resultats = new ArrayList<>();

        for (POI p : source) {
            if (estValide(p, filtre)) {
                resultats.add(p);
            }
        }
        return resultats;
    }

    private static boolean estValide(POI p, FiltresPOI filtre) {
        // Cas PMR : On vérifie le booléen
        if (filtre == FiltresPOI.ACCESSIBLE_PMR) {
            return p.isAccessiblePMR();
        }

        // Cas Thèmes : On regarde dans la liste des thèmes du POI
        List<String> themes = p.getThemes();
        if (themes == null || themes.isEmpty()) return false;

        // On convertit tout en chaîne unique pour faciliter la recherche (insensible à la casse)
        // Ex: themes = ["Musée", "Art"] -> "musée art"
        String themesStr = String.join(" ", themes).toLowerCase();

        return switch (filtre) {
            case CULTURE -> themesStr.contains("musée") || themesStr.contains("culture") || themesStr.contains("histoire") || themesStr.contains("art");
            case NATURE -> themesStr.contains("parc") || themesStr.contains("jardin") || themesStr.contains("nature") || themesStr.contains("forêt");
            case RESTAURATION -> themesStr.contains("restaurant") || themesStr.contains("café") || themesStr.contains("bar") || themesStr.contains("food");
            default -> true;
        };
    }

    // Tri à bulles
    public static List<POI> trierPOI(List<POI> poi_s, TriesPoi trie, List<Noter> toutesLesNotes) {
        int n = poi_s.size();
        List<POI> liste = new ArrayList<>(poi_s);
    
        for (int i = 0; i < n - 1; i++) {
            for (int j = 0; j < n - i - 1; j++) {
                double note1 = calculerMoyenne(liste.get(j), toutesLesNotes);
                double note2 = calculerMoyenne(liste.get(j + 1), toutesLesNotes);
                boolean inversionRequise = false;
                if (trie == TriesPoi.NOTE_CROISSANTE && note1 > note2) {
                    inversionRequise = true;
                } else if (trie == TriesPoi.NOTE_DECROISSANTE && note1 < note2) {
                    inversionRequise = true;
                }
                if (inversionRequise) {
                    // Swap
                    POI temp = liste.get(j);
                    liste.set(j, liste.get(j + 1));
                    liste.set(j + 1, temp);
                }
            }
        }
        return liste;
    }

    private static double calculerMoyenne(POI poi, List<Noter> notes) {
    return notes.stream()
            .filter(n -> n.getIdPoi().equals(poi.getId()))
            .mapToInt(Noter::getNote)
            .average()
            .orElse(0.0); // Retourne 0 si aucune note n'est trouvée
    }

    public static Response noterPOI( POI poi, Integer note) {
        // Sérialisation JSON -> {"rating": "4.0","idPoi": "1000"}
        String jsonInput = "{\"rating\": \"" + note + "\", \"idPOI\": \"" + poi.getId() + "\"}";

        // Appel API
        String jsonReturn = ConnectionUtils.connectionAPI(HtmlMethod.POST,"/ratePOI", jsonInput);
        // Affiche la réponse du serveur
        System.out.println("Register JsonOutput : " + jsonReturn);

        // Désérialisation JSON
        // {"ok": true} ou {"message": "L'ID du POI est invalide", "ok": false}
        Gson gson = new Gson();
        ConnectionReturn connectionReturn = gson.fromJson(jsonReturn, ConnectionReturn.class);
        Response response = gson.fromJson(connectionReturn.jsonOutput, Response.class);
        
        if(response.ok){
            System.out.println("Note ajouté");
        }else{
            System.err.println(response.message);
        }
        return response;
    }
}
