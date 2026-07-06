# Guide de démarrage local

Trois manières de lancer l'application, du plus simple au plus complet.

---

## Option A — Backend seul (le plus rapide)

Tu peux tester immédiatement l'API et les migrations Flyway :

```bash
cd backend
./mvnw spring-boot:run
```

Une fois démarré, accède à :
- **Swagger UI** : http://localhost:8083/service/api/dgri/swagger-ui.html
- **Répertoire (vide au début)** : http://localhost:8083/service/api/dgri/dgri-accreditations/repertoire
- **Liste des types de demande** : http://localhost:8083/service/api/dgri/dgri-accreditations/type-demandes

> Profil par défaut = `test` (H2 en mémoire). Base réinitialisée à chaque redémarrage. Les catalogues (types de demande, types de document, etc.) sont seedés automatiquement par la migration V3.

---

## Option B — Backend + Frontend (UI complète)

### Prérequis : installer Node.js si besoin

```bash
# Via nvm (recommandé)
curl -o- https://raw.githubusercontent.com/nvm-sh/nvm/v0.40.1/install.sh | bash
source ~/.bashrc
nvm install 20
nvm use 20
```

Vérifie : `node -v` (≥ 20) et `npm -v`.

### Lancer

Dans un terminal :
```bash
cd backend
./mvnw spring-boot:run
```

Dans un second terminal :
```bash
cd frontend
npm install
npm run dev
```

Ouvre http://localhost:5173.

> Sans Keycloak en marche, l'app affiche l'accueil et le répertoire publics, mais les pages "Mes demandes" et "Instruction" exigeront une connexion qui échouera (normal).

---

## Option C — Stack complète Docker (Postgres + Keycloak + Backend + Frontend + MailHog)

### Prérequis : installer Docker

```bash
# Ubuntu / Debian
curl -fsSL https://get.docker.com | sh
sudo usermod -aG docker $USER
# se déconnecter / reconnecter pour appliquer le groupe
```

Vérifie : `docker --version` et `docker compose version`.

### Lancer

```bash
cd docker
docker compose up -d
docker compose logs -f backend   # pour suivre les logs au besoin
```

Tout sera prêt après ~30 s (Keycloak met le plus de temps à démarrer).

| Service     | URL                                                | Comptes |
|-------------|----------------------------------------------------|---------|
| Frontend    | http://localhost:5173                              | -       |
| Backend     | http://localhost:8083/service/api/dgri             | -       |
| Swagger     | http://localhost:8083/service/api/dgri/swagger-ui.html | -   |
| Keycloak    | http://localhost:8080                              | `admin` / `admin` (console) |
| MailHog UI  | http://localhost:8025                              | -       |
| PostgreSQL  | localhost:5432 (mesri/mesri/accreditation)         | -       |

### Comptes de test Keycloak (realm `mesri`)

| Rôle | Login | Password |
|---|---|---|
| Admin DGRI       | `admin.dgri@mesri.gov.bf`  | `admin`      |
| Agent instructeur | `agent.dgri@mesri.gov.bf`  | `agent`      |
| Promoteur        | `promoteur@test.bf`        | `promoteur`  |

### Arrêter

```bash
docker compose down            # arrête les conteneurs
docker compose down -v         # arrête ET supprime le volume Postgres (reset complet)
```

---

## Scénario de test rapide (workflow complet)

Une fois la stack démarrée (Option C ou A+B+Keycloak), voici comment dérouler un dossier de bout en bout :

1. **Se connecter en `promoteur@test.bf`**, aller sur "Mes demandes".
2. Cliquer "Nouvelle demande" → saisir un libellé. Un dossier `BROUILLON` est créé.
3. Côté backend (Swagger), appeler `POST /workflow/demandes/{id}/soumettre` → statut passe à `SOUMISE`.
4. **Se reconnecter en `agent.dgri@mesri.gov.bf`**, aller sur "Instruction".
5. "Prendre en instruction" → `EN_INSTRUCTION`
6. "Transmettre à la commission" → `EN_EVALUATION`
7. "Upload résultats" avec `avis=FAVORABLE` → `RESULTATS_UPLOADES`
8. "Accréditer" → `ACCREDITEE`, **arrêté PDF généré** dans `accreditations/uploads/arretes/arrete-BUR-RES-AAAA-XXXX.pdf`.
9. **MailHog** (http://localhost:8025) doit afficher l'email de notification.

---

## Problèmes courants

- **"Address already in use"** sur 8080/8083/5173/5432 : un autre service tourne sur ces ports. `lsof -i :8080` puis kill.
- **Keycloak met trop de temps** : c'est normal au premier lancement (~30 s). `docker compose logs -f keycloak` pour suivre.
- **Le frontend ne joint pas le backend** : vérifie que `vite.config.ts` proxy bien `/api` vers `http://localhost:8083`. En Docker, c'est géré par le réseau interne.
