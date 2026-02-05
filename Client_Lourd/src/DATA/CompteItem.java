package DATA;

import com.google.gson.annotations.SerializedName;

public class CompteItem {

    private Integer id;
    private String login;
    
    // Correspondance JSON pour le statut Admin
    @SerializedName("estadmin") 
    private Boolean estAdmin;

    // --- CONSTRUCTEURS ---
    public CompteItem() {}

    // --- GETTERS & SETTERS (Non statiques !) ---
    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getLogin() { return login; }
    public void setLogin(String login) { this.login = login; }

    // Méthode utilitaire
    public boolean estAdmin() {
        return estAdmin != null && estAdmin;
    }
    
    public void setEstAdmin(Boolean estAdmin) { this.estAdmin = estAdmin; }
}