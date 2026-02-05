package JOB;

import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;

import com.google.gson.Gson;
import DATA.Compte;
import DATA.Session;

public class TestApi {

    private static final String URL_API = "http://10.129.19.18:3000"; // <- à supprimer quand le code commenté de la récuération de l'URL de l'API marcheras -> il faut compiler tous le java

    public Session testLogin(String login, String pwd) {

        HttpURLConnection conn = null;
        String token = "";

        try {
            // Configurer la requète HTTP
            URL url = new URL(URL_API + "/login");
            conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("POST");

            // Ajouter des headers
            conn.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
            conn.setRequestProperty("Accept", "application/json; charset=UTF-8");

            // Activer l'envoi de données
            conn.setDoOutput(true);

            // Création du corps de la requête JSON
            String jsonInput = "{\"login\": \"" + login + "\", \"password\": \"" + pwd + "\"}";
            // Envoyer le corps JSON
            byte[] input = jsonInput.getBytes(StandardCharsets.UTF_8);
            System.out.println("Body envoyé : "+ new String(input, StandardCharsets.UTF_8));

            try (OutputStream os = conn.getOutputStream()) {
                os.write(input);
                os.flush(); // Force l'écriture immédiatement
            }
            catch(IOException e){
                e.printStackTrace();
            }

            // Exécution de la requête et récupération du statut
            int status = conn.getResponseCode();
            System.out.println("Status Code: " + status);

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

                    String jsonResponse = response.toString();
                    // Affiche la réponse du serveur
                    System.out.println(jsonResponse); 

                    // Traitement de la réponse
                    if (status == 200) { // La réponse attendue est { "ok": true, "token": "..." }
                        
                        // Créer une classe temporaire pour désérialiser la réponse
                        class LoginResponse {

                            boolean ok;
                            String token;
                        }

                        Gson gson = new Gson();
                        LoginResponse loginResponse = gson.fromJson(jsonResponse, LoginResponse.class);

                        if (loginResponse.ok && loginResponse.token != null) {
                            // Mise à jour du token de session
                            token = loginResponse.token;
                            System.out.println("Login réussi");
                        } else {
                            System.err.println("Login réussi mais format de réponse incorrect.");
                            System.err.println("Réponse brute : " + jsonResponse);
                        }

                    } else {
                        System.err.println("Erreur API : " + jsonResponse);
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        conn.disconnect();
        return new Session(token);
    }

    public void testProfile(Session session) {
        // Properties properties = new Properties();
        // String URL_API = null;
        // 
        // // récupératon url api
        // try (FileInputStream input = new FileInputStream(".env")) {
        //     properties.load(input);
        //     URL_API = properties.getProperty("URL_API");
        // } catch (IOException e) {
        //     System.err.println("Impossible de lire le fichier : " + e.getMessage());
        //     return;
        // }

        HttpURLConnection conn = null;

        try {
            // Ouverture de la connexion  
            URL url = new URL(URL_API + "/profile");
            conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET"); // Configurer la méthode HTTP
            conn.setRequestProperty("Accept", "application/json; charset=UTF-8"); // Ajouter des headers
            conn.setRequestProperty("Authorization", "Bearer " + session.getToken());

            // Envoi totalement la requête
            int status = conn.getResponseCode();
            System.out.println("Status Code: " + status);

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

                    // Traitement selon le succès ou l'échec
                    if (status == 200) {
                        // Désérialisation JSON
                        Gson gson = new Gson();
                        Compte c = gson.fromJson(response.toString(), Compte.class);

                        System.out.println("Réponse GET /profile : " + c.getLogin());
                    } else {
                        // ERREUR API : On affiche le message d'erreur brut
                        System.err.println("Erreur API : " + response.toString());
                    }
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
        // fermeture de la connection
        conn.disconnect();

    }
}
