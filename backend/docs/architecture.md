# Architecture de la plateforme d'accréditation

## Vue d'ensemble

```
┌─────────────┐         ┌─────────────┐         ┌──────────────┐
│   React     │ ──HTTP─▶│ Spring Boot │ ──JDBC─▶│  PostgreSQL  │
│   (Vite)    │         │   API REST  │         │              │
└──────┬──────┘         └──────┬──────┘         └──────────────┘
       │                       │
       │ OIDC                  │ SMTP
       ▼                       ▼
┌─────────────┐         ┌──────────────┐
│  Keycloak   │         │   MailHog    │
│   (SSO)     │         │  (dev only)  │
└─────────────┘         └──────────────┘
```

## Backend — couches

```
Controller (REST)
   │
   ▼
Service (logique métier + workflow state machine)
   │
   ▼
Repository (Spring Data JPA)
   │
   ▼
Entity (mapping JPA des tables)
```

### Conventions

- Aucune entité n'est exposée directement ; les DTOs sont la frontière.
- Toute transition de statut sur une demande passe par `DemandeWorkflow`.
- Toute action critique appelle `AuditService.tracer(...)` (cahier §6.3.2).
- Les migrations Flyway sont versionnées et immuables (jamais éditer V1
  après livraison ; créer V4, V5...).

## Workflow d'une demande

Voir [README.md](../README.md) section « Workflow d'accréditation modélisé ».

## Services principaux

| Service | Rôle |
|---|---|
| [DemandeWorkflowService](../backend/src/main/java/univ/gov/campusfaso/accreditations_service/service/DemandeWorkflowService.java) | Orchestre les transitions de statut. Pivot du métier. |
| [ArreteService](../backend/src/main/java/univ/gov/campusfaso/accreditations_service/service/ArreteService.java) | Génère le PDF de l'arrêté + QR Code. |
| [NumeroAccreditationService](../backend/src/main/java/univ/gov/campusfaso/accreditations_service/service/NumeroAccreditationService.java) | Produit le numéro unique BUR-RES-AAAA-XXXX. |
| [QrCodeService](../backend/src/main/java/univ/gov/campusfaso/accreditations_service/service/QrCodeService.java) | Encode l'URL de vérification en QR Code. |
| [EmailService](../backend/src/main/java/univ/gov/campusfaso/accreditations_service/service/EmailService.java) | Envoi des notifications. Tolérant aux pannes SMTP. |
| [PaiementService](../backend/src/main/java/univ/gov/campusfaso/accreditations_service/service/paiement/PaiementService.java) | Initie et confirme les paiements. Idempotent. |
| [CritereEligibiliteService](../backend/src/main/java/univ/gov/campusfaso/accreditations_service/service/CritereEligibiliteService.java) | Vérifie la conformité d'une demande avant soumission. |
| [RepertoireService](../backend/src/main/java/univ/gov/campusfaso/accreditations_service/service/RepertoireService.java) | Liste + export CSV/Excel des établissements accrédités. |
| [AuditService](../backend/src/main/java/univ/gov/campusfaso/accreditations_service/service/AuditService.java) | Trace immuable des actions critiques. |

## Intégration Faso Arzéka (paiement)

L'intégration est volontairement isolée derrière une interface :

- [FasoArzekaClient](../backend/src/main/java/univ/gov/campusfaso/accreditations_service/service/paiement/FasoArzekaClient.java) :
  contrat minimal (initierPaiement, consulterStatut)
- [FasoArzekaMockClient](../backend/src/main/java/univ/gov/campusfaso/accreditations_service/service/paiement/FasoArzekaMockClient.java) :
  implémentation factice locale en attendant la doc officielle

Pour passer en production, remplacer le `@Component` du mock par une
implémentation HTTP réelle (RestTemplate/WebClient + signature HMAC selon
le standard Faso Arzéka).

## Sécurité

- **Authentification** : Keycloak (OIDC) avec 3 rôles (`ADMIN`,
  `AGENT_INSTRUCTEUR`, `PROMOTEUR`). Voir le realm importé dans
  [docker/keycloak/realm-mesri.json](../docker/keycloak/realm-mesri.json).
- **Autorisation** : annotations `@PreAuthorize` sur les controllers
  (à compléter à mesure que les rôles cibles sont confirmés).
- **Stockage des fichiers** : les PDF d'arrêtés sont écrits dans
  `accreditations/uploads/arretes/`. Pour la prod, monter un volume
  séparé (NFS, S3 compatible, etc.).
- **Pas de secrets en clair** : utiliser les variables d'environnement
  (`SPRING_DATASOURCE_PASSWORD`, etc.) injectées par Docker Compose ou
  Kubernetes.

## Migrations Flyway

| Version | Fichier | Contenu |
|---|---|---|
| V1 | [V1__init_schema.sql](../backend/src/main/resources/db/migration/V1__init_schema.sql) | Schéma de base (tables de référence, acteurs, workflow) |
| V2 | [V2__paiement_arrete_critere_audit.sql](../backend/src/main/resources/db/migration/V2__paiement_arrete_critere_audit.sql) | Paiement, Arrêté, Critères, Journal d'audit + colonnes décision |
| V3 | [V3__seed_donnees_initiales.sql](../backend/src/main/resources/db/migration/V3__seed_donnees_initiales.sql) | Données de référence (catalogues lookup) |

## Points laissés ouverts (TODO)

- **Faso Arzéka** : implémentation réelle attend la doc officielle.
- **Sécurisation `@PreAuthorize`** : à activer par méthode controller
  une fois les groupes Keycloak validés.
- **DTOs et MapStruct/ModelMapper** : on retourne actuellement les
  entités JPA. À remplacer par des DTOs explicites avant la mise en prod.
- **Templates email HTML** : actuellement on envoie du texte brut.
- **Endpoint « mes demandes »** filtré par le promoteur connecté.
- **Renouvellement automatique** des accréditations (notif J-30).
