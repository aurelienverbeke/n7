# 1- Sujet

**Sujet 1 : Comparaison de stratégies de rapatriement de données scientifiques depuis un essaim de nanosatellites.**

Comparaison de stratégies de rapatriement de données scientifiques depuis un essaim de nanosatellites.

Dans un essaim de nanosatellites, les satellites réalisent des observations scientifiques qu’ils doivent transmettre à la station terrestre pour être exploitées. On peut considérer plusieurs stratégies de rapatriement des données :

- chaque satellite retransmet directement ses données à la station lorsqu’il se trouve en visibilité ;
- certains nanosatellites sont dotés de moyens de communication plus puissants (débit supérieur) et servent de relais de communication pour les autres membres de l’essaim ;
- ou tout autre proposition cohérente.


Nous cherchons à comparer ces stratégies de communication en termes de volume de données maximum transmissible à la station terrestre, redondance du système et consommation énergétique.

Les hypothèses du problème sont les suivantes :

- les nanosatellites peuvent communiquer entre eux jusqu’à une certaine portée (40 km) ;
    
- les transmissions à l’intérieur de l’essaim sont sensiblement moins coûteuses énergétiquement que les transmissions avec la station terrestre ;
    
- les traces de mobilité de l’essaim sont disponibles sur Moodle.
    

Objectifs de l’étude :

- Modéliser la situation en faisant des hypothèses raisonnables sur les valeurs à utiliser ;
- Proposer des stratégies de communication ou des variantes des stratégies énoncées ci-dessus ;
- Utiliser des métriques pertinentes pour comparer les stratégies de communication entre elles.


# 2- Travail à réaliser

Le projet est découpé en plusieurs tâches :

  

1. **Première tache : Synthèse des mécanismes spécifiques au projet. (séance 1)**

Cette première étape, est une étude bibliographique des projets antérieurs et documentations techniques. Cette étape permettra de préciser les objectifs de la démo.

  

**2-Deuxième tache : Définition d’un scénario d’étude et sa validation (séances 2-4)**

Etudier l’architecture protocolaire à mettre en œuvre ainsi que les fonctionnalités à apporter aux niveaux des différentes entités pour pouvoir gérer plus efficacement la QoS dans le réseau.

  

Doivent être illustrés sur ce scénario :

- Les mécanismes de différentiation des services, en fonction de la nature de l’application et du niveau
- Les mécanismes de partage de charge (utilisation des serveurs les plus proches, répartition de la charge sur l’ensemble des routeurs d’interconnexion,…)

  

Une validation du scénario précédera la mise en place de la plateforme.

  

**3-Troisième tache : Mise en œuvre du scénario et démonstration (séances 5-7)**

Les scénarios et les choix de configuration montrant l’intérêt de la démo (choix de types d’applications, valeurs des paramètres, répartition entre flux,…) seront laissés à l’appréciation de chaque groupe. Chaque groupe doit présenter sa démo ainsi qu’une synthèse du projet.

(Une présentation de 15 minutes par groupe et un rapport d’une dizaine de pages au maximum).

  

### Notation du projet

Ce projet sera noté sur trois niveaux :

- Une note globale de l’ensemble du projet sanctionne le degré d’avancement global et l’intérêt de la démo.
- Une note par groupe sanctionnant le degré d’achèvement du projet et le taux de réussite du groupe à présenter ses résultats aux autres groupes.
- Une note individuelle fondée sur le suivi du projet et les différentes démos/présentations.

  

Les compétences que nous cherchons à valider par ce projet sont:

- Analyser un problème
- Formaliser un problème
- Faire un état de l'art et comparer sa solution à celles de l'état de l'art
- Savoir présenter les enjeux scientifiques /techniques
- Savoir présenter les choix conceptuels/techniques et les outils à disposition
- Identifier les paramètres clés et les métriques adaptées à l’évaluation
- Evaluer les performances de la solution proposée et analyser les résultats
- Identifier les limitations de son travail ainsi que des perspectives
- Savoir illustrer les éléments clés de son travail au travers d’une démo

### Outils disponibles

Tous les outils open source peuvent être installés.

### Documentation disponible

- Moodle
- Internet.