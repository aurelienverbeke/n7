package n7.monopoly.serveur.entites;

import java.util.ArrayList;
import java.util.List;
import java.util.HashMap;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.CascadeType;

@Entity
public class Partie {
    @OneToMany(mappedBy = "partie", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Joueur> joueurs;

    private boolean enCours;

    private int joueurActuel;

    @Id @GeneratedValue
    private Long id;

    @OneToMany(mappedBy = "partie")
    private List<Case> cases;

    @ManyToOne
    private Utilisateur createur;

    // Partie à partir de la liste des joueurs
    public Partie(Utilisateur createur) {
        this.joueurs = new ArrayList<>();
        this.addJoueur(new Joueur(createur, null, this)); 
        this.createur = createur;
        this.enCours = true;
        this.joueurActuel = 0;
        this.cases = new ArrayList<>();
        createur.getParties().add(this);
    } 

    // Créer une nouvelle partie, sans encore de joueurs
    public Partie() {
        this.joueurs = new ArrayList<>(); 
        this.enCours = true; 
        this.joueurActuel = 0; 
        this.cases = new ArrayList<>();
    }

    public List<Joueur> getJoueurs() {return this.joueurs;}
    public boolean isEnCours() {return this.enCours;}
    public int getJoueurActuel() {return this.joueurActuel;}
    public Long getId(){ return this.id;}
    public Utilisateur getCreateur() {
        return createur;
    }
    public List<Case> getCases() {
        return cases;
    }

    public void addJoueur(Joueur joueur) {
        joueurs.add(joueur);
        joueur.setPartie(this);
    }
    public void removeJoueur(Joueur joueur) {
        joueurs.remove(joueur);
    }
    public void setFinPartie() {
        this.enCours = false; 
    }
    public void setJoueurActuel(int joueurActuel) {
        this.joueurActuel = joueurActuel;
    }

    public void setCreateur(Utilisateur createur) {
        this.createur = createur;
    }
    public void setNextJoueur() {
        this.joueurActuel = (this.joueurActuel + 1) % this.joueurs.size();
    }
    public void addCase(Case c) {
        this.cases.add(c);
    }
    public Joueur getJoueurFromId(Long id){
        Joueur joueru_trouve= null;
        for (Joueur j : this.joueurs) {
            if (j.getId() == id) {
                joueru_trouve = j; 
            }
        }
        return joueru_trouve; 
    }
}
