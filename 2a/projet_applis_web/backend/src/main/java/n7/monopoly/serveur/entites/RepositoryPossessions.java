package n7.monopoly.serveur.entites;

import org.springframework.data.jpa.repository.JpaRepository;

public interface RepositoryPossessions extends JpaRepository<Possession, Long> {
}