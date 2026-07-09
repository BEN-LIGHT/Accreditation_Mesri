# Notes de déploiement — Service DGRI Accréditations

> À remettre à la personne qui gère le déploiement (`api2.campusfaso.bf`).
> Objectif : construire/déployer la nouvelle version pour que la doc Swagger
> de prod reflète les derniers changements.

---

## 1. Où se trouve le code à déployer

- **Dépôt GitLab** : `git.campusfaso.bf/platforme-campusfaso_pi/campusfaso-backend/dgri-accreditation`
- **Branche** : `proposition`
- **Commit de tête** : `ed3621e`

⚠️ Le code **n'est PAS sur `main`**. La branche `main` actuelle est une ancienne version
(squelette, structure à la racine). La version à déployer est sur `proposition`.

> Décision d'équipe requise : soit le pipeline déploie **depuis `proposition`**, soit on
> décide de **remplacer `main` par `proposition`** (via Merge Request). ⚠️ Les deux branches
> ont des **histoires et des structures différentes** : ce n'est pas une simple fusion,
> c'est un **remplacement** — à valider explicitement.

---

## 2. Point de vigilance n°1 : la structure du projet a changé

Le projet Maven n'est plus à la racine du dépôt : **tout est sous `backend/`**.

```
dgri-accreditation/
└── backend/
    ├── pom.xml          ← le POM à builder
    ├── src/
    └── docker/
        ├── Dockerfile.backend
        └── Dockerfile.frontend
```

➡️ Les commandes de build et le pipeline CI doivent pointer sur **`backend/`**, pas la racine.

---

## 3. Comment construire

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

## 4. Profil Spring à activer en prod

Le profil par défaut est `dev` (H2 en mémoire) — **à NE PAS utiliser en prod**.
En prod il faut composer **PostgreSQL + Keycloak** :

```
SPRING_PROFILES_ACTIVE=postgres,keycloak
```
> À confirmer avec la convention prod de l'équipe (existe-t-il un profil `prod` dédié ?).

---

## 5. Variables d'environnement à fournir (secrets — JAMAIS dans le code)

### Base de données (profil `postgres`)
| Variable | Exemple |
|----------|---------|
| `SPRING_DATASOURCE_URL` | `jdbc:postgresql://<HOTE>:5432/accreditation` |
| `SPRING_DATASOURCE_USERNAME` | `<user>` |
| `SPRING_DATASOURCE_PASSWORD` | `<motdepasse>` |

### Keycloak (profil `keycloak`)
| Variable | Exemple |
|----------|---------|
| `KEYCLOAK_ISSUER_URI` | `https://<keycloak>/realms/mesri` |
| `KEYCLOAK_JWK_SET_URI` | `https://<keycloak>/realms/mesri/protocol/openid-connect/certs` |

### E-mail (SMTP — notifications du workflow)
| Variable | Exemple |
|----------|---------|
| `MAIL_HOST` / `MAIL_PORT` | `smtp.exemple.bf` / `587` |
| `MAIL_USERNAME` / `MAIL_PASSWORD` | `<compte>` / `<secret>` |
| `MAIL_FROM` | `noreply@mesri.gov.bf` |
| `MAIL_DGRI` | `agents-dgri@mesri.gov.bf` |
| `MAIL_SMTP_AUTH` / `MAIL_SMTP_STARTTLS` | `true` / `true` |

### Paiement Faso Arzéka (si activé)
| Variable | Exemple |
|----------|---------|
| `FASOARZEKA_ENABLED` | `true` |
| `FASOARZEKA_BASE_URL` | `https://api.fasoarzeka.bf` |
| `FASOARZEKA_MERCHANT_ID` | `<id>` |
| `FASOARZEKA_API_KEY` / `FASOARZEKA_API_SECRET` | `<secret>` |
| `FASOARZEKA_CALLBACK_URL` | `https://api2.campusfaso.bf:8092/service/api/dgri/dgri-accreditations/paiements/callback` |
| `FASOARZEKA_RETURN_URL` | `https://<frontend>/paiement/retour` |

### Spring Cloud Config (optionnel — désactivé par défaut)
| Variable | Exemple |
|----------|---------|
| `SPRING_CLOUD_CONFIG_ENABLED` | `false` (ou `true` + URI si un Config Server est utilisé) |

---

## 6. Base de données : migrations Flyway automatiques

- Au démarrage, **Flyway applique 15 migrations** (`V1` … `V15`) présentes dans
  `backend/src/main/resources/db/migration`. Aucune action manuelle sur le schéma.
- Prérequis : la base cible existe et l'utilisateur a les droits DDL.
- ⚠️ Si la base de prod contient déjà un ancien schéma (version « squelette »),
  vérifier la table `flyway_schema_history` / gérer un **baseline** pour éviter un
  conflit de versions. À valider avant le premier déploiement.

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

- [ ] Récupérer `proposition` (`ed3621e`) sur le GitLab.
- [ ] Décider : déployer depuis `proposition`, ou remplacer `main` par `proposition` (MR).
- [ ] Builder depuis `backend/` (Java 17), contexte Docker = racine du dépôt.
- [ ] Positionner `SPRING_PROFILES_ACTIVE=postgres,keycloak`.
- [ ] Fournir toutes les variables d'env de la section 5.
- [ ] Vérifier l'accès DB + Flyway (baseline si schéma existant).
- [ ] Rediriger le port externe 8092 → 8083 du conteneur.
- [ ] Redémarrer, puis vérifier l'URL Swagger.
