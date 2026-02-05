package DATA;

import com.google.gson.annotations.SerializedName;
import java.util.ArrayList;
import java.util.List;

public class Itineraire {
    
    // --- CES VARIABLES NE DOIVENT PAS ÊTRE STATIC POUR UNE LISTE ---
    private Integer id;
    
    private String nom;
    
    // Le JSON renvoie "cities", on fait le lien ici
    @SerializedName("cities") 
    private List<Ville> villes; 

    // On garde routes si vous l'utilisez ailleurs, mais le JSON favoris renvoie des villes
    private List<Route> routes; 

    // --- CONSTRUCTEURS ---
    public Itineraire() {
        this.villes = new ArrayList<>();
        this.routes = new ArrayList<>();
    }

    public Itineraire(Integer id, String nom, List<Route> routes) {
        this.id = id;
        this.nom = nom;
        this.routes = routes;
    }

    // --- GETTERS & SETTERS (Nécessaires pour Gson) ---
    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }

    public List<Ville> getVilles() { return villes; }
    public void setVilles(List<Ville> villes) { this.villes = villes; }

    public List<Route> getRoutes() { return routes; }
    public void setRoutes(List<Route> routes) { this.routes = routes; }
    
    // Helper pour ajouter une route
    public void addRoute(Route route) {
        if(this.routes == null) this.routes = new ArrayList<>();
        this.routes.add(route);
    }
}