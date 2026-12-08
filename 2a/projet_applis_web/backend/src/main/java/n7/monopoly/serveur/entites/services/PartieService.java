package n7.monopoly.serveur.entites.services;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import n7.monopoly.serveur.entites.*; 


@Service
public class PartieService {

    @Autowired
    private RepositoryParties partieRepository;

    @Transactional
    public void addJoueur(Long partieId, Joueur joueur) {
        Partie p = partieRepository.findById(partieId).orElseThrow();
        p.addJoueur(joueur);
        partieRepository.save(p);
    }

    @Transactional
    public void removeJoueur(Long partieId, Joueur joueur) {
        Partie p = partieRepository.findById(partieId).orElseThrow();
        p.removeJoueur(joueur);
        partieRepository.save(p);
    }

    @Transactional
    public void setFinPartie(Long partieId) {
        Partie p = partieRepository.findById(partieId).orElseThrow();
        p.setFinPartie();
        partieRepository.save(p);
    }

    @Transactional
    public void setJoueurActuel(Long partieId, int joueurActuel) {
        Partie p = partieRepository.findById(partieId).orElseThrow();
        p.setJoueurActuel(joueurActuel);
        partieRepository.save(p);
    }

    @Transactional
    public void setCreateur(Long partieId, Utilisateur createur) {
        Partie p = partieRepository.findById(partieId).orElseThrow();
        p.setCreateur(createur);
        partieRepository.save(p);
    }

    @Transactional
    public void setNextJoueur(Long partieId) {
        Partie p = partieRepository.findById(partieId).orElseThrow();
        p.setNextJoueur();
        partieRepository.save(p);
    }

}