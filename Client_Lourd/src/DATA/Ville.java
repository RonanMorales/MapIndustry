package DATA;

public class Ville {
    private Integer id;
    private String nom;
    public static String ville;
    private Double latitude;
    private Double longitude;

    // Constructeur
    public Ville(Integer id, String nom, Double latitude, Double longitude) {
        this.id = id;
        this.nom = nom;
        this.latitude = latitude;
        this.longitude = longitude;
    }

    // Getters
    public Integer getId() { return id; }
    public String getNom() { return nom; }
    public Double getLatitude() { return latitude; }
    public Double getLongitude() { return longitude; }
}
