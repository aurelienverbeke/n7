package n7.monopoly.serveur.ws;


public class DonneesPossibilite implements DonneesGeneriques {
    private Long idJoueur;
    private String message;
    private int codeAction;
    private boolean choix;

    public DonneesPossibilite(Long idJoueur, String message, int codeAction, boolean choix) {
        this.idJoueur = idJoueur;
        this.message = message;
        this.codeAction = codeAction;
        this.choix = choix;
    }
}

