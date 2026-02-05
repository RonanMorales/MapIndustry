package TEST;

import static org.junit.jupiter.api.Assertions.*;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeAll;

import DATA.Itineraire;
import DATA.Route;
import DATA.Ville;
import JOB.GestionCompte;
import JOB.GestionItineraire;
import JOB.RechercheVille;

public class GestionItineraireTest {

    // Teste la génération d'un itinéraire entre deux villes.
    public static List<Route> testGenererItineraire(Ville vDepart, Ville vArrivee) {
        System.out.println("--- TEST: Génération d'itinéraire ---");
        List<Route> routes = GestionItineraire.genererItineraire(vDepart, vArrivee, "distance");

        assertFalse(routes.isEmpty(), "L'itinéraire ne devrait pas être vide pour ces villes");

        return routes;
    }

    // Teste l'ajout d'un itinéraire en favori
    public static void testAjouterFavoris(Itineraire itineraire, String nom) {
        System.out.println("--- TEST: Ajout aux favoris ---");
        Boolean succes = GestionItineraire.ajouterFavoris(itineraire, nom);

        assertTrue(succes, "L'ajout aux favoris a échoué (API a renvoyé false)");
    }

    // Teste la récupération des favoris et vérifie si le favori ajouté est présent.
    public static Itineraire testRecupererFavoris(String nomRecherche) {
        System.out.println("--- TEST: Récupération des favoris ---");
        List<Itineraire> favoris = GestionItineraire.recupererFavoris();

        assertNotNull(favoris, "La liste des favoris ne doit pas être null");
        
        Itineraire trouve = null;
        for (Itineraire it : favoris) {
            if (it.getNom().equals(nomRecherche)) {
                trouve = it;
                break;
            }
        }

        assertNotNull(trouve, "Le favori n'a pas été trouvé dans la liste récupérée");
        return trouve;
    }

    // Teste la suppression d'un favori.
    public static void testSupprimerFavoris(Itineraire itineraire) {
        System.out.println("--- TEST: Suppression du favori ---");
        Boolean succes = GestionItineraire.supprimerFavoris(itineraire);

        assertTrue(succes, "La suppression du favori a échoué");
    }

    // Test

    @BeforeAll
    static void initAll() {
    }

    @Test
    void testItineraire() {
        // Paramètres pour l'utilisateur temporaire
        String nomFavori = "Mon Itineraire Test ";

        try {
            // Authentification
            String token = GestionCompte.authentification("admin@gmail.com", "azerty");
            assertNotNull(token, "Authentification échouée, impossible de tester les favoris");

            // Récupération des villes
            Ville v1 = RechercheVille.rechercherVille("A").get(0);
            Ville v2 = RechercheVille.rechercherVille("B").get(0);

            // Génération de l'itinéraire
            List<Route> routes = testGenererItineraire(v1,v2);

            // Construction de l'objet Itineraire localement pour l'envoi
            Itineraire itineraireTest = new Itineraire(100, nomFavori, routes);

            // Ajout aux favoris
            testAjouterFavoris(itineraireTest, nomFavori);

            // Récupération pour vérifier et obtenir l'ID réel
            Itineraire itineraireSauvegarde = testRecupererFavoris(nomFavori);

            // Suppression du favori
            testSupprimerFavoris(itineraireSauvegarde);

            // Vérification que la suppression a fonctionné
            // On récupère la liste et on vérifie que l'objet n'y est plus
            List<Itineraire> favorisApresSuppression = GestionItineraire.recupererFavoris();

            Boolean trouve = false;
            for (Itineraire it : favorisApresSuppression) {
                if (it.getNom().equals(nomFavori)) {
                    trouve = true;
                    break;
                }
            }
            assertFalse(trouve, "Le favori devrait avoir disparu après suppression");


        } catch (Exception e) {
            fail("Erreur : " + e.getMessage());
        }
    }
}