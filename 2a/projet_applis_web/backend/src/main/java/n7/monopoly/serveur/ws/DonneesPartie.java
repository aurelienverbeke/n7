package n7.monopoly.serveur.ws;

import n7.monopoly.serveur.entites.Partie;
import n7.monopoly.serveur.entites.Joueur;
import java.util.List;

public class DonneesPartie implements DonneesGeneriques {

    public Long id;
    public boolean enCours;
    public int joueurActuel;
    public List<String> nomsJoueurs; // ou DonneesJoueur si tu as déjà cette classe

    public DonneesPartie(Partie partie) {
        this.id = partie.getId();
        this.enCours = partie.isEnCours();
        this.joueurActuel = partie.getJoueurActuel();
        this.nomsJoueurs = partie.getJoueurs()
            .stream()
            .map(j -> j.getUtilisateur().getIdentifiant()) // adapte selon ton API Joueur
            .toList();
    }
}