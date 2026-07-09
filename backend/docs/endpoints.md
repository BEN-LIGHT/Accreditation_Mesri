# Endpoints de l'API — guide de test

> Référence des endpoints REST du service DGRI Accréditation, classés
> **publics** / **privés**, avec exemples `curl` pour Postman.
>
> Source : controllers Spring (`backend/.../controller/*.java`) et
> configuration de sécurité (`SecurityConfig` / `KeycloakSecurityConfig`).

---

## 1. URL de base

Toutes les routes sont préfixées par :

- le **context-path** Spring : `/service/api/dgri` (défini dans `application-dev.yml`)
- le **préfixe applicatif** : `/dgri-accreditations` (constante `EndpointConfig.URI_PREFIX`)

> **Base complète :**
> `http://localhost:8083/service/api/dgri/dgri-accreditations`

Dans tout ce document, `{BASE}` = cette URL.

> ⚠️ **Exceptions au préfixe** : Swagger, l'actuator et la console H2 sont
> servis directement sous le context-path, *sans* `/dgri-accreditations` :
> `http://localhost:8083/service/api/dgri/swagger-ui.html`, etc.

---

## 2. Public vs privé : ça dépend du profil Spring

| Profil actif | Comportement sécurité |
|---|---|
| `dev` seul (par défaut) | **Tout est ouvert** (`permitAll`) — voir `SecurityConfig`. Pratique pour Postman/Swagger sans Keycloak. La colonne « Rôle » ci-dessous est alors ignorée. |
| `dev,keycloak` | Sécurité réelle : seuls les endpoints publics passent sans token, le reste exige un **Bearer JWT** ; certains exigent un **rôle** précis (`@PreAuthorize`). |

Lancer avec sécurité réelle :
```bash
-Dspring.profiles.active=dev,keycloak       # base H2
-Dspring.profiles.active=dev,postgres,keycloak   # base PostgreSQL
```

---

## 3. Tester les endpoints privés avec Postman

Sous profil `keycloak`, un endpoint privé exige un en-tête
`Authorization: Bearer <token>`. Voici la procédure **testée et qui
fonctionne**. À retenir : la configuration ci-dessous se fait **une seule
fois** ; ensuite chaque requête en hérite automatiquement.

### 3.1 Utilisateurs de test (realm `mesri`)

Définis dans `docker/keycloak/realm-mesri.json` :

| Username | Mot de passe | Rôle |
|---|---|---|
| `admin.dgri@mesri.gov.bf` | `admin` | `ADMIN` |
| `agent.dgri@mesri.gov.bf` | `agent` | `AGENT_INSTRUCTEUR` |
| `promoteur@test.bf` | `promoteur` | `PROMOTEUR` |

### 3.2 Config n°1 (une fois) — l'environnement et `baseUrl`

L'environnement stocke les **variables** (l'« adresse » à appeler).

1. Menu déroulant en haut à droite → créer un environnement, ex. `Local`.
2. Ajouter la variable suivante, **en remplissant la colonne « Current value »**
   (piège classique : ne pas se contenter de « Initial value »), puis **Save** :

   | Variable | Current value |
   |---|---|
   | `baseUrl` | `http://localhost:8083/service/api/dgri/dgri-accreditations` |

3. **Sélectionner** l'environnement `Local` dans le menu déroulant (sinon
   `{{baseUrl}}` reste vide → erreur `getaddrinfo ENOTFOUND`).
4. Dans les requêtes, écrire `{{baseUrl}}/promoteurs` — **doubles** accolades
   (`{{...}}`, pas `{...}`).

### 3.3 Config n°2 (une fois) — le token OAuth2 sur la Collection

Le token (l'« identité ») se règle au niveau de la **Collection**, pas de
l'environnement. Clic droit sur la collection → **Edit** → onglet
**Authorization** :

| Champ | Valeur |
|---|---|
| Auth Type | `OAuth 2.0` |
| Grant Type | `Authorization Code (With PKCE)` |
| Auth URL | `http://localhost:8080/realms/mesri/protocol/openid-connect/auth` |
| Access Token URL | `http://localhost:8080/realms/mesri/protocol/openid-connect/token` |
| Client ID | `accreditation-frontend` |
| Client Secret | *(vide — client public)* |
| Code Challenge Method | `SHA-256` |
| Client Authentication | `Send client credentials in body` |
| Callback URL | `http://localhost:5173/` |

> ⚠️ **Pièges rencontrés (à éviter) :**
> - Ne laisser **aucun espace ni retour à la ligne** à la fin de l'« Access
>   Token URL ». Un `\n` parasite (visible en `...token%0A` dans les logs)
>   provoque une erreur **`HTTP 405 Method Not Allowed`** à l'échange du code.
> - Le **Client Secret reste vide** car `accreditation-frontend` est un
>   `publicClient`. Mettre « Send client credentials in body » évite des
>   refus selon la config.

Puis **Get New Access Token** → fenêtre Keycloak → se connecter avec un des
utilisateurs de test → **Use Token**. Activer **Auto-refresh Token**.

### 3.4 Lancer une requête privée

Pour chaque requête :
- **URL** : `{{baseUrl}}/...` (vient de l'environnement)
- **Onglet Authorization** : **« Inherit auth from parent »** → le token de la
  collection est ajouté automatiquement.

```
GET {{baseUrl}}/promoteurs        → 200 si token valide, 401 sans token
```

### 3.5 « Dois-je refaire tout le processus à chaque fois ? » → NON

| Situation | Ce que tu fais |
|---|---|
| Nouvelle requête | Rien : `{{baseUrl}}` + « Inherit auth » → token ajouté seul |
| Token expiré (ex. « Expires at 23:56 ») | Rien si **Auto-refresh** activé ; Postman renouvelle seul |
| Refresh token aussi expiré | Recliquer **Get New Access Token** (re-login) |
| **Changer de rôle** (agent ↔ promoteur) | Refaire **Get New Access Token** avec l'autre utilisateur |

> Astuce : pour vérifier qu'une variable est résolue, survole `{{baseUrl}}`
> dans la barre d'URL — Postman affiche la valeur en jaune.

### 3.6 Équivalent en ligne de commande (`curl`)

Une fois le token copié :
```bash
TOKEN="eyJhbGciOi..."   # access token JWT
curl -H "Authorization: Bearer $TOKEN" {BASE}/promoteurs
```

---

## 4. Endpoints PUBLICS (sans token, même sous profil `keycloak`)

Définis explicitement dans `KeycloakSecurityConfig.configure()`.

| Méthode | URL | Description |
|---|---|---|
| `GET` | `{BASE}/repertoire` | Répertoire public des établissements accrédités. Query optionnel `?region=` |
| `GET` | `{BASE}/repertoire/export.csv` | Export CSV du répertoire |
| `GET` | `{BASE}/repertoire/export.xlsx` | Export Excel du répertoire |
| `GET` | `{BASE}/arretes/verifier/{numero}` | Vérification publique d'un arrêté (cible du QR code) |
| `POST` | `{BASE}/paiements/callback` | Callback de l'agrégateur Faso Arzéka (query `?reference=`) |
| `GET` | `.../swagger-ui.html` | Documentation Swagger UI |
| `GET` | `.../v3/api-docs` | Spec OpenAPI |
| `GET` | `.../actuator/health` | Sonde de santé |
| `GET` | `.../h2-console` | Console H2 (profil dev/H2 uniquement) |

Exemple :
```bash
curl "{BASE}/repertoire?region=Centre"
curl "{BASE}/arretes/verifier/BUR-RES-2026-0001"
```

> ⚠️ Le téléchargement du **PDF** d'arrêté (`GET /arretes/{numero}/pdf`)
> n'est **pas** public : seule la route `/verifier/**` l'est. Le PDF exige
> donc un token sous profil `keycloak`.

---

## 5. Endpoints PRIVÉS — Workflow d'accréditation

Base : `{BASE}/workflow/demandes`. Chaque action = une transition de la
machine à états du dossier.

| Méthode | URL | Rôle requis | Entrée |
|---|---|---|---|
| `POST` | `/workflow/demandes/brouillon` | PROMOTEUR / AGENT_INSTRUCTEUR / ADMIN | JSON `{ "libelleDemande": "..." }` |
| `POST` | `/workflow/demandes/{id}/soumettre` | PROMOTEUR / AGENT / ADMIN | — |
| `DELETE` | `/workflow/demandes/{id}/brouillon` | *(authentifié)* | supprime un brouillon (refusé si déjà soumis) |
| `POST` | `/workflow/demandes/{id}/prendre-en-instruction` | *(authentifié)* | action agent |
| `POST` | `/workflow/demandes/{id}/demander-complements` | *(authentifié)* | `?motif=...` ou JSON `{ "motif": "..." }` |
| `POST` | `/workflow/demandes/{id}/soumettre-complements` | *(authentifié)* | action promoteur |
| `POST` | `/workflow/demandes/{id}/transmettre-commission` | *(authentifié)* | action agent |
| `POST` | `/workflow/demandes/{id}/uploader-resultats` | *(authentifié)* | `?avis=FAVORABLE` \| `DEFAVORABLE` |
| `POST` | `/workflow/demandes/{id}/uploader-resultats-fichier` | *(authentifié)* | multipart `fichier` + `?avis=FAVORABLE` |
| `GET` | `/workflow/demandes/{id}/resultats-fichier` | *(authentifié)* | télécharge le fichier de délibération |
| `POST` | `/workflow/demandes/{id}/finaliser` | *(authentifié)* | `?favorable=true&motif=...` (génère l'arrêté si favorable) |

Exemple de bout en bout :
```bash
# 1) créer un brouillon
curl -X POST -H "Authorization: Bearer $TOKEN" -H "Content-Type: application/json" \
     -d '{"libelleDemande":"ISIG Ouaga - création"}' \
     {BASE}/workflow/demandes/brouillon
# → renvoie { "idDemandeAccreditation": 1, ... }

# 2) soumettre
curl -X POST -H "Authorization: Bearer $TOKEN" {BASE}/workflow/demandes/1/soumettre

# 3) (agent) prendre en instruction
curl -X POST -H "Authorization: Bearer $TOKEN" {BASE}/workflow/demandes/1/prendre-en-instruction

# 4) (agent) finaliser favorablement
curl -X POST -H "Authorization: Bearer $TOKEN" \
     "{BASE}/workflow/demandes/1/finaliser?favorable=true"
```

---

## 6. Endpoints PRIVÉS — Paiements

Base : `{BASE}/paiements`. Modes valides : `MOBILE_MONEY`, `CARTE_BANCAIRE`.

| Méthode | URL | Rôle requis | Paramètres |
|---|---|---|---|
| `POST` | `/paiements/initier` | PROMOTEUR / AGENT / ADMIN | `?idDemande=1&mode=MOBILE_MONEY` |
| `POST` | `/paiements/simuler` | PROMOTEUR / AGENT / ADMIN | `?idDemande=1&mode=MOBILE_MONEY` (crée + valide) |
| `POST` | `/paiements/callback` | **public** | `?reference=...` (appelé par Faso Arzéka) |

```bash
curl -X POST -H "Authorization: Bearer $TOKEN" \
     "{BASE}/paiements/simuler?idDemande=1&mode=MOBILE_MONEY"
```

---

## 7. Endpoints PRIVÉS — Administration paramétrable

### Critères d'éligibilité — `{BASE}/criteres-eligibilite`

| Méthode | URL | Body / Param |
|---|---|---|
| `GET` | `/criteres-eligibilite` | liste tous les critères |
| `POST` | `/criteres-eligibilite` | JSON (voir ci-dessous) |
| `DELETE` | `/criteres-eligibilite/{id}` | — |

```json
{
  "libelle": "Diplôme du responsable",
  "categorie": "PIECE",
  "niveau": "OBLIGATOIRE",
  "dateEntreeVigueur": "2026-01-01",
  "idTypeDemande": 1,
  "actif": true
}
```

### Frais d'analyse (tarifs) — `{BASE}/frais-analyse`

| Méthode | URL | Body / Param |
|---|---|---|
| `GET` | `/frais-analyse` | liste tous les tarifs |
| `POST` | `/frais-analyse` | JSON `{ "montant": 50000, "dateEntreeVigueur": "2026-01-01", "idTypeDemande": 1 }` |
| `DELETE` | `/frais-analyse/{id}` | — |

---

## 8. Endpoints PRIVÉS — Demandes & Documents

### Demandes — `{BASE}/demande-accreditations`

| Méthode | URL | Notes |
|---|---|---|
| `GET` | `/demande-accreditations` | liste |
| `GET` | `/demande-accreditations/{id}` | détail |
| `POST` | `/demande-accreditations/depot` | **multipart** : `createDemandeAccreditationDTO` (JSON) + `documentsJoints` (fichiers) + `metadata` (JSON nom_fichier→type) |
| `POST` | `/demande-accreditations/simpleCreation` | JSON `DemandeAccreditationDTO` |
| `PUT` | `/demande-accreditations/{id}` | JSON |
| `DELETE` | `/demande-accreditations/{id}` | — |
| `GET` | `/demande-accreditations/{id}/export.csv` | export CSV du dossier |

### Documents — `{BASE}/documents`

| Méthode | URL | Notes |
|---|---|---|
| `GET` | `/documents` | liste |
| `GET` | `/documents/{id}` | métadonnées |
| `GET` | `/documents/{id}/contenu` | contenu binaire du fichier |
| `GET` | `/documents/demande/{idDemande}` | documents d'une demande |
| `POST` | `/documents` | création |
| `PUT` | `/documents/{id}` | mise à jour |
| `DELETE` | `/documents/{id}` | — |

### Arrêtés — `{BASE}/arretes`

| Méthode | URL | Public ? |
|---|---|---|
| `GET` | `/arretes/{numero}/pdf` | privé (token requis) |
| `GET` | `/arretes/verifier/{numero}` | **public** |

---

## 9. Endpoints PRIVÉS — Référentiels CRUD

Ces controllers suivent **tous le même patron REST** :

| Méthode | URL | Action |
|---|---|---|
| `GET` | `{ressource}` | lister |
| `GET` | `{ressource}/{id}` | détail |
| `POST` | `{ressource}` | créer (JSON) |
| `PUT` | `{ressource}/{id}` | modifier (JSON) |
| `DELETE` | `{ressource}/{id}` | supprimer |

Ressources concernées (préfixées par `{BASE}`) :

| Ressource | URL |
|---|---|
| Années | `/annees` |
| Promoteurs | `/promoteurs` |
| Établissements | `/etablissements` |
| Responsables d'établissement | `/responsable-etablissement` |
| Sessions d'accréditation | `/session-accreditation` |
| Dossiers de suivi | `/dossier-suivis` |
| Notifications | `/notifications` |
| Types de demande | `/type-demandes` |
| Types de document | `/type-documents` |
| Types d'établissement | `/type-etablissements` |
| Types de notification | `/type-notifications` |
| Types de recherche | `/type-recherches` |

Exemple :
```bash
curl -H "Authorization: Bearer $TOKEN" {BASE}/type-demandes
```

---

## 10. Anomalies repérées dans le code (à vérifier, NON corrigées ici)

> Signalées pour info — à traiter dans une tâche dédiée, pas dans cette doc.

1. **`PromoteurController` — DELETE mal préfixé.** Le mapping est
   `@DeleteMapping(EndpointConfig.PROMOTEUR + "/{id}")`, ce qui produit
   l'URL `{BASE}/promoteurs/promoteurs/{id}` (le segment `promoteurs` est
   dupliqué) au lieu de `{BASE}/promoteurs/{id}` attendu. Les autres verbes
   du même controller sont corrects.

2. **`@PreAuthorize` incomplet.** Sous profil `keycloak`, seuls
   `workflow/demandes/{brouillon, soumettre}` et `paiements/{initier,
   simuler}` portent une contrainte de rôle. Toutes les autres actions
   « agent » (prendre-en-instruction, finaliser…) sont seulement
   `authenticated()` — un PROMOTEUR pourrait les appeler. Un commentaire
   dans `DemandeWorkflowController` mentionne déjà ce point comme « à
   ajouter quand on activera Keycloak ».
