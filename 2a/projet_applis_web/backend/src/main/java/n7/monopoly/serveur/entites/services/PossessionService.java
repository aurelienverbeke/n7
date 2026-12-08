package n7.monopoly.serveur.entites.services;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import n7.monopoly.serveur.entites.*; 


@Service
public class PossessionService {
    
    @Autowired
    private RepositoryPossessions possessionRepository;

    @Transactional
    public void addMaison(Long possessionId) {
        Possession p = possessionRepository.findById(possessionId).orElseThrow();
        p.addMaison();
        possessionRepository.save(p);
    }

    @Transactional
    public void addHotel(Long possessionId) {
        Possession p = possessionRepository.findById(possessionId).orElseThrow();
        p.addHotel();
        possessionRepository.save(p);
    }

    @Transactional
    public void hypothequer(Long possessionId) {
        Possession p = possessionRepository.findById(possessionId).orElseThrow();
        p.hypothequer();
        possessionRepository.save(p);
    }

    @Transactional
    public void deshypothequer(Long possessionId) {
        Possession p = possessionRepository.findById(possessionId).orElseThrow();
        p.deshypothequer();
        possessionRepository.save(p);   
    }
}