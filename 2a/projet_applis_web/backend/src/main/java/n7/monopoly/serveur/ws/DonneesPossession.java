package n7.monopoly.serveur.ws;

public class DonneesPossession implements DonneesGeneriques {
    private int idPossession;
    private int nbMaison;
    private int nbHotel;
    private Long idJoueurProprietaire; 


    public DonneesPossession (int idPossession, int nbMaison, int nbHotel, Long idJoueurProprietaire){
        this.idPossession = idPossession;
        this.nbMaison = nbMaison; 
        this.nbHotel = nbHotel;
        this.idJoueurProprietaire = idJoueurProprietaire;

    }
}