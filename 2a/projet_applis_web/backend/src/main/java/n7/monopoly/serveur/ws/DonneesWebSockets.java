package n7.monopoly.serveur.ws;

/**
 * Classe pour gérer les données echangées via les websockets
 */
public class DonneesWebSockets {
    public TypeDonneesWebSockets type; // type des données échangées, pour que le client puisse les différencier et les traiter correctement
    public DonneesGeneriques donnees; // données génériques, qui seront ensuite castées en fonction du type pour être utilisées par le client

    /**
     * Constructeur
     * @param type Type des données échangées
     * @param donnees Données associées
     */
    public DonneesWebSockets(TypeDonneesWebSockets type, DonneesGeneriques donnees) {
        this.type = type;
        this.donnees = donnees;
    }
}