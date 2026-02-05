package JOB;

public class Response {
    public boolean ok;
    public String message;

    // Constructeur vide (utile pour Gson)
    public Response() {}

    // Getters (utiles pour PoiInfoPanel)
    public boolean isOk() { return ok; }
    public String getMessage() { return message; }
}