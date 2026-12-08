Coucouuuuu c'est notre petit projet 🤗

Nous c'est :

- Noah BACCON
- Prune MAMALET
- Aurélien VERBEKE
- Garance WERNER--GUYADER

# Structure

Toute la partie intéressante est dans `src/main/`.

Dans `backend/src/main/java/n7/monopoly/serveur/`, on retrouve les classes Java et le *back*.

Dans `frontend/src`, on retrouve le *front*.

Voici la première architecture réalisée pour le projet : 

```mermaid
erDiagram
    UTILISATEURS ||--o{ JOUEURS : "OneToMany"
    PARTIES ||--o{ JOUEURS : "OneToMany"
    JOUEURS ||--o{ POSSESSIONS : "OneToMany"
    POSSESSIONS ||--|| CASES : "OneToOne"
    SESSIONS ||--o{ PARTIES : "OneToMany"
    JOUEURS ||--|| SESSIONS : "OneToOne"
    CASES ||--o{ JOUEURS : "OneToMany"
    CASES ||--|| PROPRIETES : "OneToOne"

    UTILISATEURS {
        int idUtilisateur PK
        string nom
        string user
        string mdp
    }

    JOUEURS {
        int idJoueur PK
        int idUtilisateur FK
        int idPartie FK
        int idSession FK
        int idCase FK
        int portefeuille
        int tourPrison
        string pseudo
    }

    PARTIES {
        int idPartie PK
        int idSession FK
        bool etat
        int idJoueurSuivant FK
    }

    SESSIONS {
        int idSession PK
        datetime dateCreation
    }

    POSSESSIONS {
        int idPossession PK
        int idJoueur FK
        int idCase FK
        int nbMaison
        int nbHotel
        bool hypotheque
    }

    CASES {
        int idCase PK
        int idPropriete FK
        string nomCase
        Type type
    }

    PROPRIETES {
        int idPropriete PK
        int idCase FK
        int prix
        int prixAchatMaison
        int prixAchatHotel
        int prixHypotheque
        enum prixPassage
        int couleur
    }
```

# Compilation et lancement

Pour compiler, il suffit de lancer `compiler.sh`. Le script utilise Java 21 automatiquement.
Cela crée le servlet `serveur.war` dans `target/`.

Pour déployer sur Apache Tomcat, on peut utiliser le script `deployer.sh`. Il s'assure que Tomcat est "installé" en vérifiant que la variable `TOMCAT_HOME` est bien positionnée, puis déplace le `serveur.war` dans Tomcat.

Pour lancer un serveur de test en particulier utile lors du développement, il suffit de lancer `dev.sh`, le site est ouvert sur `http://[machine]:8080/`
