# Microservices Spring Boot / Spring Cloud

Projet réalisé à partir de l'exercice du cours (Dre KIE Victoire, 2024-2025) :
API REST `product-service`, découverte de services (Eureka), API Gateway,
configuration centralisée (Spring Cloud Config) et sécurisation (OAuth2/JWT + SSL/TLS).

**Versions :** Java 17 · Spring Boot 4.2.0 · Spring Cloud 2026.0.0 (dernières versions stables).

## Architecture

| Module            | Port              | Rôle                                                                |
|-------------------|-------------------|---------------------------------------------------------------------|
| `eureka-server`   | 8761              | Service Discovery : registre des microservices                     |
| `config-server`   | 8888              | Configuration centralisée (fichiers dans `config-repo/`)           |
| `product-service` | 8081 (HTTPS 8443) | API REST des produits, client Eureka et client Config              |
| `api-gateway`     | 9090              | Point d'entrée unique : routage, load balancing, sécurité JWT      |
| Keycloak          | 8080              | Serveur d'authentification (Docker, realm `myrealm`)               |

```
client ──► api-gateway :9090 ──(JWT valide ?)──► lb://product-service ──► product-service :8081
                │                                        ▲                       │
                └── vérifie le jeton auprès de Keycloak  │ résolu via Eureka     └── lit sa config
                    :8080/realms/myrealm                 eureka-server :8761         config-server :8888
```

## Ouvrir dans IntelliJ IDEA

`File → Open` → choisir le dossier `Micro-service-springBoot` (ou le `pom.xml` racine).
IntelliJ importe les 4 modules Maven. Si un bandeau « Load Maven Project » apparaît, cliquez dessus.

## Lancer le projet

Démarrer dans cet ordre (via la classe `*Application` de chaque module dans IntelliJ, ou en ligne de commande) :

```bash
./mvnw clean package                 # compile les 4 modules
java -jar eureka-server/target/eureka-server-0.0.1-SNAPSHOT.jar
java -jar config-server/target/config-server-0.0.1-SNAPSHOT.jar
java -jar product-service/target/product-service-0.0.1-SNAPSHOT.jar
java -jar api-gateway/target/api-gateway-0.0.1-SNAPSHOT.jar
docker compose up -d                 # Keycloak (pour les appels authentifiés via la gateway)
```

## Tester

**product-service en direct (sans sécurité) :**

- http://localhost:8081/products → tous les produits
- http://localhost:8081/products/1 → le produit d'ID 1
- http://localhost:8081/actuator/health → état du service (Actuator)
- http://localhost:8081/actuator/info → valeurs lues depuis le config-server

**Eureka et Config :**

- http://localhost:8761 → tableau de bord Eureka (PRODUCT-SERVICE et API-GATEWAY doivent apparaître)
- http://localhost:8888/product-service/default → configuration servie au product-service

**Via la gateway (route protégée par JWT) :**

```bash
# Sans jeton → 401 Unauthorized
curl -i http://localhost:9090/products

# Obtenir un jeton auprès de Keycloak (utilisateur de test user1 / password)
TOKEN=$(curl -s -X POST http://localhost:8080/realms/myrealm/protocol/openid-connect/token \
  -d grant_type=password -d client_id=product-client \
  -d username=user1 -d password=password | sed -E 's/.*"access_token":"([^"]+)".*/\1/')

# Avec jeton → 200 + liste des produits
curl -H "Authorization: Bearer $TOKEN" http://localhost:9090/products
curl -H "Authorization: Bearer $TOKEN" http://localhost:9090/product-service/products   # route automatique (discovery locator)
```

Routes de la gateway : http://localhost:9090/actuator/gateway/routes

**HTTPS (profil `ssl`) :** arrêter d'abord le product-service normal (le port 8081 est réutilisé), puis :

```bash
java -jar product-service/target/product-service-0.0.1-SNAPSHOT.jar --spring.profiles.active=ssl
curl -k https://localhost:8443/products     # HTTPS (certificat auto-signé)
curl -i http://localhost:8081/products      # → 302 redirection vers https://localhost:8443/products
```

Dans IntelliJ : `Run → Edit Configurations → Active profiles : ssl`.

## Écarts par rapport au cours (et pourquoi)

Le cours cite Spring Boot 3.1. Avec les versions actuelles, certains éléments ont changé :

| Dans le cours | Dans ce projet | Raison |
|---|---|---|
| `spring-boot-starter-web` | `spring-boot-starter-webmvc` | Renommé dans Spring Boot 4 (même rôle : API REST) |
| `@EnableEurekaClient` | rien d'obligatoire (`@EnableDiscoveryClient` facultatif) | Annotation supprimée depuis Spring Cloud 2022 : la dépendance eureka-client suffit |
| `spring-cloud-starter-gateway` | `spring-cloud-starter-gateway-server-webflux` | Nouveau nom de l'artefact |
| `spring.cloud.gateway.routes` | `spring.cloud.gateway.server.webflux.routes` | Nouveau préfixe des propriétés |
| `spring-cloud-starter-oauth2` | `spring-boot-starter-security-oauth2-resource-server` | L'ancien starter n'existe plus |
| Routes `/users/**` → 8081, `/orders/**` → 8082 | Route `/products/**` → `lb://product-service` | Seul product-service existe ; `lb://` passe par Eureka et répartit la charge |
| `bootstrap.yml` + `spring.cloud.config.uri` | `spring.config.import=optional:configserver:...` | `bootstrap.yml` est désactivé par défaut depuis Spring Cloud 2020 |
| Config Server sur un dépôt Git | Fichiers locaux (profil `native`) | `https://github.com/votre-repo/config` n'existe pas ; la variante Git est en commentaire dans `config-server/.../application.yml` |
| `http.authorizeExchange()...and()...` | Syntaxe lambda `authorizeExchange(ex -> ...)` | `.and()` supprimé dans Spring Security 7 |
| `addAdditionalTomcatConnectors` | `addAdditionalConnectors` + contrainte `CONFIDENTIAL` | Renommé dans Spring Boot 4 ; sans la contrainte, Tomcat ne redirige pas vers HTTPS |
| Connecteur HTTP sur 8080 | Connecteur HTTP sur 8081 | 8080 est déjà pris par Keycloak |
| Gateway (port non précisé) | 9090 | Évite le conflit avec Keycloak (8080) |

Le fichier `product-service/src/main/resources/keystore.p12` est un certificat **auto-signé de développement**
(mot de passe `changeit`, comme dans le cours). Il a été généré avec :

```bash
keytool -genkeypair -alias product-service -keyalg RSA -keysize 2048 -storetype PKCS12 \
  -keystore keystore.p12 -storepass changeit -validity 3650 \
  -dname "CN=localhost" -ext "SAN=dns:localhost,ip:127.0.0.1"
```
