package n7.monopoly.serveur.entites;

import java.util.Date;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;

@Entity
public class TokenInvalide {
    @Id
    private String token;
    
    private Date expiration;

    public TokenInvalide() {}

    public TokenInvalide(String token, Date expiration) {
        this.token = token;
        this.expiration = expiration;
    }

    public String getToken() { return this.token; }
    public Date getExpiration() { return this.expiration; }
}