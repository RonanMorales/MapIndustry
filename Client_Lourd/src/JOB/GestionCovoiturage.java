package JOB;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import java.lang.reflect.Type;
import java.util.List;

import DATA.Ville;

public class GestionCovoiturage {

    // ... (votre méthode calculerPointDeRencontre reste ici) ...
    public static Double[] calculerPointDeRencontre(Ville v1, Ville v2) {
        // ... (code inchangé) ...
        // Pour rappel, assurez-vous de garder le code de calculerPointDeRencontre
        // que je vous ai donné précédemment ici.
        // Je ne le remets pas pour raccourcir, mais il est nécessaire.
        
        // Code résumé pour la compilation de cet exemple :
        Gson gson = new Gson();
        String jsonInput = "{\"city_1\":" + gson.toJson(v1) + ", \"city_2\":" + gson.toJson(v2) + "}";
        String jsonReturn = ConnectionUtils.connectionAPI(HtmlMethod.POST, "/meetingPoint", jsonInput);
        
        Double[] pointDeRencontre = new Double[]{0.0, 0.0};
        
        try {
            ConnectionReturn connectionReturn = gson.fromJson(jsonReturn, ConnectionReturn.class);
            if (connectionReturn != null && connectionReturn.status == 200) {
                 MeetingPointReturn response = gson.fromJson(connectionReturn.jsonOutput, MeetingPointReturn.class);
                 if (response != null && response.ok) {
                    pointDeRencontre[0] = response.latitude;
                    pointDeRencontre[1] = response.longitude;
                 }
            }
        } catch (Exception e) { e.printStackTrace(); }
        return pointDeRencontre;
    }

    // --- AJOUT : Méthode pour récupérer une Ville depuis son Nom ---
    public static Ville rechercherVilleParNom(String recherche) {
        if (recherche == null || recherche.isEmpty()) return null;

        Gson gson = new Gson();
        // On prépare le JSON pour la route /research
        String jsonInput = "{\"research\": \"" + recherche + "\", \"nb_results\": 1}";

        // Appel API (la route /research renvoie une liste de villes)
        String jsonReturn = ConnectionUtils.connectionAPI(HtmlMethod.POST, "/research", jsonInput);

        try {
            // La route /research renvoie directement un tableau JSON : [ {id:1, nom:"Paris"...}, ... ]
            // Note: Vérifiez si votre ConnectionUtils renvoie l'enveloppe ConnectionReturn ou le tableau brut pour cette route.
            // Si c'est comme les autres routes, c'est probablement via ConnectionReturn, mais 
            // le server.js montre "res.status(200).json(city_array)".
            
            // On tente de parser direct (si ConnectionUtils renvoie le body pur)
            // OU via l'enveloppe ConnectionReturn si votre méthode connectionAPI l'encapsule.
            
            // Cas standard de votre projet (via ConnectionReturn) :
             ConnectionReturn cr = gson.fromJson(jsonReturn, ConnectionReturn.class);
             if (cr != null && cr.status == 200) {
                 Type listType = new TypeToken<List<Ville>>() {}.getType();
                 List<Ville> villes = gson.fromJson(cr.jsonOutput, listType);
                 
                 if (villes != null && !villes.isEmpty()) {
                     return villes.get(0); // On retourne la première ville trouvée
                 }
             }

        } catch (Exception e) {
            System.err.println("Erreur recherche ville : " + e.getMessage());
        }
        return null;
    }

    public static class MeetingPointReturn {
        boolean ok;
        Double latitude;
        Double longitude;
    }
}