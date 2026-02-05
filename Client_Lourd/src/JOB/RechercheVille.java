package JOB;
import java.lang.reflect.Type;
import java.util.List;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import DATA.Ville;

public class RechercheVille {
    
    public static List<Ville> rechercherVille(String research) {
        // Sérialisation JSON -> {}
        String jsonInput = "{\"research\":\""+research+"\"}";

        // Appel API
        String jsonReturn = ConnectionUtils.connectionAPI(HtmlMethod.POST,"/research", jsonInput);
        // Affiche la réponse du serveur
        System.out.println("Research JsonOutput : " + jsonReturn);

        // Désérialisation JSON -> [{ville_a},{ville_b}]
        Gson gson = new Gson();
        ConnectionReturn connectionReturn = gson.fromJson(jsonReturn, ConnectionReturn.class);

        List<Ville> villes = null;
        if(connectionReturn.status == 200){
            // System.out.println("Liste des villes correspondantes récupérées");
            Type listType = new TypeToken<List<Ville>>(){}.getType(); // obtenir un type de Liste de ville
            villes = gson.fromJson(connectionReturn.jsonOutput, listType);
        }else{
            System.err.println("Erreur lors de la récupération des villes correspondantes");
        }
        return villes;
    }
}
