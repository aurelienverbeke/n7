# Echéance 2 : 14 avril

**Tâches effectuées** :

## Gestion complète de l'authentification

L'authentification est gérée grâce à des jetons JWT (*JSON Web Tokens*) temporaires à durée limitée.

On distingue trois actions :
- Création de compte : hachage du mot de passe et ajout à la base de données
- Connexion : génération d'un jeton JWT
- Déconnexion : invalidation du token sur la fin de sa période de validité

Pour intégrer ces actions, on ajoute un service supplémentaire à la chaîne de traitement initiale de *Spring Security* qui vérifie que chaque requête est faite avec un jeton valide (hors requêtes de connexion et création de compte bien entendu). Si le jeton n'est pas valide, la requête est tout simplement refusée.

## Gestion de la logique de jeu
    Avancée sur le gestion de la logique du jeu : 
        - Gestion des échanges de monnaie
        - Gestion des lancés de dés et avancée sur le plateau selon les cas (prison ou non)
        - Gestion de la vente / achat de terrain et de maisons / hotels. 

    On sépare les appels à la base de donnée de la logistique de jeu. On utilise une classe qui s'occupe de gérer les requêtes à la BDD et une autre qui gérera la logique de jeud et les web sockets. 
    Pour l'échange de donnée via les web sockets, on utiliera une interface avec 2 champs : type et sous classe en fonction du type. Cela permetra de n'avoir qu'un seul type de classe à échanger et évite de devoir inférer son type côté client à partir des champs du JSON.

    