package n7.monopoly.serveur.entites.services;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import n7.monopoly.serveur.entites.Joueur;
import n7.monopoly.serveur.entites.RepositoryJoueurs;
import n7.monopoly.serveur.entites.Case;
import n7.monopoly.serveur.entites.Possession;

@Service
public class JoueurService {

    @Autowired
    private RepositoryJoueurs joueurRepository;

    @Transactional
    public void addPossession(Long joueurId, Possession possession) {
        Joueur j = joueurRepository.findById(joueurId).orElseThrow();
        j.addPossession(possession);
        joueurRepository.save(j);
    }

    @Transactional
    public void removePossession(Long joueurId, Possession possession) {
        Joueur j = joueurRepository.findById(joueurId).orElseThrow();
        j.removePossession(possession);
        joueurRepository.save(j);
    }

    @Transactional
    public void addInPortefeuille(Long joueurId, int montant) {
        Joueur j = joueurRepository.findById(joueurId).orElseThrow();
        j.addInPortefeuille(montant);
        joueurRepository.save(j);   
    }

    @Transactional
    public void removeFromPortefeuille(Long joueurId, int montant) {
        Joueur j = joueurRepository.findById(joueurId).orElseThrow();
        j.removeFromPortefeuille(montant);
        joueurRepository.save(j);   
    }

    @Transactional
    public void setCaseActuelle(Long joueurId, Case caseActuelle) {
        Joueur j = joueurRepository.findById(joueurId).orElseThrow();
        j.setCaseActuelle(caseActuelle);
        joueurRepository.save(j);
    }

    @Transactional
    public void setTourPrison(Long joueurId, int tourPrison) {
        Joueur j = joueurRepository.findById(joueurId).orElseThrow();
        j.setTourPrison(tourPrison);
        joueurRepository.save(j);
    }

    @Transactional
    public void addDouble(Long joueurId) {
        Joueur j = joueurRepository.findById(joueurId).orElseThrow();
        j.addDouble();
        joueurRepository.save(j);
    }

    @Transactional
    public void resetDouble(Long joueurId) {
        Joueur j = joueurRepository.findById(joueurId).orElseThrow();
        j.resetDouble();
        joueurRepository.save(j);
    }

}