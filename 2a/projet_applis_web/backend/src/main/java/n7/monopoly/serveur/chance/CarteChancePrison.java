package n7.monopoly.serveur.chance;

public class CarteChancePrison extends CarteChance {
    private int type; 
    private boolean isLibre; // true si carte libérée de prison, false si carte aller en prison

    
    public CarteChancePrison(String description, boolean isLibre) {
        super(description, 4);
        this.isLibre = isLibre;
    }

    public int getType() { return type; }
    public void setType(int type) { this.type = type; }
    public boolean isLibre() { return isLibre; }
    public void setLibre(boolean isLibre) { this.isLibre = isLibre; }
    
    
}