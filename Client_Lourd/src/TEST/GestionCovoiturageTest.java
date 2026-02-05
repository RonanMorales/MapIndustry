package TEST;

import static org.junit.jupiter.api.Assertions.*;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeAll;

import DATA.Ville;
import JOB.GestionCovoiturage;
import JOB.RechercheVille;

public class GestionCovoiturageTest {

    // Vérifie que l'API renvoie bien des coordonnées valides (Latitude/Longitude)
    public static void testCalculerPointDeRencontre(Ville v1, Ville v2) {
        System.out.println("--- TEST: Calcul Point de Rencontre ---");

        Double[] resultat = GestionCovoiturage.calculerPointDeRencontre(v1, v2);

        // Vérifie la taille du tableau
        assertEquals(2, resultat.length, "Le tableau doit contenir 2 éléments (Lat, Lon)");

        // Vérifie que les coordonnées ne sont pas nulles
        assertNotNull(resultat[0], "La latitude (index 0) ne doit pas être null.");
        assertNotNull(resultat[1], "La longitude (index 1) ne doit pas être null.");

        // Vérifie les coordonnées
        // Latitude entre -90 et 90
        assertTrue(resultat[0] >= -90 && resultat[0] <= 90, "La latitude doit être valide (-90 à 90)");
        // Longitude entre -180 et 180
        assertTrue(resultat[1] >= -180 && resultat[1] <= 180, "La longitude doit être valide (-180 à 180)");
    }


    @BeforeAll
    static void initAll() {
    }

    @Test
    void testCovoiturage() {
        try {
            // Récupération des villes
            Ville v1 = RechercheVille.rechercherVille("A").get(0);
            Ville v2 = RechercheVille.rechercherVille("B").get(0);

            // Test
            GestionCovoiturageTest.testCalculerPointDeRencontre(v1, v2);

        } catch (Exception e) {
            fail("Erreur inattendue lors du test Covoiturage : " + e.getMessage());
        }
    }
}