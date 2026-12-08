package n7.monopoly.serveur.entites;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

public interface RepositoryCases extends JpaRepository<Case, Long> {
    Optional<Case> findByName(String name);
    Optional<Case> findByPositionPlateau(int position);
}