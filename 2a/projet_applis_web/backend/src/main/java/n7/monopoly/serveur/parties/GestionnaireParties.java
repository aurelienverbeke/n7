package n7.monopoly.serveur.parties;

import java.util.HashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import n7.monopoly.serveur.entites.Partie;
import n7.monopoly.serveur.entites.RepositoryParties;
import n7.monopoly.serveur.exceptions.PartieInexistante;

/**
 * Gestionnaire des parties de jeu.
 */
@Service
public class GestionnaireParties {

    /**
     * Repository des parties.
     */
    @Autowired
    private RepositoryParties repositoryParties;

    /**
     * Map des parties en cours, associant l'ID de la partie à son gestionnaire de partie.
     */
    private Map<Long, GestionPartie> parties;

    /**
     * Récupère le gestionnaire de partie associé à l'ID de la partie, ou en crée un nouveau si la partie n'existe pas encore.
     * @param idPartie ID de la partie pour laquelle le gestionnaire de partie doit être récupéré ou créé
     * @return Le gestionnaire de partie associé à l'ID de la partie
     * @throws PartieInexistante Si la partie demandée n'existe pas dans le repository et ne peut pas être créée
     */
    public GestionPartie getPartie(Long idPartie) throws PartieInexistante {
        if (!parties.containsKey(idPartie)) {
            ajouterPartie(idPartie);
        }
        return parties.get(idPartie);
    }

    /**
     * Ajoute une nouvelle partie au gestionnaire.
     * @param idPartie ID de la partie à ajouter
     * @throws PartieInexistante Si la partie demandée n'existe pas dans le repository
     */
    public void ajouterPartie(Long idPartie) throws PartieInexistante {
        Partie partie = repositoryParties.findById(idPartie).orElseThrow(() -> new PartieInexistante());
        parties.put(idPartie, new GestionPartie(partie));
    }

    /**
     * Supprime une partie du gestionnaire.
     * @param idPartie ID de la partie à supprimer
     * @throws PartieInexistante Si la partie demandée n'existe pas dans le gestionnaire
     */
    public void supprimerPartie(Long idPartie) throws PartieInexistante {
        if (!parties.containsKey(idPartie)) {
            throw new PartieInexistante();
        }
        parties.remove(idPartie);
    }

    /**
     * Constructeur par défaut.
     * Initialise une map vide des parties en cours.
     */
    public GestionnaireParties() {
        this.parties = new HashMap<>();
    }
}