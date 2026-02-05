package JOB;

import java.util.List;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.reflect.TypeToken;
import java.lang.reflect.Type;
import java.util.Base64;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import DATA.Compte;
import DATA.CompteItem;
import DATA.Session;

public class GestionCompte {

    // Classe temporaire pour désérialiser la réponse
    public static class LoginResponse {
        boolean ok;
        String token;
    }

    public static String authentification(String login, String pwd){

        String token = null;

        // Sérialisation JSON
        String jsonInput = "{\"login\": \"" + login + "\", \"password\": \"" + pwd + "\"}";
    
        // Appel API /login
        String jsonReturn = ConnectionUtils.connectionAPI(HtmlMethod.POST,"/login", jsonInput);
        System.out.println("Authentification JsonOutput : " + jsonReturn);

        Gson gson = new Gson();
        ConnectionReturn connectionReturn = gson.fromJson(jsonReturn, ConnectionReturn.class);
        
        if(connectionReturn != null && connectionReturn.status >= 200 && connectionReturn.status < 300){
            LoginResponse loginResponse = gson.fromJson(connectionReturn.jsonOutput, LoginResponse.class);
            
            if (loginResponse.ok && loginResponse.token != null) {
                token = loginResponse.token;
                Session.token = token;
                System.out.println("Login réussi & Session crée");

                mettreAJourInfoDepuisToken(); 

            }else {
                System.err.println("Login réussi mais token manquant ou réponse non.");
            }
        } else {
            System.err.println("Login échoué (Status " + (connectionReturn != null ? connectionReturn.status : "null") + ")");
        }
        return token;
    }

    public static Response creationCompte(String login, String pwd) {

        String jsonInput = "{\"login\": \"" + login + "\", \"password\": \"" + pwd + "\"}";

        String jsonReturn = ConnectionUtils.connectionAPI(HtmlMethod.POST, "/register", jsonInput);
        System.out.println("Register JsonOutput : " + jsonReturn);

        Gson gson = new Gson();
        ConnectionReturn connectionReturn = gson.fromJson(jsonReturn, ConnectionReturn.class);
        Response response = gson.fromJson(connectionReturn.jsonOutput, Response.class);

        if (response.ok) {
            System.out.println(response.message);
            // authentification automatique de l'utilisateur
            authentification(login, pwd);
        } else {
            System.err.println(response.message);
        }
        return response;
    }

    // -> gestion modifier que quelque info
    public static Response modificationCompte(String newLogin, String newName, String newPwd) {

        // Sérialisation JSON -> {"newLogin": "myusername81", "newName": "myname",
        // "password": "mypassword1234"}
        String jsonInput = "{\"newLogin\": \"" + newLogin + "\", \"newName\": \"" + newName + "\", \"newPassword\": \""
                + newPwd + "\"}";

        // Appel API
        String jsonReturn = ConnectionUtils.connectionAPI(HtmlMethod.PUT, "/setAccount", jsonInput);
        // Affiche la réponse du serveur
        System.out.println("SetAccount JsonOutput : " + jsonReturn);

        // Désérialisation JSON -> {"ok": true, "message": "..."} ou {"ok": false,
        // "message": "..."}
        Gson gson = new Gson();
        ConnectionReturn connectionReturn = gson.fromJson(jsonReturn, ConnectionReturn.class);
        Response response = gson.fromJson(connectionReturn.jsonOutput, Response.class);

        if (response.ok) {
            System.out.println(response.message);
        } else {
            System.err.println(response.message);
        }

        return response;
    }

    public static Response modificationCompte(Integer idCompte, String newLogin, String newName, String newPwd) {

        // Sérialisation JSON -> {"newLogin": "myusername81", "newName": "myname",
        // "password": "mypassword1234"}
        String jsonInput = "{\"idAccount\": " + idCompte + ", \"newLogin\": \"" + newLogin + "\", \"newName\": \""
                + newName + "\", \"newPassword\": \"" + newPwd + "\"}";

        // Appel API
        String jsonReturn = ConnectionUtils.connectionAPI(HtmlMethod.PUT, "/setAccount", jsonInput);
        // Affiche la réponse du serveur
        System.out.println("SetAccount JsonOutput : " + jsonReturn);

        // Désérialisation JSON -> {"ok": true, "message": "..."} ou {"ok": false,
        // "message": "..."}
        Gson gson = new Gson();
        ConnectionReturn connectionReturn = gson.fromJson(jsonReturn, ConnectionReturn.class);
        Response response = gson.fromJson(connectionReturn.jsonOutput, Response.class);

        if (response.ok) {
            System.out.println(response.message);
        } else {
            System.err.println(response.message);
        }

        return response;
    }

    public static Response suppressionCompte() {
        // Sérialisation JSON -> {}
        String jsonInput = "{}";

        // Appel API
        String jsonReturn = ConnectionUtils.connectionAPI(HtmlMethod.DELETE, "/deleteAccount", jsonInput);
        // Affiche la réponse du serveur
        System.out.println("DeleteAccount JsonOutput : " + jsonReturn);

        // Désérialisation JSON -> {"ok": true, "message": "..."} ou {"ok": false,"message": "..."}
        Gson gson = new Gson();
        ConnectionReturn connectionReturn = gson.fromJson(jsonReturn, ConnectionReturn.class);
        Response response = gson.fromJson(connectionReturn.jsonOutput, Response.class);

        if (response.ok) {
            System.out.println(response.message);
        } else {
            System.err.println(response.message);
        }
        return response;
    }

    //ADMIN
    public static Response suppressionCompte(Integer idCompte) {
        // Sérialisation JSON -> {"idAccount": "idcompte"}
        String jsonInput = "{\"idAccount\":" + idCompte + "}";

        // Appel API
        String jsonReturn = ConnectionUtils.connectionAPI(HtmlMethod.DELETE, "/deleteAccount", jsonInput);
        // Affiche la réponse du serveur
        System.out.println("DeleteAccount JsonOutput : " + jsonReturn);

        // Désérialisation JSON -> {"ok": true, "message": "..."} ou {"ok": false,
        // "message": "..."}
        Gson gson = new Gson();
        ConnectionReturn connectionReturn = gson.fromJson(jsonReturn, ConnectionReturn.class);
        Response response = gson.fromJson(connectionReturn.jsonOutput, Response.class);

        if (response.ok) {
            System.out.println(response.message);
        } else {
            System.err.println(response.message);
        }

        return response;
    }

    public static class ProfileResponse {
        boolean ok;
        String message;
        JsonElement user;
    }

    public static Compte monProfil() {
        // Sérialisation JSON -> {}
        String jsonInput = "{}";

        // Appel API
        String jsonReturn = ConnectionUtils.connectionAPI(HtmlMethod.GET, "/profile", jsonInput);
        // Affiche la réponse du serveur
        System.out.println("Profil JsonOutput : " + jsonReturn);

        // Désérialisation JSON -> {"ok": true, "user":{ "login": "login", "nom": "nom"
        // }} ou {"ok": false, "message": "..."}
        Gson gson = new Gson();
        ConnectionReturn connectionReturn = gson.fromJson(jsonReturn, ConnectionReturn.class);
        ProfileResponse response = gson.fromJson(connectionReturn.jsonOutput, ProfileResponse.class);

        Compte compte = null;
        if (response.ok) {
            System.out.println("Informations du compté récupéré");
            compte = gson.fromJson(response.user, Compte.class);
        } else {
            System.err.println(response.message);
        }

        return compte;
    }

    public static List<CompteItem> recuperationComptes() {
        // Sérialisation JSON -> {}
        String jsonInput = "{}";

        // Appel API
        String jsonReturn = ConnectionUtils.connectionAPI(HtmlMethod.GET, "/dashboard", jsonInput);
        // Affiche la réponse du serveur
        System.out.println("Dashboard JsonOutput : " + jsonReturn);

        // Désérialisation JSON
        Gson gson = new Gson();
        ConnectionReturn connectionReturn = gson.fromJson(jsonReturn, ConnectionReturn.class);

        List<CompteItem> comptes = null;
        
        if (connectionReturn != null && connectionReturn.status == 200) {
            System.out.println("Informations des comptes récupérées");
            // Changement ici : On utilise CompteItem
            Type listType = new TypeToken<List<CompteItem>>() {}.getType(); 
            comptes = gson.fromJson(connectionReturn.jsonOutput, listType);
        } else {
            System.err.println("Vous devez être Admin ou erreur serveur");
        }
        return comptes;
    }
    public static Compte recupererMonProfil() {
        // Appel API
        String jsonReturn = ConnectionUtils.connectionAPI(HtmlMethod.GET, "/profile", "");
        
        Gson gson = new Gson();
        // On récupère d'abord l'enveloppe de transport
        ConnectionReturn cr = gson.fromJson(jsonReturn, ConnectionReturn.class);
        
        if (cr != null && cr.status == 200) {
            // --- DIAGNOSTIC DU BUG ---
            System.out.println("DEBUG - Contenu brut reçu de /profile : " + cr.jsonOutput);
            // -------------------------

            try {
                // C'est cette ligne qui plante actuellement
                return gson.fromJson(cr.jsonOutput, Compte.class);
            } catch (Exception e) {
                System.err.println("ERREUR JSON : Le serveur a renvoyé un JSON mal formé.");
                e.printStackTrace();
            }
        } else {
            System.err.println("Erreur API /profile : " + ("Réponse vide"));
        }
        return null;
    }
    /**
     * Décrypte le token JWT stocké en session pour récupérer l'ID et le rôle Admin.
     * Homologue Java de la fonction JS getTokenData().
     */
    public static void mettreAJourInfoDepuisToken() {
        String token = Session.token;

        if (token == null || token.isEmpty()) {
            System.err.println("Aucun token en session à décrypter.");
            return;
        }

        try {
            // 1. Le token est sous forme "Header.Payload.Signature"
            // On le coupe par le point. Attention : en Java split prend une RegEx, il faut échapper le point ("\\.")
            String[] chunks = token.split("\\.");

            if (chunks.length < 2) {
                System.err.println("Format de token invalide.");
                return;
            }

            // 2. On récupère la partie Payload (le milieu) et on la décode du Base64
            String payloadEncoded = chunks[1];
            // Utilisation du décodeur URL (standard pour les JWT)
            byte[] decodedBytes = Base64.getUrlDecoder().decode(payloadEncoded);
            String payloadJson = new String(decodedBytes);

            // 3. On parse le JSON (exemple : {"user_id": 12, "estadmin": true, ...})
            JsonObject jsonObject = JsonParser.parseString(payloadJson).getAsJsonObject();

            // 4. On remplit les variables statiques de Compte
            if (jsonObject.has("user_id")) {
                Compte.id = jsonObject.get("user_id").getAsInt();
            }
            
            if (jsonObject.has("estadmin")) {
                Compte.estAdmin = jsonObject.get("estadmin").getAsBoolean();
            }

            System.out.println("Token décrypté : ID=" + Compte.id + ", Admin=" + Compte.estAdmin);

        } catch (Exception e) {
            System.err.println("Erreur lors du décryptage du token : " + e.getMessage());
            e.printStackTrace();
        }
    }
}
