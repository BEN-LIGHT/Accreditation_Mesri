# Documentation Swagger — Service DGRI Accréditations

> Généré à partir du code des contrôleurs (`backend/src/main/java/.../controller/`).
> Toute modification d'un contrôleur doit être répercutée ici.

---

## 1. Accéder au Swagger

Le projet utilise **springdoc-openapi-ui `1.6.15`**. Deux URL sont exposées :

| Usage | Chemin (à ajouter après la base) |
|-------|----------------------------------|
| 🖥️ Interface web Swagger UI | `/swagger-ui/index.html` (ou `/swagger-ui.html`) |
| 📄 Spécification OpenAPI JSON (import Postman) | `/v3/api-docs` |

### Bases selon l'environnement

Le port est **8083** et le `context-path` est **`/service/api/dgri`** (voir `application-dev.yml`).

| Environnement | Base |
|---------------|------|
| 🧪 Local (profil `dev`) | `http://localhost:8083/service/api/dgri` |
| 🌐 Production / staging | `https://api2.campusfaso.bf:8092/service/api/dgri` |

**URL Swagger complètes :**

- Local : `http://localhost:8083/service/api/dgri/swagger-ui/index.html`
- Prod  : `https://api2.campusfaso.bf:8092/service/api/dgri/swagger-ui/index.html`
- Spec JSON (prod) : `https://api2.campusfaso.bf:8092/service/api/dgri/v3/api-docs`

---

## 2. Authentification (Keycloak)

- **Profil `dev`** (`SecurityConfig`) → `.anyRequest().permitAll()` : Swagger et toutes les API sont **ouverts, sans token**. Pratique pour tester en local avec Postman.
- **Profil `keycloak`** (démarrage avec `-Dspring.profiles.active=dev,keycloak`) → OAuth2 Resource Server actif : il faut un **Bearer token** valide.

### Se connecter à une API protégée depuis Swagger UI
1. Ouvrir Swagger UI.
2. Cliquer sur le bouton **Authorize** (cadenas) en haut à droite.
3. Coller un token d'accès Keycloak au format `Bearer <access_token>`.
4. Toutes les requêtes « Try it out » enverront alors l'en-tête `Authorization`.

> Pour obtenir un token : flux OAuth2 « password » ou « authorization_code » sur ton realm Keycloak (`mesri`).

---

## 3. Se connecter avec un client externe

### Postman
1. **Import → Link**.
2. Coller l'URL de la spec JSON : `.../service/api/dgri/v3/api-docs`.
3. Postman génère une collection avec tous les endpoints ci-dessous.
4. Pour les API protégées : onglet **Authorization → Bearer Token**.

### cURL (exemple)
```bash
curl -X GET \
  "http://localhost:8083/service/api/dgri/dgri-accreditations/etablissements" \
  -H "Accept: application/json"
# En mode keycloak, ajouter :  -H "Authorization: Bearer <token>"
```

---

## 4. Préfixe commun à toutes les API métier

Tous les contrôleurs partagent le préfixe **`/dgri-accreditations`** (constante `URI_PREFIX`).
Chemin complet d'un endpoint =

```
<BASE>  +  /dgri-accreditations  +  <ressource>  +  <sous-chemin>
```

Exemple : `http://localhost:8083/service/api/dgri/dgri-accreditations/etablissements/1`

Dans les tableaux ci-dessous, la colonne **Chemin** est **relative à `<BASE>/dgri-accreditations`**.

---

## 5. Liste des API

### 5.1 Demandes d'accréditation — `/demande-accreditations`
| Méthode | Chemin | Description |
|---------|--------|-------------|
| GET | `/demande-accreditations` | Liste toutes les demandes |
| GET | `/demande-accreditations/{id}` | Détail d'une demande |
| GET | `/demande-accreditations/{id}/autres-dossiers-promoteur` | Autres dossiers du même promoteur |
| GET | `/demande-accreditations/{id}/renouvellements` | Historique des renouvellements |
| POST | `/demande-accreditations/depot` | Dépôt complet (multipart) |
| POST | `/demande-accreditations/simpleCreation` | Création simple (JSON) |
| PUT | `/demande-accreditations/{id}` | Mise à jour |
| DELETE | `/demande-accreditations/{id}` | Suppression |
| GET | `/demande-accreditations/{id}/export.csv` | Export CSV d'une demande |

### 5.2 Workflow des demandes — `/workflow/demandes`
| Méthode | Chemin | Description |
|---------|--------|-------------|
| POST | `/workflow/demandes/brouillon` | Créer un brouillon |
| PUT | `/workflow/demandes/{id}/brouillon` | Mettre à jour un brouillon |
| DELETE | `/workflow/demandes/{id}/brouillon` | Supprimer un brouillon |
| POST | `/workflow/demandes/{id}/soumettre` | Soumettre la demande |
| POST | `/workflow/demandes/{id}/prendre-en-instruction` | Prise en instruction (agent) |
| POST | `/workflow/demandes/{id}/demander-complements` | Demander des compléments |
| POST | `/workflow/demandes/{id}/soumettre-complements` | Renvoyer les compléments |
| POST | `/workflow/demandes/{id}/transmettre-commission` | Transmettre à la commission |
| POST | `/workflow/demandes/{id}/uploader-resultats` | Saisir les résultats (JSON) |
| POST | `/workflow/demandes/{id}/uploader-resultats-fichier` | Joindre un fichier de résultats |
| GET | `/workflow/demandes/{id}/resultats-fichier` | Télécharger le fichier de résultats |
| GET | `/workflow/demandes/{id}/resultat-deliberation` | Résultat de délibération |
| GET | `/workflow/demandes/{id}/historique` | Historique des statuts |
| GET | `/workflow/demandes/{id}/champs-dynamiques` | Lire les champs dynamiques |
| PUT | `/workflow/demandes/{id}/champs-dynamiques` | Enregistrer les champs dynamiques |
| POST | `/workflow/demandes/{id}/finaliser` | Finaliser (arrêté) |
| POST | `/workflow/demandes/{id}/notifier-promoteur` | Notifier le promoteur |

### 5.3 Documents — `/documents`
| Méthode | Chemin | Description |
|---------|--------|-------------|
| GET | `/documents` | Liste des documents |
| GET | `/documents/{id}` | Détail d'un document |
| GET | `/documents/{id}/contenu` | Télécharger le contenu (binaire) |
| GET | `/documents/demande/{idDemande}` | Documents d'une demande |
| POST | `/documents` | Créer un document |
| PUT | `/documents/{id}` | Mettre à jour |
| DELETE | `/documents/{id}` | Supprimer |
| POST | `/documents/{id}/valider` | Valider le document |
| POST | `/documents/{id}/rejeter?motif=` | Rejeter avec motif |

### 5.4 Établissements — `/etablissements`
| Méthode | Chemin | Description |
|---------|--------|-------------|
| GET | `/etablissements` | Liste |
| GET | `/etablissements/{id}` | Détail |
| POST | `/etablissements` | Créer |
| PUT | `/etablissements/{id}` | Mettre à jour |
| DELETE | `/etablissements/{id}` | Supprimer |

### 5.5 Promoteurs — `/promoteurs`
| Méthode | Chemin | Description |
|---------|--------|-------------|
| GET | `/promoteurs` | Liste |
| GET | `/promoteurs/{id}` | Détail |
| POST | `/promoteurs` | Créer |
| PUT | `/promoteurs/{id}` | Mettre à jour |
| DELETE | `/promoteurs/{id}` | Supprimer |

### 5.6 Responsables d'établissement — `/responsable-etablissement`
| Méthode | Chemin | Description |
|---------|--------|-------------|
| GET | `/responsable-etablissement` | Liste |
| GET | `/responsable-etablissement/{id}` | Détail |
| POST | `/responsable-etablissement` | Créer |
| PUT | `/responsable-etablissement/{id}` | Mettre à jour |
| DELETE | `/responsable-etablissement/{id}` | Supprimer |

### 5.7 Commissaires / Experts — `/commissaires-experts`
| Méthode | Chemin | Description |
|---------|--------|-------------|
| GET | `/commissaires-experts` | Liste de tous les commissaires |
| GET | `/commissaires-experts/actifs` | Commissaires actifs |
| GET | `/commissaires-experts/{id}` | Détail |
| GET | `/commissaires-experts/{id}/is-active` | Statut actif/inactif |
| GET | `/commissaires-experts/specialite/{specialite}` | Par spécialité |
| GET | `/commissaires-experts/specialite/{specialite}/actifs` | Par spécialité (actifs) |
| GET | `/commissaires-experts/specialite/{specialite}/count` | Nombre par spécialité |
| POST | `/commissaires-experts` | Créer |
| PUT | `/commissaires-experts/{id}` | Mettre à jour |
| PATCH | `/commissaires-experts/{id}/activate` | Activer |
| PATCH | `/commissaires-experts/{id}/deactivate` | Désactiver |
| DELETE | `/commissaires-experts/{id}` | Supprimer |
| POST | `/commissaires-experts/{idCommissaire}/affectations?idDemande=` | Affecter un dossier |
| GET | `/commissaires-experts/{idCommissaire}/affectations` | Affectations d'un commissaire |
| GET | `/commissaires-experts/moi/affectations` | Mes affectations (JWT) |
| POST | `/commissaires-experts/affectations/{idAffectation}/evaluer` | Évaluer une affectation |

### 5.8 Équipes — `/equipes`
| Méthode | Chemin | Description |
|---------|--------|-------------|
| GET | `/equipes` | Liste |
| GET | `/equipes/{id}` | Détail |
| POST | `/equipes` | Créer |
| PUT | `/equipes/{id}` | Mettre à jour |
| DELETE | `/equipes/{id}` | Supprimer |

### 5.9 Sessions d'accréditation — `/session-accreditation`
| Méthode | Chemin | Description |
|---------|--------|-------------|
| GET | `/session-accreditation` | Liste |
| GET | `/session-accreditation/{id}` | Détail |
| POST | `/session-accreditation` | Créer |
| PUT | `/session-accreditation/{id}` | Mettre à jour |
| DELETE | `/session-accreditation/{id}` | Supprimer |

### 5.10 Dossiers de suivi — `/dossier-suivis`
| Méthode | Chemin | Description |
|---------|--------|-------------|
| GET | `/dossier-suivis` | Liste |
| GET | `/dossier-suivis/{id}` | Détail |
| POST | `/dossier-suivis` | Créer |
| PUT | `/dossier-suivis/{id}` | Mettre à jour |
| DELETE | `/dossier-suivis/{id}` | Supprimer |

### 5.11 Notifications — `/notifications`
| Méthode | Chemin | Description |
|---------|--------|-------------|
| GET | `/notifications` | Liste |
| GET | `/notifications/{id}` | Détail |
| POST | `/notifications` | Créer |
| PUT | `/notifications/{id}` | Mettre à jour |
| DELETE | `/notifications/{id}` | Supprimer |
| GET | `/notifications/stream?canal=` | Flux temps réel (SSE) |
| GET | `/notifications/mes-notifications?email=` | Mes notifications (promoteur) |
| GET | `/notifications/mes-notifications-commissaire?email=` | Mes notifications (commissaire) |
| GET | `/notifications/mes-notifications-agent` | Notifications de l'agent connecté |
| PUT | `/notifications/{id}/lue` | Marquer comme lue |
| PUT | `/notifications/tout-lire?email=` | Tout marquer lu |
| PUT | `/notifications/tout-lire-commissaire?email=` | Tout marquer lu (commissaire) |
| POST | `/notifications/test-email?to=` | Envoyer un e-mail de test |

### 5.12 Paiements — `/paiements`
| Méthode | Chemin | Description |
|---------|--------|-------------|
| GET | `/paiements/montant?idDemande=` | Montant à payer |
| POST | `/paiements/initier?idDemande=` | Initier un paiement |
| POST | `/paiements/callback` | Callback serveur-à-serveur (Faso Arzéka) |
| GET | `/paiements/statut?idDemande=` | Statut du paiement |
| GET | `/paiements/{idDemande}/historique` | Historique des paiements |
| POST | `/paiements/simuler?idDemande=` | Simuler un paiement (dev) |

### 5.13 Arrêtés — `/arretes`
| Méthode | Chemin | Description |
|---------|--------|-------------|
| GET | `/arretes/{numero}/pdf` | Télécharger le PDF de l'arrêté |
| GET | `/arretes/{numero}/info` | Infos sur l'arrêté |
| GET | `/arretes/verifier/{numero}` | Vérifier l'authenticité |
| POST | `/arretes/{numero}/renouveler` | Renouveler l'arrêté |

### 5.14 Répertoire public — `/repertoire`
| Méthode | Chemin | Description |
|---------|--------|-------------|
| GET | `/repertoire?region=` | Établissements accrédités (filtre région optionnel) |
| GET | `/repertoire/export.csv` | Export CSV |
| GET | `/repertoire/export.xlsx` | Export Excel |

### 5.15 Tableau de bord — `/tableau-de-bord`
| Méthode | Chemin | Description |
|---------|--------|-------------|
| GET | `/tableau-de-bord` | Synthèse (KPI) |

### 5.16 Critères d'éligibilité — `/criteres-eligibilite`
| Méthode | Chemin | Description |
|---------|--------|-------------|
| GET | `/criteres-eligibilite` | Liste |
| POST | `/criteres-eligibilite` | Créer |
| DELETE | `/criteres-eligibilite/{id}` | Supprimer |

### 5.17 Frais d'analyse — `/frais-analyse`
| Méthode | Chemin | Description |
|---------|--------|-------------|
| GET | `/frais-analyse` | Liste |
| POST | `/frais-analyse` | Créer |
| DELETE | `/frais-analyse/{id}` | Supprimer |

### 5.18 Champs dynamiques (templates) — `/champs-dynamiques`
| Méthode | Chemin | Description |
|---------|--------|-------------|
| GET | `/champs-dynamiques` | Liste des templates (filtrable) |
| POST | `/champs-dynamiques` | Créer un template |
| DELETE | `/champs-dynamiques/{id}` | Supprimer |

### 5.19 Années — `/annees`
| Méthode | Chemin | Description |
|---------|--------|-------------|
| GET | `/annees` | Liste |
| GET | `/annees/{id}` | Détail |
| POST | `/annees` | Créer |
| PUT | `/annees/{id}` | Mettre à jour |
| DELETE | `/annees/{id}` | Supprimer |

### 5.20 Référentiels « Type-* » (CRUD identique)
Chacun expose : `GET /`, `GET /{id}`, `POST /`, `PUT /{id}`, `DELETE /{id}`.

| Ressource | Chemin de base |
|-----------|----------------|
| Type de demande | `/type-demandes` |
| Type de document | `/type-documents` |
| Type d'établissement | `/type-etablissements` |
| Type de notification | `/type-notifications` |
| Type de recherche | `/type-recherches` |
| Type de session | `/type-sessions` |
| Type d'équipe | `/type-equipes` |

---

## 6. Conventions générales

- **Format** : JSON en entrée/sortie (`application/json`), sauf endpoints de fichiers (PDF, CSV, XLSX, binaire) et le flux SSE (`text/event-stream`).
- **DTO** : les API échangent des DTO (Data Transfer Object), jamais les entités JPA directement.
- **Identifiants** : `{id}` = `Long`.
- **Erreurs** : gérées de façon centralisée (`RestExceptionHandler`) — réponse JSON structurée (`ApiError`).
- **`{numero}`** (arrêtés) : identifiant métier de l'arrêté (chaîne), pas un `id` technique.

---

## 7. Anomalie corrigée ✅

**`DELETE /promoteurs/{id}`** — auparavant, `PromoteurController` produisait un chemin **doublé**
`/promoteurs/promoteurs/{id}` : la classe est mappée sur `URI_PREFIX + PROMOTEUR`
(= `/dgri-accreditations/promoteurs`) et la méthode ajoutait encore `EndpointConfig.PROMOTEUR + "/{id}"`.
Corrigé en `@DeleteMapping("/{id}")` pour rester cohérent avec `GET`/`PUT`.

Fichier concerné : `backend/src/main/java/univ/gov/campusfaso/accreditations_service/controller/PromoteurController.java`
