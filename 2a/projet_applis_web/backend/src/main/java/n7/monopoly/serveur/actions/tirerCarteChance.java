package n7.monopoly.serveur.actions;

import org.springframework.beans.factory.annotation.Autowired;
import n7.monopoly.serveur.entites.Joueur;
import n7.monopoly.serveur.entites.Case;
import n7.monopoly.serveur.chance.CarteChance;

import java.util.List;

public class tirerCarteChance {

    private List<CarteChance> cartesChance;
    private int avanceePioche; 

    public CarteChance tirerCarteChance() {
       if (avanceePioche >= cartesChance.size()) {
            avanceePioche = 0; // réinitialiser la pioche si on a tiré toutes les cartes
        }
        else {
            avanceePioche++; 
        }
        return cartesChance.get(avanceePioche);
    }

    public void appliquerEffet(CarteChance carte, Long Id_jActuel) {
            switch (carte.getType()) {
                case 1: // avancer
                    // Fonction Garance
                    break;
                case 2: // payer
                    // Logique pour faire payer le joueur
                    break;
                case 3: // recevoir
                    // Logique pour faire recevoir de l'argent au joueur
                    break;
                case 4: // aller en prison
                    // Logique pour envoyer le joueur en prison
                    break;
                default:
                    throw new IllegalArgumentException("Type de carte inconnu : " + carte.getType());
            }
    }
}