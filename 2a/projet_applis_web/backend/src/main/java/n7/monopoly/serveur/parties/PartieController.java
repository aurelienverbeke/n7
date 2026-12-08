package n7.monopoly.serveur.parties;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import jakarta.servlet.http.HttpServletRequest;
import n7.monopoly.serveur.entites.Joueur;
import n7.monopoly.serveur.entites.Partie;
import n7.monopoly.serveur.entites.RepositoryParties;
import n7.monopoly.serveur.entites.RepositoryUtilisateurs;
import n7.monopoly.serveur.entites.Utilisateur;
import n7.monopoly.serveur.securite.ServiceJwt;
import n7.monopoly.serveur.ws.DonneesPartie;

import java.util.Optional;

import org.springframework.http.ResponseEntity;


@RestController
@RequestMapping("/partie") 
public class PartieController {

    @Autowired
    private RepositoryParties repoParties;

    @Autowired
    private RepositoryUtilisateurs repoUtilisateurs;

    @Autowired
    private ServiceJwt serviceJwt;

    @Autowired
    private GestionnaireParties gestionnaireParties;

    @PostMapping("/creer")
    public ResponseEntity<Long> creerPartie(HttpServletRequest request){
        Utilisateur utilisateur = (Utilisateur) repoUtilisateurs.findByIdentifiant(serviceJwt.getUsernameFromRequest(request));
        Partie partie = new Partie(utilisateur);
        repoParties.save(partie);
        return ResponseEntity.ok(partie.getId());

    }

    @PostMapping("/rejoindre")
    public ResponseEntity<Void> rejoindrePartie(@RequestParam("id_partie") long id_partie, HttpServletRequest request){
        Utilisateur utilisateur = (Utilisateur) repoUtilisateurs.findByIdentifiant(serviceJwt.getUsernameFromRequest(request));
        
        Optional<Partie> optionalPartie = repoParties.findById(id_partie);

        // Vérifier si la partie existe
        if (!optionalPartie.isPresent()) {
            return ResponseEntity.notFound().build();
        }
        Partie partie = optionalPartie.get();

        Joueur joueur = new Joueur(utilisateur, null, partie);

        partie.addJoueur(joueur);
        repoParties.save(partie);

        return ResponseEntity.ok().build();
    }

    @PostMapping("/quitter")
    public ResponseEntity<Void> quitterPartie(@RequestParam("id_partie") long id_partie, HttpServletRequest request){
        Utilisateur utilisateur = (Utilisateur) repoUtilisateurs.findByIdentifiant(serviceJwt.getUsernameFromRequest(request));

        Optional<Partie> optionalPartie = repoParties.findById(id_partie);

        // Vérifier si la partie existe
        if (!optionalPartie.isPresent()) {
            return ResponseEntity.notFound().build();
        }
        Partie partie = optionalPartie.get();

        List<Joueur> joueurs = partie.getJoueurs();

        for (Joueur joueur : joueurs) {
            if (joueur.getUtilisateur().getIdentifiant().equals(utilisateur.getIdentifiant())) {
                // L'utilisateur est dans la partie, on peut continuer

                partie.removeJoueur(joueur);

                if (joueurs.size() == 0) {
                    partie.setFinPartie();
                }
                else if (partie.getCreateur().getIdentifiant().equals(utilisateur.getIdentifiant())) {
                    Utilisateur createur = joueurs.get(1).getUtilisateur();            
                    partie.setCreateur(createur);
                }
                
                repoParties.save(partie);

                return ResponseEntity.ok().build();
            }
        }

        // L'utilisateur n'est pas dans la partie, on peut retourner une réponse d'erreur
        return ResponseEntity.badRequest().build();
    }

    @PostMapping("/supprimer")
    public ResponseEntity<Void> supprimerPartie(@RequestParam("id_partie") long id_partie, HttpServletRequest request){
        String identifiantUtilisateur = serviceJwt.getUsernameFromRequest(request);

        Optional<Partie> optionalPartie = repoParties.findById(id_partie);

        // Vérifier si la partie existe
        if (!optionalPartie.isPresent()) {
            return ResponseEntity.notFound().build();
        }
        Partie partie = optionalPartie.get();

        // Vérifier si l'utilisateur est le créateur de la partie
        if (partie.getCreateur().getIdentifiant().equals(identifiantUtilisateur)) {
             repoParties.deleteById(id_partie);
        }

        return ResponseEntity.ok().build();
    }

    @GetMapping("/lister")
    public ResponseEntity<List<DonneesPartieJoueur>> listerParties(HttpServletRequest request){
        Utilisateur utilisateur = (Utilisateur) repoUtilisateurs.findByIdentifiant(serviceJwt.getUsernameFromRequest(request));

        List<Partie> parties = repoParties.findByCreateurIdentifiant(utilisateur.getIdentifiant());
        List<DonneesPartieJoueur> donneesPartiesJoueur = new ArrayList<>(parties.size());
        
        for(Partie partie : parties){
            List<Joueur> joueurs = partie.getJoueurs();

            for (Joueur joueur : joueurs) {
                if (joueur.getUtilisateur().getIdentifiant().equals(utilisateur.getIdentifiant())) {
                    donneesPartiesJoueur.add(new DonneesPartieJoueur(partie.getId(), partie.getJoueurs().size(), joueur.getPortefeuille(), partie.isEnCours()));
                    System.out.println("Partie id: " + partie.getId() + ", nb joueurs: " + partie.getJoueurs().size() + ", portefeuille: " + joueur.getPortefeuille() + ", en cours: " + partie.isEnCours());
                    break;
                }
            }
        }

        return ResponseEntity.ok(donneesPartiesJoueur);
    }
}   