package n7.monopoly.serveur.chance;

public class CarteChanceAvancer extends CarteChance {
    private int type; 
    private Long id_case;

    
    public CarteChanceAvancer(String description, Long id_case) {
        super(description, 1);
    }

    public int getType() { return type; }
    public void setType(int type) { this.type = type; }
    public Long getId_case() { return id_case; }
    public void setId_case(Long id_case) { this.id_case = id_case; }

}