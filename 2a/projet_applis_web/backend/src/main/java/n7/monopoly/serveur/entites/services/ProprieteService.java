package n7.monopoly.serveur.entites.services;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import n7.monopoly.serveur.entites.*; 


@Service
public class ProprieteService {
    
    @Autowired
    private RepositoryProprietes proprieteRepository;

    @Transactional
    public void setNom(Long proprieteId, String nom) {
        Propriete p = proprieteRepository.findById(proprieteId).orElseThrow();
        p.setNom(nom);
        proprieteRepository.save(p);
    }

    @Transactional
    public void setCouleur(Long proprieteId, int couleur) {
        Propriete p = proprieteRepository.findById(proprieteId).orElseThrow();
        p.setCouleur(couleur);
        proprieteRepository.save(p);    
    }

    @Transactional
    public void setPrixAchat(Long proprieteId, int prixAchat) {
        Propriete p = proprieteRepository.findById(proprieteId).orElseThrow();
        p.setPrixAchat(prixAchat);
        proprieteRepository.save(p);    
    }

    @Transactional
    public void setPrixAchatBat(Long proprieteId, int prixAchatBat) {
        Propriete p = proprieteRepository.findById(proprieteId).orElseThrow();
        p.setPrixAchatBat(prixAchatBat);
        proprieteRepository.save(p);
    }

    @Transactional
    public void setLoyer(Long proprieteId, int loyer) {
        Propriete p = proprieteRepository.findById(proprieteId).orElseThrow();
        p.setLoyer(loyer);
        proprieteRepository.save(p);    
    }

    @Transactional
    public void setLoyer1Maison(Long proprieteId, int loyer1Maison) {
        Propriete p = proprieteRepository.findById(proprieteId).orElseThrow();
        p.setLoyer1Maison(loyer1Maison);
        proprieteRepository.save(p);    
    }

    @Transactional
    public void setLoyer2Maisons(Long proprieteId, int loyer2Maisons) {
        Propriete p = proprieteRepository.findById(proprieteId).orElseThrow();
        p.setLoyer2Maisons(loyer2Maisons);
        proprieteRepository.save(p);
    }

    @Transactional
    public void setLoyer3Maisons(Long proprieteId, int loyer3Maisons) {
        Propriete p = proprieteRepository.findById(proprieteId).orElseThrow();
        p.setLoyer3Maisons(loyer3Maisons);
        proprieteRepository.save(p);
    }

    @Transactional
    public void setLoyer4Maisons(Long proprieteId, int loyer4Maisons) {
        Propriete p = proprieteRepository.findById(proprieteId).orElseThrow();
        p.setLoyer4Maisons(loyer4Maisons);
        proprieteRepository.save(p);
    }

    @Transactional
    public void setLoyerHotel(Long proprieteId, int loyerHotel) {
        Propriete p = proprieteRepository.findById(proprieteId).orElseThrow();
        p.setLoyerHotel(loyerHotel);
        proprieteRepository.save(p);    
    }

    @Transactional
    public void setPrixHypothèque(Long proprieteId, int prixHypothèque) {
        Propriete p = proprieteRepository.findById(proprieteId).orElseThrow();
        p.setPrixHypothèque(prixHypothèque);
        proprieteRepository.save(p);   
    }

}