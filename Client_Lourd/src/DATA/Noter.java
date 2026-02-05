package DATA;

public class Noter {
    private Integer id_poi;
    private Integer id_compte;
    private Integer note;

    public Noter(Integer id_p, Integer id_c, Integer note){
        this.id_compte = id_c;
        this.id_poi = id_p;
        this.note = note;
    }
    // Getter
    public Integer getIdPoi() { return  this.id_poi; }
    public Integer getIdCompte() { return  this.id_compte; }
    public Integer getNote() { return  this.note; }
}
