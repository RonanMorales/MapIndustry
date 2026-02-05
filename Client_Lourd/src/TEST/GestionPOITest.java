package TEST;

import static org.junit.jupiter.api.Assertions.*;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeAll;

import DATA.Itineraire;
import DATA.Noter;
import DATA.POI;
import DATA.Route;
import DATA.Ville;
import JOB.FiltresPOI;
import JOB.GestionCompte;
import JOB.GestionPOI;
import JOB.RechercheVille;
import JOB.TriesPoi;
import JOB.Response;


public class GestionPOITest {

    // Teste la récupération des POI pour une ville donnée.
    public static List<POI> testRecupererPOIVille(Ville ville) {
        System.out.println("--- TEST: Récupération POI pour Ville ---");
        List<POI> pois = GestionPOI.recupererPOI(ville);

        assertNotNull(pois, "La liste des POI ne doit pas être null");

        return pois;
    }

    // Teste la récupération des POI pour un itinéraire complet.
    public static void testRecupererPOIItineraire(Itineraire itineraire) {
        System.out.println("--- TEST: Récupération POI pour Itinéraire ---");
        List<POI> pois = GestionPOI.recupererPOI(itineraire);

        assertNotNull(pois, "La liste des POI de l'itinéraire ne doit pas être null");
    }

    // Teste la notation d'un POI.
    public static void testNoterPOI(POI poi, int note) {
        System.out.println("--- TEST: Noter POI ---");
        Response response = GestionPOI.noterPOI(poi, note);

        assertNotNull(response, "La réponse de notation ne doit pas être null");
        assertTrue(response.ok, "Echec de la notation. Message API : " + response.message);
    }

    // Teste le filtrage des POI
    public static void testFiltrerPOI(List<POI> source, FiltresPOI filtre) {
        System.out.println("--- TEST: Filtrage POI ---");
        List<POI> resultats = GestionPOI.filtrerPOI(source, filtre);

        assertNotNull(resultats, "La liste filtrée ne doit pas être null");
        
        // Vérification logique sommaire
        for (POI p : resultats) {
            if (filtre == FiltresPOI.ACCESSIBLE_PMR) {
                assertTrue(p.isAccessiblePMR(), "Le POI devrait être accessible PMR");
            }
        }
    }

    // Teste le tri des POI
    public static void testTrierPOI(List<POI> pois) {
        System.out.println("--- TEST: Tri des POI ---");
        // On simule des notes pour que le tri ait du sens
        List<Noter> notesSimulees = new ArrayList<>();
        // On note arbitrairement le premier POI à 5/5
        notesSimulees.add(new Noter(pois.get(0).getId(), 1, 5)); 
        

        List<POI> tries = GestionPOI.trierPOI(pois, TriesPoi.NOTE_DECROISSANTE, notesSimulees);
        
        assertNotNull(tries);
        assertEquals(pois.size(), tries.size(), "Le tri ne doit pas perdre d'éléments");
        
        // Le premier élément (noté 5) devrait se retrouver en tête (ou proche)
        assertEquals(pois.get(0).getId(), tries.get(0).getId(), "Le tri décroissant semble incorrect (Le POI noté 5 devrait être premier)");
    }

    // Test

    @BeforeAll
    static void initAll() {
    }

    @Test
    void testPOI() {

        try {
            // Authentification;
            String login = "user.poi@test.fr";
            String pwd = "password123";
            
            GestionCompte.creationCompte(login, pwd);
            String token = GestionCompte.authentification(login, pwd);

            // Recherche d'une ville
            Ville villeTest = RechercheVille.rechercherVille("A").get(0);

            // Récupération des POI
            List<POI> poiList = testRecupererPOIVille(villeTest);

            // Notation d'un POI (le premier de la liste)
            POI poiATester = poiList.get(0);
            testNoterPOI(poiATester, 5);

            // Test des Filtres
            testFiltrerPOI(poiList, FiltresPOI.ACCESSIBLE_PMR);
            testFiltrerPOI(poiList, FiltresPOI.CULTURE);

            // Test du Tri
            testTrierPOI(poiList);

            // Test Récupération par Itinéraire
            Route routeFictive = new Route(1, 0f, 0f, 0f);
            routeFictive.setVilleDepart(villeTest);
            routeFictive.setVilleArrivee(villeTest); 
            
            List<Route> routes = new ArrayList<>();
            routes.add(routeFictive);
            
            Itineraire itineraireTest = new Itineraire(0, "Test POI Itineraire", routes);
            testRecupererPOIItineraire(itineraireTest);

            GestionCompte.suppressionCompte();

        } catch (Exception e) {
            fail("Erreur inattendue scenario POI : " + e.getMessage());
        }
    }
}