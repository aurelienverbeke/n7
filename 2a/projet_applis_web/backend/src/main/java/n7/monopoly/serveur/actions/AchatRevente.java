package n7.monopoly.serveur.actions;

import org.springframework.beans.factory.annotation.Autowired;

import n7.monopoly.serveur.entites.Joueur;
import n7.monopoly.serveur.entites.Partie;
import n7.monopoly.serveur.entites.Case;
import n7.monopoly.serveur.entites.RepositoryJoueurs;
import n7.monopoly.serveur.entites.RepositoryParties;
import n7.monopoly.serveur.entites.RepositoryUtilisateurs;
import java.util.List;

import org.springframework.stereotype.Service;

@Service
public class AchatRevente {

    public static class Proposition {
        public String message;
        public int codeAction; 
        public boolean choix; // true si le joueur accepte la proposition, false sinon
        public Proposition(String message, int codeAction, boolean choix) {
            this.message = message;
            this.codeAction = codeAction;
            this.choix = choix;
        }
    }


    private List<Integer> nbCouleursPlateau = List.of(2,3,3,3,3,3,3,2);


    @Autowired
    private RepositoryJoueurs repoJoueurs;

    public Proposition consequenceCase(Long id_partie, long id_joueur) {
        Joueur joueur = (Joueur)repoJoueurs.findById(id_joueur).orElseThrow(() -> new RuntimeException("Joueur non trouvé"));
        Case caseActuelle = joueur.getCaseActuelle();
        if (caseActuelle.getPropriete() == null) {
            return new Proposition("Cette case n'est pas une propriété", -1, false);
        }
        if (caseActuelle.getPossession() != null) {
            if (caseActuelle.getPossession().getJoueur().getId() == joueur.getId()) {
                int couleurActuelle = caseActuelle.getPropriete().getCouleur();
                if (joueur.getNbCouleurs().get(couleurActuelle) == nbCouleursPlateau.get(couleurActuelle)) {
                    if (caseActuelle.getPossession().getNbMaison() < 4) {
                        return propositionAchat(id_joueur, 1);
                    } else if (caseActuelle.getPossession().getNbHotel() < 1) {
                        return propositionAchat(id_joueur, 2);
                    }
                    else {
                        return new Proposition("Vous avez déjà construit un hôtel sur cette propriété", -1, false);
                    }
    
                }
                else {
                    return new Proposition("Voulez-vous hypothéquer cette propriété pour " + caseActuelle.getPropriete().getPrixHypothèque() + " ?", -1, false);
                }
            }
            else {
                return new Proposition("Voulez avez payer le loyer", -1, false);
            }
        }
        else {
            return propositionAchat(id_joueur, 0);
            
        }
        
    }

     


    //On a un numéro pour les actions : 0 pour l'achat, 1 pour la construction de maison, 2 pour la construction d'hôtel
    public Proposition propositionAchat(long id_joueur, int action) {
        Joueur joueur = (Joueur)repoJoueurs.findById(id_joueur).orElseThrow(() -> new RuntimeException("Joueur non trouvé"));
        Case caseActuelle = joueur.getCaseActuelle();

        switch (action) {
            case 0 : 
                if (joueur.getPortefeuille() < caseActuelle.getPropriete().getPrixAchat()) {
                    return new Proposition("Vous n'avez pas assez d'argent pour acheter cette propriété", -1, false);
                }
                else {
                    //Proposer la transaction d'achat
                    return new Proposition("Voulez-vous acheter cette propriété pour " + caseActuelle.getPropriete().getPrixAchat() + " ?", 0, true);
                }
            case 1 : 
                if (joueur.getPortefeuille() < caseActuelle.getPropriete().getPrixAchatBat()) {
                    return new Proposition("Vous n'avez pas assez d'argent pour construire une maison sur cette propriété", -1, false);
                }
                else {
                    //Proposer la transaction de construction de maison
                    return new Proposition("Voulez-vous construire une maison sur cette propriété pour " + caseActuelle.getPropriete().getPrixAchatBat() + " ?", 1, true);
                }
            case 2 : 
                if (joueur.getPortefeuille() < caseActuelle.getPropriete().getPrixAchatBat()) {
                    return new Proposition("Vous n'avez pas assez d'argent pour construire un hôtel sur cette propriété", -1, false);
                }
                else {
                    //Proposer la transaction de construction d'hôtel
                    return new Proposition("Voulez-vous construire un hôtel sur cette propriété pour " + caseActuelle.getPropriete().getPrixAchatBat() + " ?", 2, true);
                }
        }
        return new Proposition("Action non reconnue", -1, false);
    }


}

