package DATA;

import com.google.gson.annotations.SerializedName;
import java.util.ArrayList;
import java.util.List;

public class POI {

    private Integer id;
    private String nom;
    private Double latitude;
    private Double longitude;
    private String description;
    
    @SerializedName("distancedepuislecentre") 
    private Double distanceDepuisLeCentre;
    
    // Correspondance JSON pour l'accessibilité
    @SerializedName("accessiblepmr") 
    private boolean accessiblePMR;

    // Correspondance JSON pour les catégories (ex: ["Culture", "Musée"])
    @SerializedName("themes") 
    private List<String> themes;

    // Correspondance JSON pour la note moyenne (ex: 4.5)
    // Adaptez le @SerializedName si votre API renvoie "rating" ou "note"
    @SerializedName("rating") 
    private Double noteMoyenne;

    // --- CONSTRUCTEUR ---
    public POI() {
        this.themes = new ArrayList<>();
    }

    // --- GETTERS & SETTERS ---

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }

    public Double getLatitude() { return latitude; }
    public Double getLongitude() { return longitude; }

    public Double getDistanceDepuisLeCentre() { return distanceDepuisLeCentre; }
    public boolean isAccessiblePMR() { return accessiblePMR; }

    public List<String> getThemes() { return themes; }
    public void setThemes(List<String> themes) { this.themes = themes; }

    /**
     * Retourne la catégorie principale (Première lettre majuscule).
     * Si aucune catégorie, retourne "Divers".
     */
    public String getType() {
        if (this.themes != null && !this.themes.isEmpty()) {
            String t = this.themes.get(0);
            if (t != null && !t.isEmpty()) {
                return t.substring(0, 1).toUpperCase() + t.substring(1).toLowerCase();
            }
        }
        return "Divers";
    }

    /**
     * Retourne la note moyenne.
     * Renvoie 0.0 si la note est null.
     */
    public Double getNoteMoyenne() {
        return (noteMoyenne != null) ? noteMoyenne : 0.0;
    }

    public void setNoteMoyenne(Double noteMoyenne) {
        this.noteMoyenne = noteMoyenne;
    }
}