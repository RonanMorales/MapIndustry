package TEST;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;

import JOB.ConnectionUtils;
import JOB.HtmlMethod;

// static void assertEquals(int expected, Integer actual, String message)
// static void assertTrue(boolean condition, String message)
// static void assertNotNull(Object actual, String message)


class ConnectionUtilsTest {

    @BeforeAll
    static void initAll() {
    }

    @BeforeEach
    void init() {
    }

    @Test
    // La connection à l'api doit réussir
    void testConnectionApiLoginSuccess() {

        String jsonInput = "{\"login\": \"admin@gmail.com\", \"password\": \"azerty\"}";

        // Appel méthode
        String result = ConnectionUtils.connectionAPI(HtmlMethod.POST, "/login", jsonInput);

        // Test
        
        // Vérifie que le retour n'est pas null
        assertNotNull(result, "La réponse de l'API ne doit pas être nulle");
        
        // On vérifie que le statut HTTP est 200 (OK)
        assertTrue(result.contains("\"status\":200"), "Le statut HTTP retourné dans le JSON global devrait être 200. Reçu : " + result);

        // Vérifie le contenu retourné
        assertTrue(result.contains("\"ok\":true"),"La réponse JSON interne devrait contenir '\"ok\": true'");
        assertTrue(result.contains("\"token\":"),"La réponse JSON interne devrait contenir un champ 'token'");
    }

    @Test
    // La connexion à l'api doit échouer
    void testConnectionApiLoginFail() {

        String route = "/login";
        String jsonInput = "{\"login\":\"admin@gmail.com\", \"password\":\"MAUVAIS_MDP\"}";

        // Appel méthode
        String result = ConnectionUtils.connectionAPI(HtmlMethod.POST, route, jsonInput);

        // Test
        assertNotNull(result, "La réponse ne doit pas être null");

        // On vérifie que la réponse est fausse
        assertTrue(result.contains("\"ok\":false"),"La réponse devrait indiquer un échec ('\"ok\": false'). Reçu : " + result);
    }

    @AfterEach
    void tearDown() {
    }

    @AfterAll
    static void tearDownAll() {
    }
}