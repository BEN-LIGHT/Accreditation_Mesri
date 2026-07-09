# Authentification & tableaux de bord par rôle

## Architecture de sécurité

```
┌─────────────┐       login           ┌──────────────┐
│   Frontend  │ ───────────────────▶ │   Keycloak   │
│   (React)   │ ◀─────  JWT  ──────  │  Realm mesri │
└──────┬──────┘                       └──────────────┘
       │
       │ Authorization: Bearer <JWT>
       ▼
┌─────────────────────────────────┐
│   Backend Spring Boot            │
│   OAuth2 Resource Server         │
│   - valide la signature du JWT   │
│   - extrait realm_access.roles   │
│   - applique @PreAuthorize       │
└─────────────────────────────────┘
```

Le backend ne stocke ni mot de passe ni session. Il accepte les JWT
signés par le realm `mesri` du serveur Keycloak.

## Activation de l'authentification

Trois modes selon l'usage :

| Mode | Profils Spring actifs | Sécurité | Utilité |
|---|---|---|---|
| **Dev sans auth** | `dev` (défaut) | Aucune restriction | Tests Postman / Swagger, dev solo |
| **Dev avec Keycloak** | `dev,keycloak` | OAuth2 + rôles actifs | Tester le login bout-en-bout |
| **Production** | `prod,keycloak` | OAuth2 + rôles actifs | Déploiement réel |

### Lancement en mode "Dev avec Keycloak" (recommandé pour tester l'auth)

```bash
# 1. Démarrer Keycloak (+ Postgres + MailHog) via Docker
cd docker
docker compose up -d keycloak postgres mailhog

# 2. Démarrer le backend avec le profil keycloak
cd ../backend
./mvnw spring-boot:run -Dspring-boot.run.profiles=dev,keycloak

# 3. Démarrer le frontend
cd ../frontend
npm run dev
```

Dans **IntelliJ** : ouvrir la Run Configuration → *VM options* :
```
-Dspring.profiles.active=dev,keycloak
```

## Comptes de test

Préchargés automatiquement à l'import du realm
[docker/keycloak/realm-mesri.json](../docker/keycloak/realm-mesri.json).

### Connexion Promoteur → Tableau de bord Promoteur

| Champ | Valeur |
|---|---|
| Login    | `promoteur@test.bf` |
| Mot de passe | `promoteur` |
| Rôle Keycloak | `PROMOTEUR` |
| Page d'arrivée après login | `/demandes` |

**Fonctionnalités disponibles** :
- Créer un brouillon de demande (`POST /demande-accreditations/simpleCreation`)
- Soumettre une demande (`POST /workflow/demandes/{id}/soumettre`)
- Renvoyer des compléments (`POST /workflow/demandes/{id}/soumettre-complements`)
- Lister ses dossiers et leurs statuts
- Télécharger l'arrêté PDF en cas d'acceptation
- Initier le paiement Faso Arzéka

### Connexion Agent DGRI → Tableau de bord Agent

| Champ | Valeur |
|---|---|
| Login    | `agent.dgri@mesri.gov.bf` |
| Mot de passe | `agent` |
| Rôle Keycloak | `AGENT_INSTRUCTEUR` |
| Page d'arrivée après login | `/instruction` |

**Fonctionnalités disponibles** :
- File des dossiers à instruire (filtrable par statut)
- Tuiles de comptage par étape du workflow
- `Prendre en instruction` (SOUMISE → EN_INSTRUCTION)
- `Demander des compléments` avec motif (EN_INSTRUCTION → COMPLEMENTS_REQUIS)
- `Transmettre à la commission` (EN_INSTRUCTION → EN_EVALUATION, hors plateforme)
- `Upload des résultats` (EN_EVALUATION → RESULTATS_UPLOADES) avec avis FAVORABLE/DEFAVORABLE
- `Finaliser` la décision (génère l'arrêté PDF + QR + numéro BUR-RES-AAAA-XXXX)

### Connexion Administrateur DGRI → Tableau de bord Admin

| Champ | Valeur |
|---|---|
| Login    | `admin.dgri@mesri.gov.bf` |
| Mot de passe | `admin` |
| Rôle Keycloak | `ADMIN` |
| Page d'arrivée après login | `/admin` |

**Fonctionnalités disponibles** :
- Paramétrage des critères d'éligibilité par type de demande
- Configuration des frais d'analyse (tarifs paramétrables)
- Gestion du catalogue des types de demande et domaines de recherche
- Accès complet : l'ADMIN voit aussi tous les écrans Promoteur et Agent

## Hiérarchie d'accès

```
ADMIN  ─▶ accède à TOUT (Admin + Instruction + Demandes + Répertoire)
AGENT  ─▶ Instruction + Répertoire
PROMOTEUR ─▶ Mes demandes + Répertoire
Public (non connecté) ─▶ Accueil + Répertoire uniquement
```

## Test pas-à-pas du workflow complet

### Scénario : un dossier de A à Z

1. **Se connecter en `promoteur@test.bf`**
   - Atterrit sur `/demandes`
   - Cliquer **Nouvelle demande**, saisir un libellé → un brouillon est créé
   - Cliquer **Soumettre** (statut : SOUMISE)
   - Se déconnecter

2. **Se connecter en `agent.dgri@mesri.gov.bf`**
   - Atterrit sur `/instruction`
   - Voir le dossier dans la file "Soumises"
   - Cliquer **Prendre en instruction** (statut : EN_INSTRUCTION)
   - Cliquer **Transmettre à la commission** (statut : EN_EVALUATION)
   - Cliquer **Upload résultats (favorable)** (statut : RESULTATS_UPLOADES)
   - Cliquer **Accréditer (générer arrêté)** (statut : ACCREDITEE)
   - L'arrêté PDF est généré dans `backend/accreditations/uploads/arretes/`
   - Un email est envoyé au promoteur (visible sur http://localhost:8025 — MailHog)
   - Se déconnecter

3. **Se reconnecter en `promoteur@test.bf`**
   - Le dossier affiche un badge vert "Accréditée" et le numéro `BUR-RES-2026-XXXX`
   - Bouton **Arrêté PDF** disponible pour téléchargement

4. **Consulter `/repertoire` (sans connexion)**
   - L'établissement apparaît dans la liste publique

## Endpoints publics (pas d'auth requise)

- `GET  /dgri-accreditations/repertoire`
- `GET  /dgri-accreditations/repertoire/export.csv`
- `GET  /dgri-accreditations/repertoire/export.xlsx`
- `GET  /dgri-accreditations/arretes/verifier/{numero}` (vérification publique du QR)
- `POST /dgri-accreditations/paiements/callback` (Faso Arzéka)
- `GET  /swagger-ui.html` et `/v3/api-docs/**`
- `GET  /actuator/health`

## Astuces de débogage

- **Token JWT inspectable** : copier le token depuis l'onglet
  *Application → Cookies* du navigateur ou via `keycloak.token` en console,
  puis le décoder sur [jwt.io](https://jwt.io).
- **Forcer la déconnexion globale** : `docker compose restart keycloak` (perd
  les sessions courantes).
- **Erreur 401** sur le backend : le profil `keycloak` est-il bien actif
  côté backend ? Le token est-il joint à la requête (header `Authorization`) ?
- **Erreur 403** : le rôle attendu n'est pas dans le token. Vérifier
  *Realm → Users → {user} → Role mappings*.
- **Erreur CORS** : Keycloak doit autoriser l'origine du frontend. Voir
  *Realm → Clients → accreditation-frontend → Web Origins*
  (déjà préconfiguré dans le realm.json).
