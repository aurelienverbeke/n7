package n7.monopoly.serveur.auth;

import java.util.Date;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.servlet.http.HttpServletRequest;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import n7.monopoly.serveur.entites.RepositoryTokensInvalides;
import n7.monopoly.serveur.entites.RepositoryUtilisateurs;
import n7.monopoly.serveur.entites.TokenInvalide;
import n7.monopoly.serveur.entites.Utilisateur;
import n7.monopoly.serveur.securite.ServiceJwt;

/**
 * Contrôleur REST pour l'authentification des utilisateurs, qui gère les endpoints pour la connexion, la déconnexion et la création de compte.
 */
@RestController
@RequestMapping("/auth")
public class Authentification {
    /**
     * Dépendance vers le repository des utilisateurs pour vérifier les identifiants et créer de nouveaux comptes.
     */
    @Autowired
    private RepositoryUtilisateurs repositoryUtilisateurs;

    /**
     * Dépendance vers le repository des tokens invalides pour stocker les tokens JWT invalidés lors de la déconnexion.
     */
    @Autowired
    private RepositoryTokensInvalides repositoryTokensInvalides;

    /**
     * Nombre de tours de hachage pour le mot de passe, injecté depuis les variables d'environnement.
     */
    @Value("${FORCE_HASH_MDP}")
    private int forceHashMdp;

    /**
     * Dépendance vers le service JWT pour la génération et la validation des tokens.
     */
    @Autowired
    private ServiceJwt serviceJwt;

    /**
     * Gère la connexion d'un utilisateur en vérifiant ses identifiants et en générant un token JWT.
     * @param parametres Les paramètres de connexion
     * @return Une réponse HTTP avec le token JWT ou un message d'erreur
     */
    @PostMapping("/connexion")
    public ResponseEntity<String> connexion(@RequestBody ParametresConnexion parametres) {
        // Vérifier que l'utilisateur existe
        if (repositoryUtilisateurs.findByIdentifiant(parametres.identifiant) == null) {
            return ResponseEntity.badRequest().body("Identifiant incorrect");
        }
        
        // Vérifier que le mot de passe est correct
        Utilisateur utilisateur = repositoryUtilisateurs.findByIdentifiant(parametres.identifiant);
        BCryptPasswordEncoder encodeur = new BCryptPasswordEncoder(forceHashMdp);
        if (!encodeur.matches(parametres.mdp, utilisateur.getMdp())) {
            return ResponseEntity.badRequest().body("Mot de passe incorrect");
        }
        
        // Tout est bon, on génère un token JWT pour l'utilisateur et on le retourne dans la réponse
        String token = serviceJwt.generateToken(utilisateur.getIdentifiant());
        return ResponseEntity.ok(token);
    }

    /**
     * Invalide le token JWT en le stockant dans la base de données des tokens invalides.
     * @param requete La requête HTTP contenant le token JWT à invalider
     * @return Une réponse HTTP indiquant le succès ou l'échec de l'opération de déconnexion
     */
    @GetMapping("/deconnexion")
    public ResponseEntity<String> deconnexion(HttpServletRequest requete) {
        String token = serviceJwt.getTokenFromRequest(requete);

        if (token != null) {
            Date expiration = serviceJwt.getExpirationFromToken(token);
            if (expiration.before(new Date())) {
                return ResponseEntity.badRequest().body("Token déjà expiré");
            }
            repositoryTokensInvalides.save(new TokenInvalide(token, serviceJwt.getExpirationFromToken(token)));
            return ResponseEntity.ok("Déconnexion réussie");
        }
        else {
            return ResponseEntity.badRequest().body("Token manquant");
        }
    }

    /**
     * Crée un nouveau compte utilisateur.
     * @param parametres Les paramètres de création de compte
     * @return Une réponse HTTP indiquant le succès ou l'échec de l'opération
     */
    @PostMapping("/creer-compte")
    public ResponseEntity<String> creerCompte(@RequestBody ParametresCreationCompte parametres) {
        // Vérifier que l'utilisateur n'existe pas déjà
        if (repositoryUtilisateurs.findByIdentifiant(parametres.identifiant) != null) {
            return ResponseEntity.badRequest().body("Identifiant déjà utilisé");
        }

        System.out.println("Création du compte pour " + parametres.nom + " avec l'identifiant " + parametres.identifiant);

        BCryptPasswordEncoder encodeur = new BCryptPasswordEncoder(forceHashMdp);
        String hashMdp = encodeur.encode(parametres.mdp);

        Utilisateur utilisateur = new Utilisateur(parametres.nom, parametres.identifiant, hashMdp);
        repositoryUtilisateurs.save(utilisateur);
        return ResponseEntity.ok("Compte créé avec succès");
    }
}