# 📋 Accès & Configuration - Plateforme d'Accréditation MESRI (backend)

> **Document centralisé** pour déploiement local et en production.
> Récapitule les accès, endpoints, identifiants et configurations du **backend**.
> Le frontend est géré côté Campus Faso, **hors de ce dépôt**.

---

## 🔐 IDENTIFIANTS KEYCLOAK (Campus Faso)

| Champ | Valeur | Notes |
|-------|--------|-------|
| **URL Keycloak** | `https://keycloak.campusfaso.bf`  | À remplir avec l'URL réelle de Campus Faso |
| **Realm** | `mesri` | Realm dédié aux accréditations |
| **Admin Username** | `admin`  | À obtenir de Campus Faso |
| **Admin Password** | `xxxx`  | **CONFIDENTIEL** - Ne jamais commiter |
| **Client Backend ID** | `accreditation-backend` | Client bearer-only (API) |
| **Client Backend Secret** | `xxxx` | **CONFIDENTIEL** - À obtenir de Campus Faso |

> Le realm `mesri` déclare aussi un client public `accreditation-frontend` utilisé
> par la SPA Campus Faso (externe). Il reste dans `docker/keycloak/realm-mesri.json`
> comme référence, mais aucun code frontend n'est versionné ici.

---

## 🌐 ENDPOINTS & SERVICES

### Backend (Spring Boot)

| Service | URL | Endpoint Base | Config |
|---------|-----|----------------|--------|
| **Local Dev** | `http://localhost:8083` | `/service/api/dgri` | défaut (H2, ouvert) |
| **Production** | `https://api2.campusfaso.bf:8092`  | `/service/api/dgri` | `KEYCLOAK_ENABLED=true` + `SPRING_DATASOURCE_*` |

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

### Stack de développement (`docker-compose.yml` à la racine)

```yaml
services:
  postgres:   # postgres:15,   mesri-postgres,  5433:5432
  keycloak:   # keycloak:25,   mesri-keycloak,  8080  (import auto realm mesri)
  mailhog:    # mailhog,       mesri-mailhog,   1025 / 8025
  backend:    # build Dockerfile racine, mesri-backend, 8083
```

```bash
# Depuis la racine du dépôt
docker compose up -d

# Repartir d'une base vierge (résout tout "schema drift" Flyway)
docker compose down -v && docker compose up -d --build
```

### Image de production (Dockerfile racine)

```bash
# Build (contexte = racine ; le Dockerfile fait COPY pom.xml / COPY src)
docker build -f Dockerfile -t dgri-accreditations .

# Lancer (fournir KEYCLOAK_ENABLED + SPRING_DATASOURCE_* — voir HANDOFF)
docker run -d --name dgri-backend -p 8083:8083 \
  -e KEYCLOAK_ENABLED=true -e SPRING_DATASOURCE_URL=... dgri-accreditations

# Logs
docker logs -f dgri-backend
```

---

## ⚙️ CONFIGURATION (variables d'environnement — pas de profils Spring)

Le projet n'a **pas de profils** (`dev`/`postgres`/`keycloak`). Une seule config
`bootstrap.yml` ; tout se règle par variables d'environnement.

### Local Development

```bash
# Avec H2 en mémoire (défaut : rien à faire)
./mvnw spring-boot:run

# Avec PostgreSQL local (persistant)
SPRING_DATASOURCE_URL=jdbc:postgresql://localhost:5433/accreditation \
SPRING_DATASOURCE_USERNAME=mesri SPRING_DATASOURCE_PASSWORD=mesri \
./mvnw spring-boot:run

# Avec PostgreSQL + Keycloak (dev complet) : utiliser la stack docker compose
docker compose up -d
```

### Production

```bash
# La prod se sélectionne par variables d'env (cf. docs/HANDOFF_DEPLOIEMENT.md) :
#   KEYCLOAK_ENABLED=true, SPRING_DATASOURCE_*, H2_CONSOLE_ENABLED=false
java -jar app.jar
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
.env
.env.local
.env.*.local
secrets.yml
```

---

## 📖 FICHIERS DE CONFIGURATION CLÉS

| Fichier | Localisation | Utilité |
|---------|--------------|---------|
| `bootstrap.yml` | `src/main/resources/` | **Config unique** Spring Boot (base + variables d'env, pas de profils) |
| `Dockerfile` | racine | Image Docker backend (build de la prod) |
| `docker-compose.yml` | racine | Stack de dev (postgres + keycloak + mailhog + backend) |
| `docker/keycloak/realm-mesri.json` | `docker/keycloak/` | Realm `mesri` (import auto en dev, référence en prod) |
| `.env.example` | racine | Modèle des variables d'environnement |

> Le **frontend** (SPA React) est géré **côté Campus Faso** : il n'est plus
> versionné ici. Le backend expose son contrat via Swagger et se branche au
> Keycloak `mesri` (client `accreditation-frontend`).

---

## 🎯 CHECKLIST DÉPLOIEMENT

### Avant de déployer sur Keycloak Campus Faso

- [ ] **Keycloak Campus Faso** : Instance active et accessible
- [ ] **Realm `mesri`** : Créé et configuré
- [ ] **Clients** :
  - [ ] `accreditation-frontend` (public, PKCE enabled — pour la SPA Campus Faso)
  - [ ] `accreditation-backend` (bearer-only)
- [ ] **Rôles** : ADMIN, AGENT_INSTRUCTEUR, PROMOTEUR, COMMISSAIRE_EXPERT définis
- [ ] **Utilisateurs de test** : créés avec leurs rôles
- [ ] **URLs Keycloak** : `KEYCLOAK_ISSUER_URI` / `KEYCLOAK_JWK_SET_URI` testées depuis le backend

### Configuration Locale

- [ ] PostgreSQL accessible (sinon H2 par défaut)
- [ ] Backend démarré avec `KEYCLOAK_ENABLED=true` + `SPRING_DATASOURCE_*`
- [ ] Tests de connexion OK (login/logout avec chaque rôle)
- [ ] Endpoints API accessibles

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
3. Sécurité activée (KEYCLOAK_ENABLED=true)
```

### Emails non envoyés en prod

```
Vérifier :
1. MAIL_HOST/MAIL_PORT corrects
2. MAIL_USERNAME / MAIL_PASSWORD corrects
3. MAIL_SMTP_AUTH=true et MAIL_SMTP_STARTTLS=true si Gmail/Office365
4. Port 587 ou 25 ouvert (firewall)
```

### Migration Flyway échoue au démarrage (colonne introuvable)

```
Cause : base Postgres "sale" (ancien schéma) réutilisée via un volume persistant.
Fix (dev) : docker compose down -v && docker compose up -d --build  (base vierge).
```

---

## 📝 NOTES

- **Jamais de secrets en dur** dans le code ou git
- **Pas de profils Spring** : H2 en mémoire par défaut ; PostgreSQL + Keycloak via variables d'env
- **Keycloak** : point central d'authentification (mutualisé avec Campus Faso)
- **Docker** : `docker compose up -d` pour la stack de dev complète
- **Production** : prévoir monitoring, logs, backup et alertes

---

**Dernière mise à jour :** 2026-07-11
**Responsable :** Équipe Dev MESRI
**À valider :** Architecture + Campus Faso IT
