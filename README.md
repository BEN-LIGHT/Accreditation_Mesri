# DGRI Accreditations Backend

Backend Spring Boot pour la gestion des accreditations DGRI (CampusFaso).

Squelette aligné sur **sotraco** (structure, sécurité JWT Keycloak, emails) avec le **proxy SMS** de **backend-suivi-boursiers**.

## Prérequis

- Java 21
- Maven 3.9+
- PostgreSQL (ou H2 en profil `test`)
- Accès Keycloak CampusFaso
- Clé API SMS proxy (optionnelle en dev)

## Démarrage rapide

```bash
cp .env.example .env.local
# Éditer .env.local (DB, Keycloak, MAIL_PASSWORD, SMS API key)

./mvnw spring-boot:run
```

- API : `http://localhost:8083/service/api/dgri`
- Swagger : `http://localhost:8083/service/api/dgri/swagger-ui.html`
- Health : `http://localhost:8083/service/api/dgri/api/v1/health`

## Configuration

| Domaine | Variables / propriétés |
|---------|------------------------|
| Base de données | `SPRING_DATASOURCE_*` |
| Keycloak JWT | `KEYCLOAK_ISSUER_URI`, client `campusfaso-dgri-accreditations` |
| Keycloak Admin | `KEYCLOAK_ADMIN_*` (création utilisateurs) |
| Email SMTP | `MAIL_*`, `APP_EMAIL_ENABLED` |
| SMS proxy | `DGRI_ACCREDITATION_SMS_*` → `dgri.accreditation.sms.*` |
| Config Server | `campusfaso-dgri-accreditations-{profile}.yml` |

## Rôles Keycloak

| Rôle | Constante |
|------|-----------|
| `campus-dgri-accreditations-admin` | `Roles.ADMIN` |
| `campus-dgri-accreditations-agent` | `Roles.AGENT` |
| `campus-dgri-accreditations-candidat` | `Roles.CANDIDAT` |
| `campus-etudiant` | `Roles.ETUDIANT` |

Utiliser `@RequireRole({Roles.ADMIN})` sur les controllers (AOP comme sotraco).

## Structure

```
src/main/java/univ/gov/campusfaso/dgri_accreditation/
├── config/          # ApiEndpoints, Async, SMS, Swagger
├── security/        # JWT, Keycloak admin, @RequireRole, Roles
├── client/          # SmsProxyClient
├── service/         # Email, SMS, JwtTokenService
├── controller/      # Health, CurrentUser
└── exceptions/      # GlobalExceptionHandler
```

## Docker

```bash
cp .env.example .env.local
# Éditer .env.local

docker compose up --build
```

Ou sans Compose :

```bash
docker build -t dgri-accreditation .
docker run -p 8083:8083 --env-file .env.local dgri-accreditation
```

## Prochaines étapes

- Entités JPA (candidatures, dossiers, pièces jointes)
- Services métier et migrations Flyway
- Inscription candidats (Keycloak + notifications email/SMS)
- Controllers admin / agent
