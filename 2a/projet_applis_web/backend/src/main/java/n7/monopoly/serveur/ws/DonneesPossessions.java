package n7.monopoly.serveur.ws;

import java.util.List; 

public class DonneesPossessions implements DonneesGeneriques {
    private List<String> noms ;
    private List<String> couleurs ;

    public DonneesPossessions (List<String> noms,List<String> couleurs ){
        this.noms = noms;
        this.couleurs = couleurs; 
    }
}