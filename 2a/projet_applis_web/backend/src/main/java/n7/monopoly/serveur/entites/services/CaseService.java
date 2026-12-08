package n7.monopoly.serveur.entites.services;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import n7.monopoly.serveur.entites.Case;
import n7.monopoly.serveur.entites.Propriete;
import n7.monopoly.serveur.entites.Joueur;
import n7.monopoly.serveur.entites.RepositoryCases;
import n7.monopoly.serveur.entites.TypeCase;


@Service
public class CaseService {

    @Autowired
    private RepositoryCases caseRepository;

    @Transactional
    public void setName(Long caseId, String name) {
        Case c = caseRepository.findById(caseId).orElseThrow();
        c.setName(name);
        caseRepository.save(c);
    }

    @Transactional
    public void setType(Long caseId, TypeCase type) {
        Case c = caseRepository.findById(caseId).orElseThrow();
        c.setType(type);
        caseRepository.save(c);
    }

    @Transactional
    public void setPropriete(Long caseId, Propriete propriete) {
        Case c = caseRepository.findById(caseId).orElseThrow();
        c.setPropriete(propriete);
        caseRepository.save(c);
    }

    @Transactional
    public void addJoueur(Long caseId, Joueur joueur) {
        Case c = caseRepository.findById(caseId).orElseThrow();
        c.addJoueur(joueur);
        caseRepository.save(c);
    }

    @Transactional
    public void setPositionPlateau(Long caseId, int position) {
        Case c = caseRepository.findById(caseId).orElseThrow();
        c.setPositionPlateau(position);
        caseRepository.save(c);
    }




}
