package DATA;

public class Route {
    private Integer id; // Ajout de l'ID
    private Float distance;
    private Float temps;
    private Float cout;
    private Ville villeDepart;
    private Ville villeArrivee;

    // Constructeur complet
    public Route(Integer id, Float distance, Float temps, Float cout) {
        this.id = id;
        this.distance = distance;
        this.temps = temps;
        this.cout = cout;
    }

    // Getters
    public Integer getId() { return id; }
    public Float getDistance() { return distance; }
    public Float getTemps() { return temps; }
    public Float getCout() { return cout; }
    public Ville getVilleDepart() { return villeDepart; }
    public Ville getVilleArrivee() { return villeArrivee; }

    // Setters
    public void setVilleDepart(Ville villeDepart) {this.villeDepart = villeDepart;}
    public void setVilleArrivee(Ville villeArrivee) {this.villeArrivee = villeArrivee;}
}