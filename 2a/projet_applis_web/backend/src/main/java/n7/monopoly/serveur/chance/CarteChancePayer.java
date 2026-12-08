package n7.monopoly.serveur.chance;

public class CarteChancePayer extends CarteChance {
    private int type; 
    private int montant;
    private int destinataire; // 1 : banque, 2 : tous les joueurs

    
    public CarteChancePayer(String description, int montant, int destinataire) {
        super(description, 2);
        this.montant = montant;
        this.destinataire = destinataire;
    }


    public int getType() { return type; }
    public void setType(int type) { this.type = type; }
    public int getMontant() { return montant; }
    public void setMontant(int montant) { this.montant = montant; }
    public int getDestinataire() { return destinataire; }
    public void setDestinataire(int destinataire) { this.destinataire = destinataire; }
    
}