package n7.monopoly.serveur.ws;

public class DonneesJoueur implements DonneesGeneriques {
    private Long id;
    private String nom;

    public DonneesJoueur(Long id, String nom) {
        this.id = id;
        this.nom = nom;
    }

}