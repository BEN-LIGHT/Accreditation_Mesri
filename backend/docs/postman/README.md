# Collection Postman — Plateforme d'accréditation MESRI/DGRI

## Contenu

| Fichier | Rôle |
|---|---|
| `Accreditation_MESRI.postman_collection.json` | Tous les endpoints (catalogues, promoteurs, demandes, workflow, paiement, répertoire, arrêtés) organisés en 7 dossiers numérotés |
| `Accreditation_MESRI.postman_environment.json` | Variables `baseUrl`, `token`, `idPromoteur`, `idEtablissement`, `idDemande` |

## Import dans Postman

1. **File → Import** → choisir les **deux** fichiers JSON.
2. En haut à droite, sélectionner l'environnement **« Accréditation MESRI — Local »**.
3. (Optionnel) Coller un token JWT Keycloak dans la variable `token` si la sécurité est activée.

## Scénario de test recommandé

Dérouler les dossiers **dans l'ordre** :

1. **00 — Catalogues** : vérifier que les types de demande / document / établissement sont seedés (V3).
2. **10 — Promoteurs → POST** : crée un promoteur et stocke `idPromoteur` automatiquement (script de test inclus).
3. **20 — Établissements → POST** : crée un établissement lié au promoteur précédent.
4. **30 — Demandes → POST simpleCreation** : crée un brouillon, stocke `idDemande`.
5. **40 — Workflow** : enchaîner *soumettre → prendre-en-instruction → transmettre-commission → uploader-resultats (FAVORABLE) → finaliser (favorable=true)*.
   À la dernière étape, la plateforme :
   - génère le numéro `BUR-RES-AAAA-XXXX`
   - écrit le PDF de l'arrêté dans `accreditations/uploads/arretes/`
   - envoie un email au promoteur (visible dans MailHog)
6. **60 — Répertoire** : l'établissement apparaît dans la liste avec son numéro.
7. **70 — Arrêtés** : télécharger le PDF avec le numéro affiché à l'étape 5.

## Astuces

- Les variables `idPromoteur`, `idEtablissement`, `idDemande` sont **automatiquement remplies** par des scripts de test associés aux POST.
- Pour repartir de zéro : `docker compose down -v` (supprime le volume Postgres), puis redémarrer.
