package n7.monopoly.serveur.entites;

import org.springframework.data.jpa.repository.JpaRepository;

public interface RepositoryTokensInvalides extends JpaRepository<TokenInvalide, Long> {
        TokenInvalide findByToken(String token);
}