package n7.monopoly.serveur.ws;

import java.util.Map;

public class DonneesPortefeuilles implements DonneesGeneriques {
    public Map<Long, Integer> portefeuilles; // map de l'id du joueur et de son portefeuille

    public DonneesPortefeuilles(Map<Long, Integer> portefeuilles) {
        this.portefeuilles = portefeuilles;
    }
}