package n7.monopoly.serveur.parties;

public class DonneesPartieJoueur {
    public Long id;
    public int nbJoueurs;
    public int portefeuille;
    public boolean enCours;

    public DonneesPartieJoueur(Long id, int nbJoueurs, int portefeuille, boolean enCours) {
        this.id = id;
        this.nbJoueurs = nbJoueurs;
        this.portefeuille = portefeuille;
        this.enCours = enCours;
    }
}