package n7.monopoly.serveur.entites;

import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;

@Entity
public class Utilisateur {


    private String nom; 
    @Id
    private String identifiant;
    private String mdp;

    @OneToMany(mappedBy = "createur")
    private List<Partie> parties = new ArrayList<>();

    @OneToMany(mappedBy = "utilisateur")
    private List<Joueur> joueurs = new ArrayList<>();

    public Utilisateur() {}

    public Utilisateur(String nom, String identifiant, String mdp) {
        this.nom = nom;
        this.identifiant = identifiant;
        this.mdp = mdp;
        this.joueurs = new ArrayList<>();
        this.parties = new ArrayList<>();
    }

    public String getNom() {
        return nom;
    }
    public String getIdentifiant() {
        return identifiant;
    }
    public String getMdp() {
        return mdp;
    }
    public List<Joueur> getJoueurs() {
        return joueurs;
    }
    public void ajouterJoueur(Joueur joueur) {
        joueurs.add(joueur);
    }
    public List<Partie> getParties() {
        return parties;
    }
}