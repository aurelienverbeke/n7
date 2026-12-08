package n7.monopoly.serveur.chance;

public class CarteChance {
    private int type; // 1 : avancer, 2 : payer, 3 : recevoir, 4 : aller en prison
    private String description;

    public CarteChance(String description, int type) {
        this.description = description;
        this.type = type;
    }

    public int getType() { return type; }
    public void setType(int type) { this.type = type; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public void appliquerEffet(Long Id_jActuel) {
          
    }
}