# Plateforme Clubs & Événements étudiants — Microservices Spring Boot

Mini-projet **Développement Avancé** (ING-A2-GL, 2026-2027) .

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


##  Lancer le projet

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

