package n7.monopoly.serveur.ws;


public class DonneesCase implements DonneesGeneriques {
    private Long idJoueur;
    private int numeroCase;

    public DonneesCase(Long idJoueur, int numeroCase) {
        this.idJoueur = idJoueur;
        this.numeroCase = numeroCase;
    }
}

             