package n7.monopoly.serveur.entites;

import java.util.List;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "Cases")
public class Case {
    private String name; 
    private TypeCase type;

    @OneToOne
    private Propriete propriete;

    @OneToMany
    private List<Joueur> joueurs;

    @OneToOne
    private Possession possession;

    @Id @GeneratedValue
    private Long id; 

    @ManyToOne
    private Partie partie;

    private int positionPlateau; 

    public Case() {}

    public Case(String name, TypeCase type) {
        this.name = name;
        this.type = type;
    }

    public Case(String name, TypeCase type, Propriete propriete,Partie partie) {
        this.name = name;
        this.type = type;
        this.propriete = propriete;
        this.partie = partie;
    }

    public String getName() { return name; }
    public TypeCase getType() { return type; }
    public Propriete getPropriete() {return this.propriete;}
    public List<Joueur> getJoueurs() {return this.joueurs;}
    public int getPositionPlateau() { return this.positionPlateau;}
    public Possession getPossession() { return this.possession;}
    public Long getId(){ return this.id;}
    public Partie getPartie() { return this.partie;}

    public void setName(String name) { this.name = name; }
    public void setType(TypeCase type) { this.type = type; }
    public void setPropriete(Propriete p ) {this.propriete = p; }
    public void addJoueur(Joueur j) {this.joueurs.add(j);}
    public void setPositionPlateau(int nb) {
        if (nb < 41) {
            this.positionPlateau = nb;
        }
    }
    public void setPartie(Partie partie) { this.partie = partie;}
}