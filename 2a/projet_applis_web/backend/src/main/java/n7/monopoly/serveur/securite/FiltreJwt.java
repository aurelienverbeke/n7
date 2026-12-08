package n7.monopoly.serveur.securite;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import n7.monopoly.serveur.entites.RepositoryTokensInvalides;

/**
 * Filtre de sécurité pour les requêtes HTTP, qui intercepte chaque requête pour vérifier la présence d'un token JWT dans l'en-tête d'autorisation.
 */
@Component
public class FiltreJwt extends OncePerRequestFilter {

    /**
     * Dépendance vers le service de gestion des tokens JWT pour extraire les informations du token et valider son authenticité.
     */
    @Autowired
    private ServiceJwt serviceJwt;

    /**
     * Dépendance vers le service de gestion des utilisateurs pour charger les informations de l'utilisateur authentifié.
     */
    @Autowired
    private UserDetailsServicePerso userDetailsService;

    /**
     * Dépendance vers le repository des tokens invalides pour vérifier si le token JWT est toujours valable.
     */
    @Autowired
    private RepositoryTokensInvalides repositoryTokensInvalides;

    /**
     * Intercepte chaque requête HTTP pour vérifier la présence d'un token JWT dans l'en-tête d'autorisation,
     * extraire le nom d'utilisateur du token,
     * charger les détails de l'utilisateur et configurer le contexte de sécurité pour l'authentification.
     * 
     * @param request La requête HTTP entrante
     * @param response La réponse HTTP sortante
     * @param filterChain La chaîne de filtres à exécuter après ce filtre
     * @throws ServletException En cas d'erreur de servlet
     * @throws IOException En cas d'erreur d'entrée/sortie
     */
    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
                                                                                    throws ServletException, IOException {

        // Récupération de l'en-tête d'autorisation de la requête
        String authHeader = request.getHeader("Authorization");

        // Vérification de la présence d'un token JWT dans l'en-tête d'autorisation
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            // Extraction du token JWT de l'en-tête d'autorisation
            String token = authHeader.substring(7);
            String username = serviceJwt.extractUsername(token);

            // Nom d'utilisateur bien extrait du token et token JWT valide
            if (username != null && repositoryTokensInvalides.findByToken(token) == null) {
                // Chargement des détails de l'utilisateur à partir du service de gestion des utilisateurs
                UserDetails userDetails = userDetailsService.loadUserByUsername(username);

                // Création d'un objet d'authentification avec les détails de l'utilisateur et configuration du contexte de sécurité
                UsernamePasswordAuthenticationToken auth = new UsernamePasswordAuthenticationToken(
                                                                userDetails,
                                                                null,
                                                                userDetails.getAuthorities()
                                                            );

                // Configuration du contexte de sécurité avec l'objet d'authentification créé
                SecurityContextHolder.getContext().setAuthentication(auth);
            }
        }

        // Poursuite de la chaîne de filtres pour permettre à la requête d'atteindre le contrôleur approprié
        filterChain.doFilter(request, response);
    }
}