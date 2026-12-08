package n7.monopoly.serveur.parties;

import java.util.HashMap;
import java.util.Map;
import java.util.ArrayList;
import java.util.List; 


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.SendTo; 
import org.springframework.stereotype.Controller;

import n7.monopoly.serveur.actions.AchatRevente;
import n7.monopoly.serveur.entites.*;
import n7.monopoly.serveur.ws.*;
import n7.monopoly.serveur.exceptions.*;


/**
 * Gère la logique de la partie et les échanges par websocket
 */
@Controller
public class ControleurPartie {

    @Autowired
    private GestionnaireParties gestionnaireParties;


    @Autowired
    private AchatRevente achatReventeService;

   
// maj_propriétés (à qui elle appartient/nb de maison/hotel) --> OK 
// maj_case --> OK
// lancer_de --> OK
// joueur_actuel --> OK
// prison --> OK
// possibilite_achat --> OK
// payement_loyer --> OK

// achat maison que quand  on est sur la case 
   /*@MessageMapping("/partie/{idPartie}/piocheChance/{idJoueur}")
    public void piocheChance(@DestinationVariable Long idPartie, @DestinationVariable Long idJoueur) {
        CarteChanceCdc carteChance =List gestionnaireParties.getPartie(idPartie).piocherCarteChance();
        // Traiter la carte Chance et mettre à jour l'état de la partie en conséquence
        

        // Envoi des données mises à jour via les websockets
        envoyerDonneesWebSockets(idPartie, TypeDonneesWebSockets.CARTE_CHANCE, new DonneesCarteChance(carteChance));
    }*/

    @MessageMapping("/partie/{idPartie}/joueur_actuel/{idJoueur}")
    public void joueur_actuel(@DestinationVariable Long idPartie, @DestinationVariable Long idJoueur) {
        try{
            int numero_j_actuel = gestionnaireParties.getPartie(idPartie).getPartie().getJoueurActuel(); 
            Joueur j = gestionnaireParties.getPartie(idPartie).getPartie().getJoueurs().get(numero_j_actuel);
            envoyerDonneesWebSockets(idPartie, TypeDonneesWebSockets.JOUEUR, new DonneesJoueur(j.getId(),j.getUtilisateur().getNom()));
        } catch (PartieInexistante e){
            System.err.println("pleurer");
        }
        
    }

    @MessageMapping("/partie/{idPartie}/tour_prison/{idJoueur}{tourPrison}")
    public void tour_prison(@DestinationVariable Long idPartie, @DestinationVariable Long idJoueur, int tourPrison) {
        //try{
            //int numero_j_actuel = gestionnaireParties.getPartie(idPartie).getPartie().getJoueurActuel(); 
            //Joueur j = gestionnaireParties.getPartie(idPartie).getPartie().getJoueurs().get(numero_j_actuel);
            envoyerDonneesWebSockets(idPartie, TypeDonneesWebSockets.PRISON, new DonneesTourPrison(idJoueur, tourPrison));
        //} catch (PartieInexistante e){
            //System.err.println("pleurer bcp");
        //}
    }

    @MessageMapping("/partie/{idPartie}/maj_possession/{idPossession}{nbMaison}{nbHotel}{idJoueurProprietaire}")  
    public void maj_possession(@DestinationVariable Long idPartie, @DestinationVariable int idPossession, int nbMaison, int nbHotel, Long idJoueurProprietaire){
        envoyerDonneesWebSockets(idPartie, TypeDonneesWebSockets.PROPRIETE, new DonneesPossession(idPossession, nbMaison, nbHotel, idJoueurProprietaire));
    }

    @MessageMapping("/partie/{idPartie}/payementLoyer/{idCase}/{montant}")
    public void payementLoyer(@DestinationVariable Long idPartie, @DestinationVariable Long idJoueurPayant, @DestinationVariable Long idJoueurReceveur, @DestinationVariable int montant)  {
       envoyerDonneesWebSockets(idPartie, TypeDonneesWebSockets.LOYER, new DonneesLoyer(idJoueurPayant, idJoueurReceveur, montant));

    }


    /**
     * Mise à jour des portefeuilles des joueurs
     * @param idPartie ID de la partie pour laquelle les portefeuilles doivent être mis à jour
     */
    public void mettreAJourPortefeuilles(Long idPartie) throws PartieInexistante{
        Map<Long, Integer> portefeuilles = new HashMap<>();

        for (Joueur joueur : gestionnaireParties.getPartie(idPartie).getPartie().getJoueurs()) {
            portefeuilles.put(joueur.getId(), joueur.getPortefeuille());
        }

        // Envoi des données mises à jour via les websockets
        envoyerDonneesWebSockets(idPartie, TypeDonneesWebSockets.PORTEFEUILLES, new DonneesPortefeuilles(portefeuilles));
    }

    @MessageMapping("/partie/{idPartie}/valeur_de/{de1}{de2}")
    public void valeur_de(@DestinationVariable Long idPartie, @DestinationVariable int de1, @DestinationVariable int de2){
        envoyerDonneesWebSockets(idPartie, TypeDonneesWebSockets.DE, new DonneesDe(de1,de2));
    }

    @MessageMapping("/partie/{idPartie}/maj_case/{idJoueur}/{numeroCase}")
    public void maj_case(@DestinationVariable Long idPartie, 
                    @DestinationVariable Long idJoueur,
                    @DestinationVariable int numeroCase) {
            envoyerDonneesWebSockets(idPartie, TypeDonneesWebSockets.CASE, new DonneesCase(idJoueur, numeroCase));
                    }  


    @MessageMapping("/partie/{idPartie}/evaluer_case/{idJoueur}")
    public void evaluer_case(@DestinationVariable Long idPartie, 
                           @DestinationVariable Long idJoueur) {
        AchatRevente.Proposition prop = achatReventeService.consequenceCase(idPartie, idJoueur);
        envoyerDonneesWebSockets(idPartie, TypeDonneesWebSockets.POSSIBILITE, new DonneesPossibilite(idJoueur, prop.message, prop.codeAction, prop.choix));
                           }
                           
    @MessageMapping("/partie/{idPartie}/reponseAchat/{idJoueur}/{codeAction}/{choix}")
    public void reponseAchat(@DestinationVariable Long idPartie,
                                @DestinationVariable Long idJoueur,
                                @DestinationVariable int codeAction,
                                @DestinationVariable boolean choix) {
        if (choix) {
            try {
                mettreAJourPortefeuilles(idPartie);
            } catch (PartieInexistante e) {
                // Gérer l'exception
            }
        }
        else{

        }
                                }

    @MessageMapping("/partie/{idPartie}/joueur/{idJoueur}/possessions")
    public void possessions(@DestinationVariable Long idPartie, @DestinationVariable Long idJoueur){
        Map<Integer,String> dico_couleur = new HashMap<>(); 
        dico_couleur.put(1,"#864a18"); 
        dico_couleur.put(2,"#85929b"); 
        dico_couleur.put(3,"#89657f"); 
        dico_couleur.put(4,"#e08f60"); 
        dico_couleur.put(5,"#ea6661"); 
        dico_couleur.put(6,"#efc76f"); 
        dico_couleur.put(7,"#90ae96"); 
        dico_couleur.put(8,"#60789c"); 
        Joueur j = null; 
        try{ 
            j = gestionnaireParties.getPartie(idPartie).getPartie().getJoueurFromId(idJoueur);
        } catch (PartieInexistante e){
            System.err.println("pleurer");
        }
        List<Possession> poss = j.getPossessions();
        List<String> noms = new ArrayList<>();
        List<String> couleurs = new ArrayList<>();
        for (Possession p : poss){
            String nom = p.getCase().getName();
            int couleur_int = p.getCase().getPropriete().getCouleur();
            String couleur = dico_couleur.get(couleur_int); 
            noms.add(nom); 
            couleurs.add(couleur); 
        } 
        envoyerDonneesWebSockets(idPartie, idJoueur, TypeDonneesWebSockets.POSSESSIONS, new DonneesPossessions(noms,couleurs));
    }

    /**
     * Envoi des données via les websockets à tous les clients connectés à la partie, en fonction du type de données et des données associées
     * @param type Type des données échangées
     * @param donnees Données associées
     * @return Les données envoyées via les websockets
     */
    @SendTo("/topic/partie/{idPartie}/joueur/{idJoueur}")
    private DonneesWebSockets envoyerDonneesWebSockets( Long idPartie, Long idJoueur, TypeDonneesWebSockets type, DonneesGeneriques donnees) {
        DonneesWebSockets donneesWebSockets = new DonneesWebSockets(type, donnees);
        
        return donneesWebSockets;
    }
    

    /**
     * Envoi des données via les websockets à tous les clients connectés à la partie, en fonction du type de données et des données associées
     * @param type Type des données échangées
     * @param donnees Données associées
     * @return Les données envoyées via les websockets
     */
    @SendTo("/topic/partie/{idPartie}")
    private DonneesWebSockets envoyerDonneesWebSockets( Long idPartie, TypeDonneesWebSockets type, DonneesGeneriques donnees) {
        DonneesWebSockets donneesWebSockets = new DonneesWebSockets(type, donnees);
        
        return donneesWebSockets;
    }
}