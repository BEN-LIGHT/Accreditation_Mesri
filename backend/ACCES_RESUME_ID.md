# 📋 Accès & Configuration - Plateforme d'Accréditation MESRI

> **Document centralisé** pour déploiement local et en production.
> Récapitule tous les accès, endpoints, identifiants, et configurations nécessaires.

---

## 🔐 IDENTIFIANTS KEYCLOAK (Campus Faso)

| Champ | Valeur | Notes |
|-------|--------|-------|
| **URL Keycloak** | `https://keycloak.campusfaso.bf`  | À remplir avec l'URL réelle de Campus Faso |
| **Realm** | `mesri` | Realm dédié aux accréditations |
| **Admin Username** | `admin`  | À obtenir de Campus Faso |
| **Admin Password** | `xxxx`  | **CONFIDENTIEL** - Ne jamais commiter |
| **Client Frontend ID** | `accreditation-frontend` | Client public (SPA React) |
| **Client Backend ID** | `accreditation-backend` | Client bearer-only (API) |
| **Client Backend Secret** | `xxxx` | **CONFIDENTIEL** - À obtenir de Campus Faso |

---

## 🌐 ENDPOINTS & SERVICES

### Backend (Spring Boot)

| Service | URL | Endpoint Base | Profil |
|---------|-----|----------------|--------|
| **Local Dev** | `http://localhost:8083` | `/service/api/dgri` | `dev,postgres,keycloak` |
| **Docker Local** | `http://mesri-backend:8083` | `/service/api/dgri` | - |
| **Production** | `https://api.mesri.gov.bf`  | `/service/api/dgri` | `prod` |

#### Controllers Backend (Endpoints disponibles)

```
/service/api/dgri/
  ├── /annees              (AnneeController)
  ├── /demandes            (DemandeAccredidationController)
  ├── /criteres            (CritereEligibiliteController)
  ├── /arretes             (ArreteController)
  ├── /documents           (DocumentController)
  │     ├── POST /{id}/valider              (validation d'une pièce justificative)
  │     └── POST /{id}/rejeter?motif=...    (rejet d'une pièce justificative)
  ├── /workflow            (DemandeWorkflowController)
  │     ├── GET /demandes/{id}/historique             (historique des changements de statut)
  │     └── GET /demandes/{id}/resultat-deliberation  (métadonnées du PV de délibération)
  ├── /dossier-suivi       (DossierSuiviController)
  ├── /notifications       (NotificationController)
  ├── /frais-analyse       (FraisAnalyseController)
  ├── /etablissements      (EtablissementController)
  ├── /promoteurs          (PromoteurController)
  ├── /paiements           (PaiementController)
  │     └── GET /{idDemande}/historique     (historique des changements de statut de paiement)
  ├── /repertoires         (RepertoireController)
  ├── /responsables        (ResponsableEtablissementController)
  ├── /types-recherche     (TypeRechercheController)
  ├── /types-notification  (TypeNotificationController)
  ├── /types-etablissement (TypeEtablissementController)
  ├── /types-document      (TypeDocumentController)
  ├── /types-demande       (TypeDemandeController)
  ├── /tableau-bord        (TableauDeBordController)  — KPI adaptés au rôle (ADMIN/AGENT : activité par commissaire ; COMMISSAIRE_EXPERT : ses dossiers assignés)
  ├── /commissaires-experts (CommissaireExpertController)
  │     ├── POST /{idCommissaire}/affectations?idDemande=...  (ADMIN/AGENT : affecte un dossier)
  │     ├── GET  /{idCommissaire}/affectations                (ADMIN/AGENT : dossiers d'un commissaire)
  │     ├── GET  /moi/affectations                            (COMMISSAIRE_EXPERT : mes dossiers)
  │     └── POST /affectations/{id}/evaluer                   (COMMISSAIRE_EXPERT : soumet son analyse)
  └── /sessions            (SessionController)

SPECIAL:
  ├── /dgri-accreditations/paiements/callback  (Faso Arzéka - webhooks)
  └── /h2-console                              (Debug DB - Dev uniquement)
```

### Frontend (React + Vite)

| Environnement | URL | Notes |
|---------------|-----|-------|
| **Local Dev** | `http://localhost:5173` | Vite dev server |
| **Docker Local** | `http://mesri-frontend:5173` | Conteneur Docker |
| **Production** | `https://mesri.gov.bf` ✏️ | À confirmer |

#### Variables Frontend (à configurer)

```env
VITE_KEYCLOAK_URL=https://keycloak.campusfaso.bf
VITE_KEYCLOAK_REALM=mesri
VITE_KEYCLOAK_CLIENT_ID=accreditation-frontend
VITE_API_BASE_URL=https://api.mesri.gov.bf/service/api/dgri
```

### Keycloak (Identity Provider)

| Endpoint | URL | Utilité |
|----------|-----|---------|
| **Admin Console** | `https://keycloak.campusfaso.bf/admin` | Gestion des users, rôles, clients |
| **Realm Config** | `https://keycloak.campusfaso.bf/realms/mesri/.well-known/openid-configuration` | OIDC Discovery |
| **Token Endpoint** | `https://keycloak.campusfaso.bf/realms/mesri/protocol/openid-connect/token` | OAuth2 Token |
| **Authorization** | `https://keycloak.campusfaso.bf/realms/mesri/protocol/openid-connect/auth` | OAuth2 Auth |
| **Certs (JWK)** | `https://keycloak.campusfaso.bf/realms/mesri/protocol/openid-connect/certs` | Vérification JWT |
| **Logout** | `https://keycloak.campusfaso.bf/realms/mesri/protocol/openid-connect/logout` | Déconnexion |

---

## 📊 BASE DE DONNÉES

### PostgreSQL (Production/Staging/Local)

| Paramètre | Local Dev | Docker | Production  |
|-----------|-----------|--------|----------------|
| **Host** | `localhost` | `postgres` | `db.mesri.gov.bf` |
| **Port** | `5433` | `5432` | `5432` |
| **Database** | `accreditation` | `accreditation` | `accreditation` |
| **Username** | `mesri` | `mesri` | Confidentiel |
| **Password** | `mesri` | `mesri` |  Confidentiel |
| **JDBC URL** | `jdbc:postgresql://localhost:5433/accreditation` | `jdbc:postgresql://postgres:5432/accreditation` | ✏️ |

---

## 📧 SERVICES EXTERNES

### Email (SMTP)

| Service | Paramètre | Local Dev | Production |
|---------|-----------|-----------|------------|
| **MailHog** | Host | `localhost` | N/A |
| | Port | `1025` (SMTP), `8025` (Web UI) | N/A |
| **Gmail** | Host | N/A | `smtp.gmail.com` |
| | Port | N/A | `587` |
| | Auth | N/A | `true` + App Password |

**Configuration Mail Dev :**
- Envoi capturé par MailHog (pas d'email réel)
- Accessible sur http://localhost:8025

**Configuration Mail Prod :**
- Variables d'environnement : `MAIL_HOST`, `MAIL_PORT`, `MAIL_USERNAME`, `MAIL_PASSWORD`

### Paiement (Faso Arzéka)

| Paramètre | Valeur Dev | Production |
|-----------|------------|----------------|
| **Enabled** | `false` (simulateur) | `true` |
| **Base URL** | `https://sandbox.fasoarzeka.bf` | `https://api.fasoarzeka.bf` |
| **Merchant ID** | N/A |  Confidentiel |
| **API Key** | N/A |  Confidentiel |
| **API Secret** | N/A |  Confidentiel |
| **Callback URL** | `http://localhost:8083/service/api/dgri/dgri-accreditations/paiements/callback` |  `https://api.mesri.gov.bf/service/api/dgri/...` |
| **Return URL** | `http://localhost:5173/paiement/retour` |  `https://mesri.gov.bf/paiement/retour` |

---

## 👥 UTILISATEURS DE TEST (Keycloak)

Ces utilisateurs doivent être créés dans le realm `mesri` de Campus Faso :

| Username | Email | Mot de passe | Rôle |
|----------|-------|--------------|------|
| `admin.dgri@mesri.gov.bf` | `admin.dgri@mesri.gov.bf` | `admin` | `ADMIN` |
| `agent.dgri@mesri.gov.bf` | `agent.dgri@mesri.gov.bf` | `agent` | `AGENT_INSTRUCTEUR` |
| `promoteur@test.bf` | `promoteur@test.bf` | `promoteur` | `PROMOTEUR` |
| `commissaire.expert@test.bf` | `commissaire.expert@test.bf` | `commissaire` | `COMMISSAIRE_EXPERT` |

**Rôles disponibles :**
- `ADMIN` : Accès complet (gestion users, settings)
- `AGENT_INSTRUCTEUR` : Instruction des dossiers d'accréditation
- `PROMOTEUR` : Soumission et suivi des demandes d'accréditation
- `COMMISSAIRE_EXPERT` : Membre de la commission d'évaluation — consulte ses dossiers affectés (`GET /commissaires-experts/moi/affectations`) et soumet son analyse approfondie (`POST /commissaires-experts/affectations/{id}/evaluer`)

> Le compte `commissaire.expert@test.bf` doit être créé dans Keycloak (cf. `docker/keycloak/realm-mesri.json`, déjà mis à jour avec ce 4ᵉ utilisateur). Côté base de données, la migration `V10__seed_commissaire_dev.sql` sème automatiquement la ligne `users` + `commissaire_expert` correspondante (même email), pour que les jointures applicatives fonctionnent dès le premier login.

---

## 🐳 DOCKER (Configuration Locale)

### Services disponibles

```yaml
services:
  postgres:
    image: postgres:15
    container: mesri-postgres
    ports:
      - "5433:5432"
    env:
      POSTGRES_DB: accreditation
      POSTGRES_USER: mesri
      POSTGRES_PASSWORD: mesri

  mailhog:
    image: mailhog/mailhog:latest
    container: mesri-mailhog
    ports:
      - "1025:1025"   (SMTP)
      - "8025:8025"   (Web UI)

  backend:
    build: docker/Dockerfile.backend
    container: mesri-backend
    ports:
      - "8083:8083"
    depends_on:
      - postgres
      - mailhog

  frontend:
    build: docker/Dockerfile.frontend
    container: mesri-frontend
    ports:
      - "5173:5173"
    depends_on:
      - backend
```

### Commandes Docker

```bash
# Démarrer tous les services
docker compose up -d

# Arrêter et nettoyer
docker compose down

# Voir les logs du backend
docker compose logs -f backend

# Accéder au shell d'un conteneur
docker exec -it mesri-backend bash
```

---

##  PROFILS SPRING BOOT

### Local Development

```bash
# Avec H2 en mémoire (rapide, isolation)
java -Dspring.profiles.active=dev -jar app.jar

# Avec PostgreSQL local (persistant)
java -Dspring.profiles.active=dev,postgres -jar app.jar

# Avec PostgreSQL + Keycloak (dev complet)
java -Dspring.profiles.active=dev,postgres,keycloak -jar app.jar
```

### Docker (via docker-compose)

```bash
# Lance PostgreSQL + MailHog + Backend + Frontend
# Backend utilise les profils : dev,postgres,keycloak (voir docker/Dockerfile.backend)
docker compose up -d
```

### Production 

```bash
java -Dspring.profiles.active=prod -jar app.jar
```

---

## 🔒 SÉCURITÉ & VARIABLES D'ENVIRONNEMENT

### À JAMAIS commiter

Ces variables doivent être **définies en externe** (fichiers de config, secrets manager, etc.) :

```env
# Keycloak (Campus Faso)
KEYCLOAK_ISSUER_URI=https://keycloak.campusfaso.bf/realms/mesri
KEYCLOAK_JWK_SET_URI=https://keycloak.campusfaso.bf/realms/mesri/protocol/openid-connect/certs

# Database (Production)
SPRING_DATASOURCE_URL=jdbc:postgresql://db.mesri.gov.bf:5432/accreditation
SPRING_DATASOURCE_USERNAME=mesri
SPRING_DATASOURCE_PASSWORD=xxxxx

# Email (Production - Gmail ou serveur)
MAIL_HOST=smtp.gmail.com
MAIL_PORT=587
MAIL_USERNAME=xxx@gmail.com
MAIL_PASSWORD=xxxx-xxxx-xxxx-xxxx
MAIL_FROM=noreply@mesri.gov.bf
MAIL_DGRI=agents-dgri@mesri.gov.bf
MAIL_SMTP_AUTH=true
MAIL_SMTP_STARTTLS=true

# Faso Arzéka (Production uniquement)
FASOARZEKA_ENABLED=true
FASOARZEKA_BASE_URL=https://api.fasoarzeka.bf
FASOARZEKA_MERCHANT_ID=xxxxx
FASOARZEKA_API_KEY=xxxxx
FASOARZEKA_API_SECRET=xxxxx
FASOARZEKA_CALLBACK_URL=https://api.mesri.gov.bf/service/api/dgri/dgri-accreditations/paiements/callback
FASOARZEKA_RETURN_URL=https://mesri.gov.bf/paiement/retour
```

### Fichiers de configuration sensibles (à .gitignore)

```
# .env ou .env.local
.env
.env.local
.env.*.local
secrets.yml
config/production.yml
```

---

## 📖 FICHIERS DE CONFIGURATION CLÉS

| Fichier | Localisation | Utilité |
|---------|--------------|---------|
| `application.yml` | `/backend/src/main/resources` | Config Spring Boot (base) |
| `application-dev.yml` | `/backend/src/main/resources` | Profil dev (H2, MailHog, ports) |
| `application-postgres.yml` | `/backend/src/main/resources` | Profil postgres (connexion DB) |
| `application-keycloak.yml` | `/backend/src/main/resources` | Profil keycloak (OAuth2/OIDC) |
| `realm-mesri.json` | `/docker/keycloak` | Dump du realm (import dans Keycloak) |
| `docker-compose.yml` | `/docker` | Stack Docker locale |
| `Dockerfile.backend` | `/docker` | Image Docker backend |
| `Dockerfile.frontend` | `/docker` | Image Docker frontend |

---

## 🎯 CHECKLIST DÉPLOIEMENT

### Avant de déployer en Campus Faso Keycloak

- [ ] **Keycloak Campus Faso** : Instance active et accessible
- [ ] **Realm `mesri`** : Créé et configuré
- [ ] **Clients** :
  - [ ] `accreditation-frontend` (public, PKCE enabled)
  - [ ] `accreditation-backend` (bearer-only)
- [ ] **Rôles** : ADMIN, AGENT_INSTRUCTEUR, PROMOTEUR définis
- [ ] **Utilisateurs de test** : 3 users créés avec leurs rôles
- [ ] **URLs Keycloak** : Testées depuis Frontend et Backend

### Configuration Locale

- [ ] `docker compose up -d` lancé (PostgreSQL + MailHog)
- [ ] Backend démaré avec `-Dspring.profiles.active=dev,postgres,keycloak`
- [ ] Frontend pointé vers `VITE_KEYCLOAK_URL` (Campus Faso ou local)
- [ ] Tests de connexion OK (login/logout avec chaque rôle)
- [ ] Endpoints API accessibles depuis Frontend

### Production

- [ ] Bases de données provisionnées et testées
- [ ] Variables d'environnement secrètes définies (sans git)
- [ ] Certificats SSL configurés (HTTPS obligatoire)
- [ ] Paiement Faso Arzéka intégré et testé
- [ ] Logs centralisés et monitoring actif
- [ ] Backup/Recovery plan en place

---

## 🆘 TROUBLESHOOTING

### Backend ne se connecte pas à Keycloak

```
Vérifier :
1. KEYCLOAK_ISSUER_URI et KEYCLOAK_JWK_SET_URI correctes
2. Keycloak est accessible (curl https://keycloak.campusfaso.bf)
3. Profil 'keycloak' activé (-Dspring.profiles.active=...,keycloak)
```

### Frontend ne peut pas logger

```
Vérifier :
1. VITE_KEYCLOAK_URL pointe vers Campus Faso
2. Client 'accreditation-frontend' existe dans le realm 'mesri'
3. Redirect URI autorisé pour http://localhost:5173 (et production URL)
4. CORS enabled si Frontend ≠ Keycloak
```

### Emails non envoyés en prod

```
Vérifier :
1. MAIL_HOST/MAIL_PORT corrects
2. MAIL_USERNAME / MAIL_PASSWORD corrects
3. MAIL_SMTP_AUTH=true et MAIL_SMTP_STARTTLS=true si Gmail/Office365
4. Port 587 ou 25 ouvert (firewall)
```

---

## 📝 NOTES

- **Jamais de secrets en dur** dans le code ou git
- **Profil dev** : rapide pour développement local (H2 en mémoire)
- **Profil postgres** : pour tester avec vraie BD (données persistent)
- **Keycloak** : point central d'authentification (à mutualiser avec Campus Faso)
- **Docker** : à utiliser pour isola les services en local
- **Production** : prévoir monitoring, logs, backup, et alertes

---

**Dernière mise à jour :** 2026-07-03  
**Responsable :** Équipe Dev MESRI  
**À valider :** Architecture + Campus Faso IT
