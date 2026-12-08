package n7.monopoly.serveur.ws;

public class DonneesTourPrison implements DonneesGeneriques {
    private Long idJoueur;
    private int tourPrison;  //nb de tour en prison du joueur

    public DonneesTourPrison (Long idJoueur, int tourPrison){
        this.idJoueur = idJoueur;
        this.tourPrison = tourPrison;
    }

}