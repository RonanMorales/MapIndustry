package TEST;

import static org.junit.jupiter.api.Assertions.*;
import java.util.List;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import DATA.Compte;
import DATA.CompteItem;
import DATA.Session;
import JOB.GestionCompte;
import JOB.Response;

public class GestionCompteTest {

    // Teste la création d'un nouveau compte via l'API et vérifie que le retour indique un succès
    public static void testCreationCompte(String login, String password) {
        System.out.println("--- TEST: Création de compte ---");
        Response response = GestionCompte.creationCompte(login, password);
        
        assertNotNull(response, "La réponse de création ne doit pas être null");
        assertTrue(response.ok, "Le flag 'ok' devrait être true après la création. Message: " + response.message);
    }

    // Teste l'authentification avec un login/password et vérifie que le token est bien généré et stocké
    public static void testAuthentificationSucces(String login, String password) {
        System.out.println("--- TEST: Authentification : Succès attendu ---");
        String token = GestionCompte.authentification(login, password);

        assertNotNull(Session.token, "Le token doit être stocké dans la Session statique");
        assertFalse(token.isEmpty(), "Le token ne doit pas être vide");
    }

    // Teste l'authentification avec un login/password et vérifie qu'il n'y a pas de token renvoyé
    public static void testAuthentificationFail(String login, String password) {
        System.out.println("--- TEST: Authentification : Echec attendu ---");
        String token = GestionCompte.authentification(login, password);
        
        assertNull(token, "Le token devrait être null pour une authentification échouée");

    }

    // Teste la récupération du profil de l'utilisateur actuellement connecté (via Session.token)
    public static void testMonProfil(String loginAttendu) {
        System.out.println("--- TEST: Récupération du profil ---");
        Compte compte = GestionCompte.monProfil();

        assertNotNull(compte, "L'objet Compte récupéré ne doit pas être null");
        assertEquals(loginAttendu, compte.getLogin(), "Le login récupéré doit correspondre à celui de la session");
    }

    // Teste la modification des informations du compte
    public static void testModificationCompte(String newLogin, String newName, String newPwd) {
        System.out.println("--- TEST: Modification du compte ---");
        Response response = GestionCompte.modificationCompte(newLogin, newName, newPwd);

        assertNotNull(response, "La réponse de modification ne doit pas être null");
        assertTrue(response.ok, "La modification a échoué. Message: " + response.message);
    }

    // Teste la suppression du compte
    public static void testSuppressionCompte() {
        System.out.println("--- TEST: Suppression du compte ---");
        Response response = GestionCompte.suppressionCompte();

        assertNotNull(response, "La réponse de suppression ne doit pas être null");
        assertTrue(response.ok, "La suppression a échoué. Message: " + response.message);
    }

    // Teste la récupération de la liste de tous les comptes (nécessite d'être connecté en Admin)
    public static void testAdminRecuperationComptes() {
        System.out.println("--- TEST: Admin - Récupération liste des comptes ---");
        List<CompteItem> comptes = GestionCompte.recuperationComptes();

        assertNotNull(comptes, "La liste des comptes ne doit pas être null");
    }


    @BeforeAll
    static void initAll() {
    }

    // Test complet
    @Test
    void testCompte() {
        //long timestamp = System.currentTimeMillis(); // bug suppression à voir pour supprimer
        String testLogin = "user.test@mail.fr";//+timestamp+"@mail.fr";
        String testPwd = "password";
        String newName = "Testeur";
        String newPwd = "password123";

        try {
            // Création
            GestionCompteTest.testCreationCompte(testLogin, testPwd);

            // Authentification
            GestionCompteTest.testAuthentificationSucces(testLogin, testPwd);

            // Vérification Profil
            GestionCompteTest.testMonProfil(testLogin);

            // Modification 
            GestionCompteTest.testModificationCompte(testLogin, newName, newPwd);

            // Re-Authentification avec le NOUVEAU mot de passe
            // GestionCompteTest.testAuthentificationSucces(testLogin, newPwd);

            // Suppression du compte
            GestionCompteTest.testSuppressionCompte();

            // Vérification que le compte est bien supprimé
            GestionCompteTest.testAuthentificationFail(testLogin, newPwd);

        } catch (Exception e) {
            System.err.println("Erreur : " + e.getMessage());
        }
    }

    // Test Admin
    @Test
    void testFonctionnalitesAdmin() {
         // Connexion Admin
        GestionCompteTest.testAuthentificationSucces("admin@gmail.com", "azerty");

        // Récupération de tous les comptes
        GestionCompteTest.testAdminRecuperationComptes();
    }
    
    @AfterAll
    static void tearDownAll() {
    }
}