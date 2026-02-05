package DATA;

import com.google.gson.annotations.SerializedName;

public class Compte {
    public static Integer id;
    public static String login;
    public static String nom;
    public static String motdepasse;
    @SerializedName("estAdmin")
    public static Boolean estAdmin;

    // Constructeur
    public Compte(Integer id, String login, String motdepasse) {
        this.id = id;
        this.login = login;
        this.motdepasse = motdepasse;
    }

    // Getters
    public Integer getId() { return id; }
    public String getLogin() { return login; }
    public String getNom() { return nom; }
    public String getMotdepasse() { return motdepasse; }
    public Boolean estAdmin() { return estAdmin; }
    
}


