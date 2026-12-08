package n7.monopoly.serveur.securite;

import java.util.Date;

import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.MalformedJwtException;
import io.jsonwebtoken.security.Keys;
import jakarta.servlet.http.HttpServletRequest;

/**
 * Service de gestion des tokens JWT pour l'authentification.
 * Fournit des méthodes pour générer et extraire des informations des tokens JWT.
 */
@Service
public class ServiceJwt {

    /**
     * Clé secrète utilisée pour signer les tokens JWT, injectée depuis les variables d'environnement.
     */
    //@Value("${SECRET}")
    //private String secret;

    /**
     * Clé secrète générée à partir du secret utilisée dans la génération et la validation des tokens JWT.
     */
    private SecretKey secretKey;

    /**
     * Constructeur du service JWT, qui initialise la clé secrète à partir de la valeur injectée du secret.
     */
    public ServiceJwt(@Value("${SECRET}") String secret) {
        secretKey = Keys.hmacShaKeyFor(secret.getBytes());
    }

    /**
     * Génère un token JWT pour un nom d'utilisateur donné, avec une durée de validité de 24 heures.
     * 
     * @param username Le nom d'utilisateur pour lequel générer le token
     * @return Le token JWT généré
     */
    public String generateToken(String username) {
        return Jwts.builder()
            .subject(username)
            .issuedAt(new Date())
            .expiration(new Date(System.currentTimeMillis() + 86400000)) // 24 heures
            .signWith(secretKey) // Utilisation de la clé secrète pour signer le token
            .compact();
    }

    /**
     * Extrait le nom d'utilisateur d'un token JWT.
     * 
     * @param token Le token JWT à analyser
     * @return Le nom d'utilisateur extrait du token
     */
    public String extractUsername(String token) {
        try {
            return Jwts.parser()
                .verifyWith(secretKey) // Utilisation de la même clé secrète pour vérifier le token
                .build()
                .parseSignedClaims(token)
                .getPayload()
                .getSubject();
        } catch (MalformedJwtException e) {
            // Le token n'a pas la bonne forme
            return null;
        }
    }   

    /**
     * Extrait la date d'expiration d'un token JWT.
     * @param token
     * @return La date d'expiration du token JWT
     */
    public Date getExpirationFromToken(String token) {
        return new Date(Jwts.parser()
            .verifyWith(secretKey)
            .build()
            .parseSignedClaims(token)
            .getPayload()
            .getExpiration().getTime());
    }

    /**
     * Extrait le token JWT de l'en-tête d'une requête HTTP.
     * 
     * @param request La requête HTTP contenant le token JWT dans l'en-tête "Authorization"
     * @return Le token JWT extrait de l'en-tête
     */
    public String getTokenFromRequest(HttpServletRequest request) {
        String bearerToken = request.getHeader("Authorization");
        if (bearerToken != null && bearerToken.startsWith("Bearer ")) {
            return bearerToken.substring(7);
        }
        return null;
    }

    /**
     * Extrait le nom d'utilisateur du token JWT présent dans l'en-tête de la requête HTTP.
     * @param request La requête HTTP contenant le token JWT dans l'en-tête "Authorization
     * @return Le nom d'utilisateur extrait du token JWT, ou null si le token est absent ou invalide
     */
    public String getUsernameFromRequest(HttpServletRequest request) {
        String token = getTokenFromRequest(request);
        if (token != null) {
            return extractUsername(token);
        }
        return null;
    }
}