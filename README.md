# Plateforme Clubs & Événements étudiants — Microservices Spring Boot

Mini-projet **Développement Avancé** (ING-A2-GL, 2026-2027) — sujet libre.

Une plateforme où les responsables de clubs créent des événements, où les étudiants s'inscrivent,
et où chacun reçoit des notifications.

## 1. Architecture

```
                      Client (Postman / IntelliJ HTTP)
                                   |
                                   v
                  +-----------------------------------+
                  |  api-gateway :8888                |   valide le JWT
                  |  Spring Cloud Gateway             |   -> en-têtes X-User-Id / X-User-Role
                  +-----------------------------------+
                                   | (routage dynamique via Eureka)
   +-------------+-----------+-----+------+---------------+----------------+
   |             |           |            |               |                |
auth-service  club-service  event-service  registration-   feed-service   notification-
   :8081         :8082         :8083       service :8084   :8085 (WebFlux)  service :8086
 login/JWT     clubs,        événements    inscriptions    fil d'actu       notifications
               membres       (+ contrat)   (+ contrat)     réactif / SSE
                                |               |                              ^
                                |  REST         | REST                         |
                                +<--------------+                              |
                                |                                              |
                       Kafka: event-created ----------------------------------->|
                       Kafka: registration-created / registration-cancelled --->|

   discovery-server (Eureka) :8761  <- tous les services s'y enregistrent
   Kafka :9092 (docker-compose)
```

| Service | Port | Rôle | Techno |
|---|---|---|---|
| discovery-server | 8761 | Annuaire des services | Eureka Server |
| api-gateway | 8888 | Point d'entrée unique + validation JWT | Spring Cloud Gateway |
| auth-service | 8081 | Inscription, login, génération du JWT (rôles) | Spring Web, JPA/H2, JJWT, BCrypt |
| club-service | 8082 | Clubs, approbation, adhésions | Spring Web, JPA/H2 |
| event-service | 8083 | Événements, **producteur** Kafka `event-created`, **producteur du contrat** | Spring Web, JPA/H2, Kafka, Spring Cloud Contract |
| registration-service | 8084 | Inscriptions, **producteur** Kafka, **consommateur du contrat** | Spring Web, JPA/H2, Kafka |
| notification-service | 8086 | **Consommateur** Kafka, stocke les notifications | Spring Web, JPA/H2, Kafka |
| feed-service | 8085 | Fil d'actualité **réactif** + flux temps réel (SSE) | Spring WebFlux |

### Rôles (dans le JWT)

| Rôle | Peut faire |
|---|---|
| `ADMIN` | Approuver un club, voir les clubs en attente, supprimer un événement |
| `CLUB_MANAGER` | Proposer un club, créer/supprimer **les événements de son club**, voir les membres de son club |
| `STUDENT` | Rejoindre un club, s'inscrire / se désinscrire d'un événement, lire ses notifications |

Comptes de démo : `admin / admin123`, `manager1 / manager123`, `student1 / student123`.
Un nouvel utilisateur créé via `/auth/register` est toujours `STUDENT`.

### Règles métier

- Un étudiant ne peut pas s'inscrire deux fois au même événement.
- Un événement ne peut pas dépasser sa capacité.
- Un `CLUB_MANAGER` ne peut créer un événement que dans **son** club, et seulement si le club est approuvé.
- Annuler une inscription libère la place et publie un événement.

## 2. Exigences de la prof → où les trouver

| Exigence | Où |
|---|---|
| Minimum 3 microservices | 6 microservices métier (auth, club, event, registration, notification, feed) |
| 1 Gateway + 1 Discovery | `api-gateway` + `discovery-server` |
| JWT obligatoire | `auth-service` génère le token (rôle + id), `api-gateway/JwtAuthFilter` le valide |
| Communication asynchrone obligatoire | Kafka : `event-created`, `registration-created`, `registration-cancelled` |
| 1 service en WebFlux | `feed-service` (`Flux`, `Mono`, `WebClient`, SSE) |
| 1 test de contrat | `event-service/src/test/resources/contracts/get_event_by_id.groovy` (producteur) + `registration-service/.../EventClientContractTest` (consommateur) |

Communication synchrone en plus : `event-service → club-service` et `registration-service → event-service` (RestTemplate `@LoadBalanced`),
`feed-service → event-service / club-service` (WebClient `@LoadBalanced`).

## 3. Prérequis

- JDK 21, Maven, IntelliJ IDEA
- Docker Desktop (pour Kafka)
- Git + compte GitHub
- Lombok : dans IntelliJ, activer *Settings → Build → Compiler → Annotation Processors → Enable annotation processing*

## 4. Étape 0 — Création du repo GitHub (à faire ensemble, 10 min)

**Personne A** (propriétaire du repo) :

1. Sur GitHub : *New repository* → nom `club-events-platform` → **Private** → ne rien cocher (pas de README) → *Create*.
2. *Settings → Collaborators → Add people* → ajouter le GitHub de la personne B.
3. Dans le dossier du projet (celui qui contient ce README) :

```bash
git init
git add pom.xml .gitignore docker-compose.yml README.md requests.http
git commit -m "chore: structure du projet (pom agregateur, docker-compose, README)"
git branch -M main
git remote add origin https://github.com/<A>/club-events-platform.git
git push -u origin main
```

**Personne B** :

```bash
git clone https://github.com/<A>/club-events-platform.git
cd club-events-platform
```

Règles de travail :
- On ne pousse **jamais** directement sur `main` : une branche par personne + Pull Request relue par l'autre.
- Messages de commit clairs : `feat(auth): login + JWT`, `fix(event): ...`, `test(contract): ...`.
- Chacun committe **ses propres modules** (le prof peut regarder l'historique GitHub).
- Le `pom.xml` racine liste tous les modules : tant que tout n'est pas fusionné, construire un module à la fois
  (`cd event-service && mvn clean install`) et non pas à la racine.

## 5. Répartition du travail

Tous les modules sont fournis dans le dossier du projet. Chacun **ajoute ses modules à sa branche, les lit,
les lance et les comprend** (vous devrez les expliquer à l'oral), puis ouvre sa Pull Request.

### Personne A — Infrastructure, sécurité, clubs et événements, contrat (côté producteur)

Branche : `feat/infra-auth-clubs-events`

| # | Étape | Modules / fichiers | À vérifier |
|---|---|---|---|
| A1 | Annuaire Eureka | `discovery-server` | Dashboard sur http://localhost:8761 |
| A2 | Service d'authentification | `auth-service` (`AppUser`, `JwtService`, `AuthController`, `AuthConfig`) | `POST /auth/login` renvoie un token ; décoder le token sur jwt.io : `role` et `uid` présents |
| A3 | Gateway + filtre JWT | `api-gateway` (`JwtAuthFilter`, `application.yml`) | Sans token → **401** ; avec token → la requête passe ; le même `jwt.secret` que auth-service |
| A4 | Gestion des clubs | `club-service` (`Club`, `Membership`, `ClubController`) | Création par manager → approbation par admin → adhésion étudiant |
| A5 | Gestion des événements | `event-service` (`Event`, `EventController`, `EventPublisher`) | Création d'un événement : appel à club-service + message Kafka dans les logs |
| A6 | Contrat (producteur) | `contracts/get_event_by_id.groovy`, `BaseClass`, plugin dans le `pom.xml` | `cd event-service && mvn clean install` → test généré OK + stubs dans `target/stubs` |

Commits conseillés : un par étape (`feat(discovery): ...`, `feat(auth): ...`, etc.).
Quand A6 est fini : **prévenir B** pour qu'il puisse lancer le test de contrat consommateur.

### Personne B — Messagerie asynchrone, inscriptions, réactif, contrat (côté consommateur), démo

Branche : `feat/messaging-feed`

| # | Étape | Modules / fichiers | À vérifier |
|---|---|---|---|
| B1 | Kafka | `docker-compose.yml` → `docker compose up -d` | `docker ps` montre le conteneur `kafka` |
| B2 | Inscriptions | `registration-service` (`Registration`, `EventClient`, `RegistrationController`) | Inscription OK, doublon → 409, événement complet → 409 |
| B3 | Producteur Kafka | `RegistrationPublisher` | Log « Message publié sur registration-created » |
| B4 | Notifications (consommateur) | `notification-service` (`NotificationListener`, `KafkaTopicsConfig`, `NotificationController`) | Log `NOTIFICATION [user=3] ...` + `GET /notifications` |
| B5 | Service réactif | `feed-service` (`FeedService`, `FeedController`) | `GET /feed/events` et `GET /feed/stream` (flux continu) |
| B6 | Contrat (consommateur) | `EventClientContractTest` | `cd registration-service && mvn test` (après `mvn clean install` d'event-service) |
| B7 | Scénario de démo | `requests.http` | Les 20 requêtes passent dans l'ordre |

### Étapes communes (à la fin)

| # | Étape |
|---|---|
| C1 | Fusionner les deux Pull Requests dans `main` (une relecture chacun) |
| C2 | À la racine : `mvn clean install` (construit tout et exécute le contrat) |
| C3 | Lancer tous les services et dérouler `requests.http` ensemble |
| C4 | Compléter ce README avec des captures (dashboard Eureka, logs Kafka, Postman) |
| C5 | Répéter la démo de 3 minutes (voir §8) |

Points de synchronisation :
1. **Après A3** : B peut tester via la gateway (sinon directement sur les ports des services).
2. **Après A6** : B peut exécuter le test de contrat.
3. **Après A5 + B2** : test d'intégration complet.

## 6. Lancer le projet

```bash
docker compose up -d          # Kafka sur le port 9092
```

Puis démarrer dans IntelliJ (chaque module : `Application` → Run, ou `mvn spring-boot:run`) :

1. `discovery-server` (attendre que http://localhost:8761 réponde)
2. `auth-service`, `club-service`, `event-service`, `registration-service`, `notification-service`, `feed-service`
3. `api-gateway`

Attendre ~30 secondes que tout apparaisse dans Eureka avant le premier appel via la gateway.

Toutes les requêtes passent par `http://localhost:8888/<nom-du-service>/...`. Exemples :

```bash
# Login
curl -X POST http://localhost:8888/auth-service/auth/login -H "Content-Type: application/json" -d "{\"username\":\"student1\",\"password\":\"student123\"}"

# Liste des clubs (avec le token reçu)
curl http://localhost:8888/club-service/clubs -H "Authorization: Bearer <token>"
```

Le plus simple : ouvrir `requests.http` dans IntelliJ (les tokens sont mémorisés automatiquement),
ou l'importer dans Postman.

Consoles H2 (par service) : `http://localhost:<port>/h2-console`, URL JDBC affichée dans les logs au démarrage.

## 7. Test de contrat (Spring Cloud Contract)

1. **Producteur** : `cd event-service && mvn clean install`
   - lit `src/test/resources/contracts/get_event_by_id.groovy`
   - génère un test JUnit (qui hérite de `BaseClass`) et vérifie que `GET /events/1` respecte le contrat
   - produit les stubs (`target/stubs`) et les installe dans le dépôt Maven local (`~/.m2`)
2. **Consommateur** : `cd registration-service && mvn test`
   - `@AutoConfigureStubRunner` démarre un stub WireMock sur le port 8090 à partir du jar de stubs
   - `EventClient` est testé **sans** démarrer event-service

Si le contrat change (nouveau champ, etc.), refaire le `mvn clean install` côté producteur puis relancer le test côté consommateur.

## 8. Démo de 3 minutes (suggestion)

1. Eureka : montrer les services enregistrés.
2. Appel sans token → 401. Login `manager1` → token.
3. Le manager crée un événement → log Kafka côté `event-service` et `notification-service`.
4. Login `student1` → inscription → confirmation en notification pour l'étudiant **et** pour le manager.
5. Même inscription → 409. Étudiant qui crée un événement → 403.
6. `feed-service` : `/feed/events` puis `/feed/stream` (flux qui se rafraîchit).
7. Terminal : `mvn test` côté registration-service (contrat vert).

## 9. Dépannage

| Symptôme | Piste |
|---|---|
| Erreurs `cannot find symbol` sur getters/setters | Lombok : activer l'annotation processing dans IntelliJ, puis *Build → Rebuild Project* |
| `release version 21 not supported` | Project SDK et Maven JDK doivent être en 21 |
| 404/503 via la gateway juste après le démarrage | Attendre l'enregistrement Eureka (~30 s), le nom dans l'URL est celui de `spring.application.name` |
| 401 partout | Token absent/expiré (durée 1 h) ou `jwt.secret` différent entre `auth-service` et `api-gateway` |
| 403 | Mauvais rôle (ex. un `STUDENT` qui crée un événement) |
| Pas de notification | Kafka non démarré (`docker ps`) ; les services ne plantent pas, ils loguent « Échec de publication Kafka » |
| Le test de contrat ne trouve pas les stubs | Lancer d'abord `mvn clean install` dans `event-service` ; vérifier `groupId=tn.tp.dev`, `artifactId=event-service` |
| Erreur sur `spring-cloud-contract-maven-plugin` | Utiliser la version de plugin générée par start.spring.io pour Spring Cloud `2023.0.3` (propriété `spring-cloud-contract.version` dans `event-service/pom.xml`) |
| Port déjà utilisé | Arrêter l'ancien processus ou changer `server.port` |

## 10. Limites connues et améliorations possibles (bonus pour la note)

- **Sécurité** : les services métier font confiance aux en-têtes `X-User-*` posés par la gateway ; ils ne doivent pas être
  exposés directement (en production : réseau privé / Docker network). Amélioration : valider aussi le JWT dans chaque service.
- Vérification de capacité non atomique (deux inscriptions simultanées au dernier siège) : à protéger par un verrou ou une contrainte.
- Bases H2 en mémoire : passer à MySQL/PostgreSQL (une base par service) dans `docker-compose.yml`.
- Dockerfile par service + tout lancer avec `docker compose up`.
- Swagger/OpenAPI, validation des entrées (`@Valid`), pagination, tests unitaires supplémentaires, Resilience4j (circuit breaker).
- Notifications ciblées aux membres d'un club (appel à `club-service` depuis `notification-service`).
