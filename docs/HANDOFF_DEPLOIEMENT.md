# Notes de déploiement — Service DGRI Accréditations

> À remettre à la personne qui gère le déploiement (`api2.campusfaso.bf`).
> Le code à déployer est sur **`main`** — plus de branche `proposition` séparée,
> plus de profils Spring : tout se règle par variables d'environnement.

---

## 1. Où se trouve le code à déployer

- **Dépôt GitLab** : `git.campusfaso.bf/platforme-campusfaso_pi/campusfaso-backend/dgri-accreditation`
- **Branche** : `main`
- Le projet Maven vit sous `backend/` (pas à la racine du dépôt) :

```
dgri-accreditation/
├── backend/
│   ├── pom.xml
│   ├── src/
│   └── docker/
│       ├── Dockerfile.backend
│       ├── docker-compose.yml   (stack de dev locale, PAS utilisée en prod)
│       └── keycloak/            (realm + thème, référence pour prod, import auto en dev)
└── .gitlab-ci.yml                (pipeline build/test/package/deploy)
```

---

## 2. Comment construire

- **Java 17** (obligatoire — pas 21/25). Spring Boot **2.7.18**, Maven.
- Build du JAR :
  ```bash
  cd backend
  ./mvnw -B -DskipTests package
  # → produit backend/target/*.jar
  ```
- **Docker** (`backend/docker/Dockerfile.backend`) : image multi-étapes.
  ⚠️ Le Dockerfile fait `COPY backend/pom.xml` / `COPY backend/src` → le **contexte de
  build doit être la RACINE du dépôt** :
  ```bash
  docker build -f backend/docker/Dockerfile.backend -t dgri-accreditations .
  ```
- Le conteneur **écoute sur le port 8083** (`EXPOSE 8083`).
  La prod l'expose en **8092** → c'est le reverse-proxy / mapping de ports côté infra à gérer.
- **`context-path` de l'appli** : `/service/api/dgri` (déjà intégré, ne pas re-préfixer côté proxy).

---

## 3. Déploiement PROD — pipeline GitLab CI (recommandé)

Le job `deploy_prod` de `.gitlab-ci.yml` (stage `deploy`, déclenchement **manuel** sur
`main`) fait tout automatiquement : build de l'image, push sur le registry GitLab du
projet, puis relance le conteneur `dgri-backend` avec les vraies variables de prod.

**Aucun profil Spring** n'est utilisé — la prod est sélectionnée uniquement par
variables d'environnement passées au `docker run` (voir `KEYCLOAK_ENABLED=true` +
`SPRING_DATASOURCE_*` dans le job). Sans ces variables, le conteneur démarre en mode
local (H2 en mémoire, API ouverte) — **à ne jamais laisser arriver en prod**.

### Prérequis avant le premier déploiement

Un mainteneur doit créer **11 variables CI/CD** dans GitLab
(*Settings → CI/CD → Variables*, cochées **masquées** + **protégées**) :

| Variable | Exemple |
|----------|---------|
| `PROD_SPRING_DATASOURCE_URL` | `jdbc:postgresql://<HOTE>:5432/accreditation` |
| `PROD_SPRING_DATASOURCE_USERNAME` | `<user>` |
| `PROD_SPRING_DATASOURCE_PASSWORD` | `<motdepasse>` |
| `PROD_KEYCLOAK_ISSUER_URI` | `https://<keycloak>/realms/mesri` |
| `PROD_KEYCLOAK_JWK_SET_URI` | `https://<keycloak>/realms/mesri/protocol/openid-connect/certs` |
| `PROD_MAIL_HOST` / `PROD_MAIL_PORT` | `smtp.exemple.bf` / `587` |
| `PROD_MAIL_USERNAME` / `PROD_MAIL_PASSWORD` | `<compte>` / `<secret>` |
| `PROD_MAIL_FROM` | `noreply@mesri.gov.bf` |
| `PROD_MAIL_DGRI` | `agents-dgri@mesri.gov.bf` |

Egalement nécessaires côté GitLab (indépendants de ces 11 variables) :
- Le **Container Registry** du projet doit être activé (fournit `CI_REGISTRY*`).
- Un **runner** taggé `docker-prod` avec Docker-in-Docker doit exister — c'est lui qui
  héberge le conteneur `dgri-backend`.

### Lancer le déploiement

Pipeline sur `main` → job `deploy_prod` → *Run* (bouton manuel). Vérifier ensuite :
`https://api2.campusfaso.bf:8092/service/api/dgri/swagger-ui/index.html`.

### ⚠️ Limitation connue — persistance des fichiers uploadés

Le `docker run` du job `deploy_prod` ne monte **aucun volume**. Chaque redéploiement
(`docker stop`/`rm` + nouveau `docker run`) fait donc perdre tous les fichiers déjà
uploadés dans `accreditations/uploads/` (pièces jointes, arrêtés PDF...). À corriger
séparément (monter un volume ou un stockage externe) avant un usage prod intensif.

---

## 4. Déploiement / test LOCAL — Docker Compose

Pour reproduire un environnement proche de la prod (PostgreSQL + Keycloak) sans
toucher à l'infra Campus Faso :

```bash
docker compose -f backend/docker/docker-compose.yml up -d
```

Démarre : `postgres` (`localhost:5433`), `keycloak` avec le realm `mesri` importé
automatiquement (`localhost:8080`), `mailhog` (`localhost:8025`), `backend`
(`localhost:8083`). Comptes de démo Keycloak : voir
`backend/docker/keycloak/README.md` — mots de passe placeholder (`changeme`),
à changer à la première connexion.

Surcharge possible via un fichier `.env` (non commité) dans `backend/docker/`
(copier `backend/docker/.env.example`).

**Cette stack ne sert qu'au développement/tests locaux** — le déploiement prod passe
exclusivement par le pipeline CI (section 3), pas par ce `docker-compose.yml`.

---

## 5. Aucun profil Spring

Ancien mécanisme (`SPRING_PROFILES_ACTIVE=postgres,keycloak`) : **supprimé**. Toute la
configuration vit dans un fichier unique,
`backend/src/main/resources/bootstrap.yml`, entièrement piloté par variables
d'environnement (approche "12-factor") :

- Base de données : `SPRING_DATASOURCE_URL`/`_USERNAME`/`_PASSWORD` — défaut = H2 en
  mémoire ; le driver est déduit automatiquement de l'URL.
- Sécurité : `KEYCLOAK_ENABLED=true|false` — bascule entre `SecurityConfig` (API
  ouverte) et `KeycloakSecurityConfig` (validation des Bearer JWT).
- Paiement Faso Arzéka, e-mail, CORS : voir les commentaires en tête de
  `bootstrap.yml` pour la liste complète des variables.

---

## 6. Base de données : migrations Flyway automatiques

- Au démarrage, **Flyway applique 15 migrations** (`V1` … `V15`) présentes dans
  `backend/src/main/resources/db/migration`. Aucune action manuelle sur le schéma.
- Prérequis : la base cible existe et l'utilisateur a les droits DDL.
- ⚠️ Si la base de prod contient déjà un ancien schéma, vérifier la table
  `flyway_schema_history` / gérer un **baseline** pour éviter un conflit de versions.

---

## 7. Le Swagger se met à jour TOUT SEUL

Il n'y a **aucun fichier Swagger à mettre à jour manuellement** : la doc est générée à
l'exécution par l'application. Après build + redéploiement + redémarrage, elle reflète
automatiquement le nouveau code :

- **UI** : `https://api2.campusfaso.bf:8092/service/api/dgri/swagger-ui/index.html`
- **JSON** : `https://api2.campusfaso.bf:8092/service/api/dgri/v3/api-docs`

Si l'ancienne version reste affichée → c'est que l'ancien JAR tourne encore
(build/redéploiement non effectué ou conteneur non redémarré).

---

## 8. Checklist express pour le déployeur

- [ ] Créer les 11 variables CI/CD `PROD_*` (section 3) — une seule fois, avant le
      premier déploiement.
- [ ] Vérifier que le Container Registry du projet est activé et qu'un runner
      `docker-prod` existe.
- [ ] Lancer le job `deploy_prod` (manuel) sur `main`.
- [ ] Vérifier l'accès DB + Flyway (baseline si schéma déjà existant).
- [ ] Vérifier l'URL Swagger de prod.
- [ ] (Connu, pas bloquant) : penser à monter un volume pour
      `accreditations/uploads/` avant un usage prod intensif — sinon les fichiers
      uploadés sont perdus à chaque redéploiement.
