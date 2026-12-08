package n7.monopoly.serveur.entites;

import org.springframework.data.jpa.repository.JpaRepository;

public interface RepositoryUtilisateurs extends JpaRepository<Utilisateur, Long> {
        Utilisateur findByIdentifiant(String identifiant);
}