package n7.monopoly.serveur.ws;

public class DonneesLoyer implements DonneesGeneriques {
    private Long idJoueur;
    private Long idJoueurReceveur;
    private int montant;  //montant du loyer à payer

    public DonneesLoyer (Long idJoueurPayant, Long idJoueurReceveur, int montant){
        this.idJoueur = idJoueurPayant;
        this.idJoueurReceveur = idJoueurReceveur;
        this.montant = montant;
    }

}