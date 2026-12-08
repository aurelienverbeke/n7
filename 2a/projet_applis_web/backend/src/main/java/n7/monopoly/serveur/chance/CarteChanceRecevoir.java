package n7.monopoly.serveur.chance;

public class CarteChanceRecevoir extends CarteChance {
    private int type; 
    private int montant;
    
    public CarteChanceRecevoir(String description, int montant) {
        // recevoir de la banque 
        super(description, 3);
        this.montant = montant;
    }
}