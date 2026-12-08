package n7.monopoly.serveur.parties;


import java.util.List;
import java.util.Random;

import org.springframework.beans.factory.annotation.Autowired;

import n7.monopoly.serveur.entites.*;

public class GestionPartie {
    @Autowired
    private RepositoryJoueurs repoJoueurs; 

    @Autowired
    private RepositoryCases repoCases;

    @Autowired
    private RepositoryParties repoParties;

    private Partie partie;
    private List<Joueur> joueurs; // liste des joueurs connectés

    public GestionPartie(Partie partie) {
        this.partie = partie;
    }

    public Partie getPartie() {
        return partie;
    }

    public int lancerDe() {
        Random r = new Random(); 
        return r.nextInt(7)+1; 
    }

    public void payer(Long id_jReceveur, Long id_jPayeur, int montant){
        // pour échange entre 2 joueurs 
        Joueur jReceveur = (Joueur) repoJoueurs.findById(id_jReceveur).orElseThrow(() -> new RuntimeException("Joueur non trouvé"));       
        Joueur jPayeur = (Joueur) repoJoueurs.findById(id_jPayeur).orElseThrow(() -> new RuntimeException("Joueur non trouvé"));       

        jReceveur.addInPortefeuille(montant);
        jPayeur.removeFromPortefeuille(montant);

        repoJoueurs.save(jReceveur);
        repoJoueurs.save(jPayeur);
    }

    public void payer(Long id_jPayeur, int montant){
        // un joueur paye la banque
        Joueur jPayeur = (Joueur) repoJoueurs.findById(id_jPayeur).orElseThrow(() -> new RuntimeException("Joueur non trouvé"));       
        jPayeur.removeFromPortefeuille(montant);
        repoJoueurs.save(jPayeur);
    }

    public void payerLoyer (Long id_jQuiVaPaye, Case c){

        Possession possession= c.getPossession();
        Propriete propriete=c.getPropriete();
        Joueur jReceveur = possession.getJoueur();
        Long id_jReceveur = jReceveur.getId();
        Joueur jQuiPaye = (Joueur) repoJoueurs.findById(id_jQuiVaPaye).orElseThrow(() -> new RuntimeException("Joueur non trouvé")); 
        int nbMaison = possession.getNbMaison();
        int nbHotel = possession.getNbHotel();
        int loyer = 0;
        
        switch (nbMaison) {
            case 0:
                loyer = propriete.getLoyer();
                break;
            case 1:
                loyer = propriete.getLoyer1Maison();
                break;
            case 2:
                loyer = propriete.getLoyer2Maisons();
                break;
            case 3:
                loyer = propriete.getLoyer3Maisons();
                break;
            case 4: 
                if (nbHotel >0){
                    loyer = propriete.getLoyerHotel();
                }else{
                    loyer = propriete.getLoyer4Maisons(); 
                }
                break;
        }
        payer(id_jReceveur, id_jQuiVaPaye, loyer);
    }

    public void gagner(Long id_jReceveur, int montant){
        // joeur reçoit de la banque
        Joueur jReceveur = (Joueur) repoJoueurs.findById(id_jReceveur).orElseThrow(() -> new RuntimeException("Joueur non trouvé"));       
        jReceveur.addInPortefeuille(montant); 
        repoJoueurs.save(jReceveur);
    }

    public boolean verefPrison(Long id_joueur, int de1, int de2){
        // vérifie si le joueur est en prison et gère sa sortie
        Joueur jActuel = (Joueur) repoJoueurs.findById(id_joueur).orElseThrow(() -> new RuntimeException("Joueur non trouvé"));       
        boolean estEnPrison = (jActuel.getTourPrison() > 0);
       if (jActuel.getTourPrison() > 0) {
             if (de1 == de2) {
                jActuel.setTourPrison(0);
                repoJoueurs.save(jActuel);
                estEnPrison = false;
            }
            else {
                jActuel.setTourPrison(jActuel.getTourPrison() + 1);
                // si égal à 3 faut le faire payer et sortir de prison mais annoncer
                if (jActuel.getTourPrison() == 3) {
                    jActuel.removeFromPortefeuille(50); // faire payer 50
                    jActuel.setTourPrison(0);
                    estEnPrison = false;
                }
                repoJoueurs.save(jActuel);
            }
        }
        return estEnPrison;
    }

    public void avancer(Long id_jActuel, int de1, int de2){ 
        Joueur jActuel = (Joueur) repoJoueurs.findById(id_jActuel).orElseThrow(() -> new RuntimeException("Joueur non trouvé"));   
        boolean passageCaseDepart = false;

        if (!verefPrison(id_jActuel, de1, de2)) {
            if (jActuel.getCaseActuelle().getId() + de1 + de2 >= 40) {
                passageCaseDepart = true;
            }
            int nvllePos = (jActuel.getCaseActuelle().getPositionPlateau() + de1 + de2) % 40;
            Case nvllCase = repoCases.findByPositionPlateau(nvllePos).orElseThrow(() -> new RuntimeException("Case non trouvée"));      
            jActuel.setCaseActuelle(nvllCase);
            if (passageCaseDepart) {
                jActuel.addInPortefeuille(200); // ajouter 200 si case départ (considère ID case départ = 0 )
            }
            repoJoueurs.save(jActuel);

            if(de1 == de2){
                if (jActuel.getNbDoubles() == 2) {
                    // envoyer le joueur en prison
                    Case prison = repoCases.findByName("Prison").orElseThrow(() -> new RuntimeException("Case Prison non trouvée"));
                    jActuel.setCaseActuelle(prison);
                    jActuel.setTourPrison(0); 
                    repoJoueurs.save(jActuel);
                }
                else {
                    jActuel.getPartie().setJoueurActuel(jActuel.getPartie().getJoueurActuel());
                    jActuel.addDouble();
                }
                
            }
            else {
                jActuel.getPartie().setNextJoueur();
                jActuel.resetDouble();
            }
        }
    }

    public void tirerCarteChance(Long id_jActuel){
        // on considère qu'on tire une carte chance aléatoire et on applique son effet 
        Joueur jActuel = (Joueur) repoJoueurs.findById(id_jActuel).orElseThrow(() -> new RuntimeException("Joueur non trouvé"));       

        String carteChance = tirerCarteChanceAleatoire(); // méthode à implémenter pour tirer une carte chance aléatoire
        // appliquer effet selon type de carte

      //  swtich (carteChance.getType()) {
           
      //  }
    }

    public String tirerCarteChanceAleatoire(){
        return "0"; 
    }

    public void allerSurCase(Long id_nvllCase, Long id_joueur){
        Joueur jActuel = (Joueur) repoJoueurs.findById(id_joueur).orElseThrow(() -> new RuntimeException("Joueur non trouvé"));   
        Case caseActuelle = jActuel.getCaseActuelle();
        Long id_caseActuelle = caseActuelle.getId();

        if (id_nvllCase < id_caseActuelle) {
            jActuel.addInPortefeuille(200);  // ajouter 200 si case départ (considère ID case départ = 0 )
        }
        Case nvllCase = (Case) repoCases.findById(id_nvllCase).orElseThrow(() -> new RuntimeException("Joueur non trouvé"));       
        jActuel.setCaseActuelle(nvllCase);
        repoJoueurs.save(jActuel);
        }

}

