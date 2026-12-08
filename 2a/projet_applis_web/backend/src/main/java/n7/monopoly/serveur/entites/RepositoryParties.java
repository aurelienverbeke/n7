package n7.monopoly.serveur.entites;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface RepositoryParties extends JpaRepository<Partie, Long> {
        List<Partie> findByCreateurIdentifiant(String identifiant);
}