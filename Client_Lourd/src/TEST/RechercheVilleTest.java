package TEST;

import static org.junit.jupiter.api.Assertions.*;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeAll;

import DATA.Ville;
import JOB.RechercheVille;

public class RechercheVilleTest {

    //Teste la recherche d'une ville qui existe (Cas nominal).
    public static List<Ville> testRechercheVilleExistante(String nomVille) {
        System.out.println("--- TEST: Recherche Ville ---");
        
        List<Ville> resultats = RechercheVille.rechercherVille(nomVille);

        // Vérifie que l'objet n'est pas null
        assertNotNull(resultats, "La liste retournée est null");

        // Vérifie qu'on a bien des résultats
        assertFalse(resultats.isEmpty(), "La liste est vide, aucune ville trouvée");

        return resultats;
    }

    // Teste la recherche d'une ville qui n'existe pas.
    public static void testRechercheVilleInexistante(String nomVilleInexistant) {
        System.out.println("--- TEST: Recherche Ville Inexistante ---");
        
        List<Ville> resultats = RechercheVille.rechercherVille(nomVilleInexistant);
 
        assertTrue(resultats.isEmpty(), "La liste devrait être vide pour une ville imaginaire.");
    }

    // Test

    @BeforeAll
    static void initAll() {
    }

    @Test
    void testRecherche() {
        try {
            // Test succés
            testRechercheVilleExistante("A");

            // Test échec
            testRechercheVilleInexistante("VilleQuiNExistePas");

        } catch (Exception e) {
            fail("Erreur inattendue lors du test de recherche : " + e.getMessage());
        }
    }
}