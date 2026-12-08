package n7.monopoly.serveur.entites;

import java.util.Map;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.OneToOne;

@Entity
public class Propriete {
    private String nom; 
    private int couleur; 
    private int prixAchat;
    private int prixAchatBat;
    private int loyer;
    private int loyer1Maison;
    private int loyer2Maisons;
    private int loyer3Maisons;
    private int loyer4Maisons;
    private int loyerHotel;
    private int prixHypothèque;

    @Id @GeneratedValue
    private Long id;

    @OneToOne
    private Case c;

    public Propriete() {}
    
    public Propriete(String nom, int couleur, int prixAchat, int prixAchatBat, int loyer, int loyer1Maison, int loyer2Maisons, int loyer3Maisons, int loyer4Maisons, int loyerHotel, int prixHypothèque,Case c) {
        this.nom = nom;
        this.couleur = couleur;
        this.prixAchat = prixAchat;
        this.prixAchatBat = prixAchatBat;
        this.loyer = loyer;
        this.loyer1Maison = loyer1Maison;
        this.loyer2Maisons = loyer2Maisons;
        this.loyer3Maisons = loyer3Maisons;
        this.loyer4Maisons = loyer4Maisons;
        this.loyerHotel = loyerHotel;
        this.prixHypothèque = prixHypothèque;
        this.c = c;
    }

    public String getNom() { return nom; }
    public int getCouleur() { return couleur; }
    public int getPrixAchat() { return prixAchat; }
    public int getPrixAchatBat() { return prixAchatBat; }
    public int getLoyer() {return loyer;}
    public int getLoyer1Maison() { return loyer1Maison; }
    public int getLoyer2Maisons() { return loyer2Maisons; }
    public int getLoyer3Maisons() { return loyer3Maisons; }
    public int getLoyer4Maisons() { return loyer4Maisons; }
    public int getLoyerHotel() { return loyerHotel; }
    public int getPrixHypothèque() { return prixHypothèque; }
    public Case getCase() { return c; }
    public Long getId(){ return this.id;}

    // Je les ai mis mais techniquement ils vont pas changer dons jsp si c'est vraiment nécessaire
    public void setNom(String nom) { this.nom = nom; }
    public void setCouleur(int couleur) { this.couleur = couleur; }
    public void setPrixAchat(int prixAchat) { this.prixAchat = prixAchat; }
    public void setPrixAchatBat(int prixAchatBat) { this.prixAchatBat = prixAchatBat; }
    public void setLoyer(int loyer) { this.loyer = loyer; }
    public void setLoyer1Maison(int loyer1Maison) { this.loyer1Maison = loyer1Maison; }
    public void setLoyer2Maisons(int loyer2Maisons) { this.loyer2Maisons = loyer2Maisons; }
    public void setLoyer3Maisons(int loyer3Maisons) { this.loyer3Maisons = loyer3Maisons; }
    public void setLoyer4Maisons(int loyer4Maisons) { this.loyer4Maisons = loyer4Maisons; }
    public void setLoyerHotel(int loyerHotel) { this.loyerHotel = loyerHotel; }
    public void setPrixHypothèque(int prixHypothèque) { this.prixHypothèque = prixHypothèque; } 

    
}