package n7.monopoly.serveur.entites;

import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;

import n7.monopoly.serveur.exceptions.*;

import jakarta.persistence.ElementCollection;

@Entity
public class Joueur {

    @ManyToOne
    private Utilisateur utilisateur;
    
    private int portefeuille;

    @ManyToOne
    private Case caseActuelle;

    @ManyToOne
    private Partie partie;

    @OneToMany
    private List<Possession> possessions;
    private int tourPrison; 

    private int nbDoubles;

    @ElementCollection
    private List<Integer> nbCouleurs;

    @Id @GeneratedValue
    private Long id;

    public Joueur() {}

    public Joueur(Utilisateur utilisateur, Case caseActuelle, Partie partie) {
        this.utilisateur = utilisateur;
        this.portefeuille = 1496; // valeur par défaut ? 
        this.caseActuelle = caseActuelle; // direct départ ? 
        this.partie = partie;
        this.possessions = new ArrayList<>();
        this.tourPrison = 0;
        this.nbDoubles = 0;
        this.nbCouleurs = new ArrayList<>();
    }

    public Utilisateur getUtilisateur() { return utilisateur;}
    public int getPortefeuille() { return portefeuille;}
    public Case getCaseActuelle() { return caseActuelle;}
    public Partie getPartie() { return partie;}
    public List<Possession> getPossessions() { return possessions;}
    public int getTourPrison() { return tourPrison;}    
    public int getNbDoubles() { return nbDoubles;}
    public List<Integer> getNbCouleurs() { return nbCouleurs;}
    public int getNbParCouleurs(int couleur) {
        return this.nbCouleurs.get(couleur); 
    }
    public Long getId(){ return this.id;}

    public void addPossession(Possession possession) {
        possessions.add(possession);
    }
    public void removePossession(Possession possession) {
        possessions.remove(possession);
    }
    public void addInPortefeuille(int montant) {
        if (montant < 0) {
            throw new IllegalArgumentException("Le montant doit être positif.");
        }
        this.portefeuille += montant;
    }
    public void removeFromPortefeuille(int montant) {
        if (montant < 0) {
            throw new IllegalArgumentException("Le montant doit être positif.");
        }
        else if (montant > this.portefeuille) {
            throw new SoldeInsuffisantException(this.portefeuille, montant);
        }
        else{
            this.portefeuille -= montant;
        }
        
    }
    public void setCaseActuelle(Case caseActuelle) {
        if (this.tourPrison > 0) {
            throw new OperationImpossibleException("Le joueur est en prison et ne peut pas se déplacer.");
        }
        else {
            this.caseActuelle = caseActuelle;
        }   
    }
    
    public void setTourPrison(int tourPrison) {
        this.tourPrison = tourPrison;
    }
    public void addDouble() {
        this.nbDoubles += 1;
    }
    public void resetDouble() {
        this.nbDoubles = 0;
    }
   
    public void setPartie(Partie partie) {
        this.partie = partie;
    }

}