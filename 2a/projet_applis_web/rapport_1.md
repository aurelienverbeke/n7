# Echéance 1 : 1er avril

**Tâches effectuées** :

- Tout le monde :
    * Structure de la base de données
- Aurélien :
    * Ebauche du front
- Noah :
    * Mise au propre de la structure de la base de données
- Prune :
    * Ecriture des classes correspondant aux entités de la base de données

**Choix du front :**

On utilise Svelte pour sa rapidité (c'est un framework compilé) et sa réactivité native qui nous évitera les appels au DOM à la main.

**Structure de la base de données au moment du rapport :**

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