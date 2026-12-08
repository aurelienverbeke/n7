package n7.monopoly.serveur.securite;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import n7.monopoly.serveur.entites.RepositoryUtilisateurs;
import n7.monopoly.serveur.entites.Utilisateur;

/**
 * Service de gestion des détails de l'utilisateur pour Spring Security.
 * Implémente UserDetailsService pour charger les détails de l'utilisateur à partir de la base de données.
 */
@Service
public class UserDetailsServicePerso implements UserDetailsService {

    /**
     * Dépendance vers le repository des utilisateurs pour accéder aux données de l'utilisateur en base de données.
     */
    @Autowired
    private RepositoryUtilisateurs repo;

    /**
     * Charge les détails de l'utilisateur à partir de la base de données en utilisant le nom d'utilisateur (identifiant).
     * 
     * @param username L'identifiant de l'utilisateur à charger
     * @return Les détails de l'utilisateur sous forme d'un objet UserDetails
     * @throws UsernameNotFoundException Si l'utilisateur n'est pas trouvé dans la base de données
     */
    @Override
    public UserDetails loadUserByUsername(String username) {
        Utilisateur user = repo.findByIdentifiant(username);

        if (user == null) {
            // Utilisateur non trouvé
            throw new UsernameNotFoundException("Utilisateur non trouvé : " + username);
        }

        // Construction d'un objet UserDetails à partir des informations de l'entité Utilisateur
        return User.builder()
            .username(user.getIdentifiant())
            .password(user.getMdp())
            .build();
    }
}