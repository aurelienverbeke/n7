package n7.monopoly.serveur.entites;

import n7.monopoly.serveur.exceptions.OperationImpossibleException;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;

@Entity
public class Possession {
    
    @ManyToOne
    private Joueur joueur;
    @OneToOne
    private Case c;
    private int nbMaison; 
    private int nbHotel;
    private boolean hypotheque;

    @Id @GeneratedValue
    private Long id;

    public Possession() {}

    public Possession(Joueur joueur, Case c) {
        this.joueur = joueur;
        this.c = c;
        this.nbMaison = 0;
        this.nbHotel = 0;
        this.hypotheque = false;
    }

    public Joueur getJoueur() {
        return joueur;
    }
    public Case getCase() {
        return c;
    }
    public int getNbMaison() {
        return nbMaison;
    }
    public int getNbHotel() {
        return nbHotel;
    }
    public boolean isHypotheque() {
        return hypotheque;
    }
    public Long getId(){ return this.id;}
    
    public void addMaison() {
        if (this.joueur.getNbParCouleurs(this.c.getPropriete().getCouleur()) == 3) {
            if (nbMaison < 4) {
                nbMaison++;
            }
            else {
                throw new OperationImpossibleException("Il peut y avoir max 4 maisons sur une propriété");
            }
        }
        else {
            throw new OperationImpossibleException("Il faut toutes les propriétés d'une même couleur pour construire des maisons");
        }
    }

    public void addHotel() {
        if (this.nbMaison == 4) {
            nbMaison = 0;
        }
        else {
            throw new OperationImpossibleException("Il faut 4 maisons pour construire un hôtel");
        }
        nbHotel++;
    } 

    public void removeMaison() {
        if (nbMaison > 0) {
            nbMaison--;
        }
        else {
            throw new OperationImpossibleException("Il n'y a pas de maison à retirer");
        }
    }
    public void removeHotel() {
        if (nbHotel > 0) {
            nbHotel--;
        }
        else {
            throw new OperationImpossibleException("Il n'y a pas d'hôtel à retirer");
        }
    }
    public void hypothequer() {
        if (nbMaison == 0 && nbHotel == 0) {
            hypotheque = true;
        }
        else {
            throw new OperationImpossibleException("Il faut d'abord vendre les maisons et l'hôtel pour hypothéquer la propriété");
        }
    }
    public void deshypothequer() {
        if (hypotheque) {
            hypotheque = false;
        }
        else {
            throw new OperationImpossibleException("La propriété n'est pas hypothéquée");
        }

    }

}