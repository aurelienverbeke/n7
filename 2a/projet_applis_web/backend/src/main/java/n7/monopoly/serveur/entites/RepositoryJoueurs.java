package n7.monopoly.serveur.entites;

import org.springframework.data.jpa.repository.JpaRepository;

public interface RepositoryJoueurs extends JpaRepository<Joueur, Long> {
}