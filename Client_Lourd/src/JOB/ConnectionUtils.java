package JOB;

import java.io.*;
import java.net.*;
import java.util.Properties;

import com.google.gson.Gson;

import DATA.Session;

public class ConnectionUtils {

    public static String getUrlAPI(){
        // Properties properties = new Properties();
        // final String URL_API = null;
        // 
        // // récupératon url api
        // try (FileInputStream input = new FileInputStream(".env")) {
        //     properties.load(input);
        //     URL_API = properties.getProperty("URL_API");
        // } catch (IOException e) {
        //     System.err.println("Impossible de lire le fichier : " + e.getMessage());
        //     return;
        // }
        //return "http://10.129.19.18:3000";
        return "http://10.129.19.18:3000";
    }

    /**
     * Effectue une requête HTTP GET vers l'API et désérialise la réponse JSON
     * dans l'objet de la classe spécifiée.
     *
     * @param route La route API à appeler (ex: "/login")
     * @param jsonInput Json à envoyer à l'api
     * @return L'objet désérialisé de type T (targetClass) en cas de succès, ou
     * null en cas d'erreur.
     */
    public static String connectionAPIGet(String route, String jsonInput) {
        HttpURLConnection conn = null;
        String jsonReturn = null;

        try {
            // Ouverture de la connexion  
            URL url = new URL(ConnectionUtils.getUrlAPI() + route);
            conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET"); // Configurer la méthode HTTP
            conn.setRequestProperty("Accept", "application/json; charset=UTF-8"); // Ajout des headers
            
            if(Session.token != null){
                conn.setRequestProperty("Authorization", "Bearer " + Session.token); // transmission du tocke
            }

            // Envoi totalement la requête
            int status = conn.getResponseCode();

            // Choix du flux (Succès ou Erreur)
            InputStream stream = (status < 400) ? conn.getInputStream() : conn.getErrorStream();

            // Lecture de la réponse
            if (stream != null) {
                try (BufferedReader reader = new BufferedReader(new InputStreamReader(stream, "utf-8"))) {
                    StringBuilder response = new StringBuilder();
                    String line;
                    while ((line = reader.readLine()) != null) {
                        response.append(line.trim());
                    }

                    String jsonOutput = response.toString();
                    jsonReturn = "{\"status\":"+status+", \"jsonOutput\":"+jsonOutput+"}";
    
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
        // fermeture de la connection
        conn.disconnect();
        return jsonReturn;
    }

    /**
     * Effectue une requête HTTP GET vers l'API et désérialise la réponse JSON
     * dans l'objet de la classe spécifiée.
     *
     * @param method Méthode de la requete http : POST/PUT/PATCH/DELETE
     * @param route La route API à appeler (ex: "/login")
     * @param jsonInput Json à envoyer à l'api
     * @return Le Json renvoyé par l'API
    */
    public static String connectionAPI(HtmlMethod method, String route, String jsonInput) {
        if (method == HtmlMethod.GET) {
            return ConnectionUtils.connectionAPIGet(route, jsonInput);
        }

        HttpURLConnection conn = null;
        String jsonReturn = null;

        try {
            // Configurer la requète HTTP
            URL url = new URL(ConnectionUtils.getUrlAPI()  + route);
            conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod(method.toString());

            // Ajouter des headers
            conn.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
            conn.setRequestProperty("Accept", "application/json; charset=UTF-8");
            
            if(Session.token != null){
                conn.setRequestProperty("Authorization", "Bearer " + Session.token); // transmission du tocke
            }
            

            // Activer l'envoi de données
            conn.setDoOutput(true);

            // Envoyer le corps JSON
            byte[] input = jsonInput.getBytes("utf-8");
            System.out.println("Body envoyé : " + new String(input, "utf-8"));

            try (OutputStream os = conn.getOutputStream()) {
                os.write(input);
                os.flush(); // Force l'écriture immédiatement
            } catch (IOException e) {
                e.printStackTrace();
            }

            // Exécution de la requête et récupération du statut
            int status = conn.getResponseCode();

            // Choix du flux (Succès ou Erreur)
            InputStream stream = (status < 400) ? conn.getInputStream() : conn.getErrorStream();

            // Lecture de la réponse
            if (stream != null) {
                try (BufferedReader reader = new BufferedReader(new InputStreamReader(stream, "utf-8"))) {
                    StringBuilder response = new StringBuilder();
                    String line;
                    while ((line = reader.readLine()) != null) {
                        response.append(line.trim());
                    }

                    String jsonOutput = response.toString();

                    jsonReturn = "{\"status\":"+status+", \"jsonOutput\":"+jsonOutput+"}";
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        conn.disconnect();
        return jsonReturn;
    }

}
