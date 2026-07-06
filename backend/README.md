# Accreditation_Mesri

Plateforme nationale de gestion des accréditations des établissements
privés de recherche (MESRI / DGRI, Burkina Faso).

## Stack

- **Backend** : Spring Boot 2.3 (Java) — voir [backend/](backend/)
- **Frontend** : React 18 + Vite + TypeScript + Tailwind — voir [frontend/](frontend/)
- **Base de données** : PostgreSQL 15 (H2 en mémoire pour les tests)
- **Migrations** : Flyway (`backend/src/main/resources/db/migration/`)
- **Authentification** : Keycloak 25 (OAuth2 / OIDC)
- **Génération PDF** : iText 7 + ZXing (QR Code)
- **Email** : Spring Mail (MailHog en dev)
- **Paiement** : Faso Arzéka (interface abstraite + mock local)
- **Infra locale** : Docker Compose

## Structure du dépôt (mono-repo)

```
Accreditation_Mesri/
├── backend/        # API Spring Boot
├── frontend/       # SPA React
├── docker/         # docker-compose + Dockerfiles + realm Keycloak
├── docs/           # documentation projet
└── README.md
```

## Démarrage en une commande (Docker)

```bash
cd docker
docker compose up -d
```

Services exposés :

| Service     | URL                       | Identifiants                                |
| ----------- | ------------------------- | ------------------------------------------- |
| Frontend    | http://localhost:5173     | -                                           |
| Backend API | http://localhost:8083/service/api/dgri | -                                |
| Swagger UI  | http://localhost:8083/service/api/dgri/swagger-ui.html | -            |
| Keycloak    | http://localhost:8080     | admin / admin (console)                     |
| MailHog UI  | http://localhost:8025     | (toutes les notifs y arrivent)              |
| PostgreSQL  | localhost:5432            | mesri / mesri / accreditation               |

### Comptes de test (réalm `mesri`)

| Rôle | Username | Mot de passe |
|---|---|---|
| Administrateur DGRI | `admin.dgri@mesri.gov.bf` | `admin` |
| Agent instructeur DGRI | `agent.dgri@mesri.gov.bf` | `agent` |
| Promoteur | `promoteur@test.bf` | `promoteur` |

## Démarrage en local (sans Docker)

### Backend

```bash
cd backend
./mvnw spring-boot:run
```

(par défaut : profil `test`, H2 en mémoire, Flyway applique V1/V2/V3)

### Frontend

```bash
cd frontend
npm install
npm run dev
```

## Workflow d'accréditation modélisé (cahier §5.2)

```
BROUILLON
   │ soumission
   ▼
SOUMISE
   │ prise en charge
   ▼
EN_INSTRUCTION  ─demande de compléments──▶  COMPLEMENTS_REQUIS
   │                                                  │
   │  ◀─── soumission des compléments ────────────────┘
   │ transmission
   ▼
EN_EVALUATION         (commission Ad Hoc — HORS plateforme)
   │ upload résultats
   ▼
RESULTATS_UPLOADES
   │
   ├─ favorable ─▶ ACCREDITEE   (arrêté PDF + QR + numéro BUR-RES-AAAA-XXXX)
   └─ défavorable ▶ REJETEE
```

La state machine est implémentée dans
[DemandeWorkflow.java](backend/src/main/java/univ/gov/campusfaso/accreditations_service/service/workflow/DemandeWorkflow.java) :
toute transition non listée est refusée à l'exécution.

## Documentation

- Architecture : [docs/](docs/)
- API : Swagger UI exposé sur `/swagger-ui.html`
- Conventions de code : voir [CLAUDE.md](CLAUDE.md)
