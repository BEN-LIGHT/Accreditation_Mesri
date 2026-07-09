-- =====================================================================
-- V1 : Schéma initial de la plateforme d'accréditation MESRI/DGRI.
--
-- Objectif : refléter le modèle JPA actuel pour que l'application
-- démarre sans recourir à 'ddl-auto: update'.
--
-- Convention de nommage :
--   - tous les identifiants sont en snake_case ASCII (lowercase) ;
--   - colonnes d'audit héritées de AbstractAuditingEntity :
--       created_by, created_date, last_modified_by, last_modified_date,
--       statut (FK vers la table statut).
--
-- Sections :
--   1. Tables de référence (statut, tech_tables, types, année)
--   2. Acteurs métier (promoteur, établissement, responsable, users)
--   3. Workflow d'accréditation (session, demande, dossier, doc, notif)
--   4. Index utiles
-- =====================================================================


-- =====================================================================
-- 1) TABLES DE RÉFÉRENCE
-- =====================================================================

-- Statut générique d'une ligne (ACTIF=1, INACTIF=2). Toutes les autres
-- tables possèdent une colonne 'statut' (FK) héritée de AbstractAuditingEntity.
CREATE TABLE statut (
    id_statut  INTEGER PRIMARY KEY,
    lb_statut  VARCHAR(255)
);

INSERT INTO statut (id_statut, lb_statut) VALUES (1, 'ACTIF');
INSERT INTO statut (id_statut, lb_statut) VALUES (2, 'INACTIF');


-- Table technique générique (entité TechTables). Conservée pour
-- compatibilité avec le code existant ; non utilisée par le workflow.
CREATE SEQUENCE sequence_tech_tables START WITH 101 INCREMENT BY 1;

-- L'ID est généré par Hibernate via @SequenceGenerator, donc pas de DEFAULT en colonne.
CREATE TABLE tech_tables (
    id_tech_tables      INTEGER PRIMARY KEY,
    nom_tech_tables     VARCHAR(255),
    description         VARCHAR(255),
    fg_tables           BOOLEAN,
    created_by          VARCHAR(50)  NOT NULL,
    created_date        TIMESTAMP    NOT NULL,
    last_modified_by    VARCHAR(50),
    last_modified_date  TIMESTAMP,
    statut              INTEGER REFERENCES statut(id_statut)
);


-- Année administrative (utilisée pour grouper sessions et dossiers).
CREATE TABLE annee (
    id_annee            BIGSERIAL PRIMARY KEY,
    libelle_annee       VARCHAR(255),
    created_by          VARCHAR(50)  NOT NULL,
    created_date        TIMESTAMP    NOT NULL,
    last_modified_by    VARCHAR(50),
    last_modified_date  TIMESTAMP,
    statut              INTEGER REFERENCES statut(id_statut)
);


-- Catalogue paramétrable des types de demande (création, ouverture,
-- extension, transfert, etc.). Aligné §6.1.2 du cahier des charges.
CREATE TABLE type_demande (
    id_type_demande         BIGSERIAL PRIMARY KEY,
    libelle_type_demande    VARCHAR(255),
    created_by              VARCHAR(50)  NOT NULL,
    created_date            TIMESTAMP    NOT NULL,
    last_modified_by        VARCHAR(50),
    last_modified_date      TIMESTAMP,
    statut                  INTEGER REFERENCES statut(id_statut)
);


-- Catalogue paramétrable des types de pièces justificatives.
CREATE TABLE type_document (
    id_type_document         BIGSERIAL PRIMARY KEY,
    libelle_type_document    VARCHAR(255),
    created_by               VARCHAR(50)  NOT NULL,
    created_date             TIMESTAMP    NOT NULL,
    last_modified_by         VARCHAR(50),
    last_modified_date       TIMESTAMP,
    statut                   INTEGER REFERENCES statut(id_statut)
);


-- Catalogue des types d'établissement (réservé pour évolution future).
CREATE TABLE type_etablissement (
    id_type_etablissement         BIGSERIAL PRIMARY KEY,
    libelle_type_etablissement    VARCHAR(255),
    created_by                    VARCHAR(50)  NOT NULL,
    created_date                  TIMESTAMP    NOT NULL,
    last_modified_by              VARCHAR(50),
    last_modified_date            TIMESTAMP,
    statut                        INTEGER REFERENCES statut(id_statut)
);


-- Catalogue des types de notification (création, complément, décision...).
CREATE TABLE type_notification (
    id_type_notification         BIGSERIAL PRIMARY KEY,
    libelle_type_notification    VARCHAR(255),
    created_by                   VARCHAR(50)  NOT NULL,
    created_date                 TIMESTAMP    NOT NULL,
    last_modified_by             VARCHAR(50),
    last_modified_date           TIMESTAMP,
    statut                       INTEGER REFERENCES statut(id_statut)
);


-- Domaines de recherche utilisés pour qualifier un établissement.
-- Sert notamment au filtrage du répertoire public (§6.4).
CREATE TABLE type_recherche (
    id_type_recherche         BIGSERIAL PRIMARY KEY,
    libelle_type_recherche    VARCHAR(255),
    created_by                VARCHAR(50)  NOT NULL,
    created_date              TIMESTAMP    NOT NULL,
    last_modified_by          VARCHAR(50),
    last_modified_date        TIMESTAMP,
    statut                    INTEGER REFERENCES statut(id_statut)
);


-- =====================================================================
-- 2) ACTEURS MÉTIER
-- =====================================================================

-- Promoteur : personne physique ou morale qui porte une demande
-- d'accréditation pour un établissement (cahier §2).
CREATE TABLE promoteur (
    id_promoteur          BIGSERIAL PRIMARY KEY,
    nom_promoteur         VARCHAR(255) NOT NULL,
    prenom_promoteur      VARCHAR(255) NOT NULL,
    telephone             VARCHAR(255),
    grade_promoteur       VARCHAR(255),
    national              BOOLEAN,
    email                 VARCHAR(255) NOT NULL UNIQUE,
    adresse               VARCHAR(255),
    type_promoteur        VARCHAR(50),  -- enum ETypePromoteur (PHYSIQUE, MORALE)
    created_by            VARCHAR(50)  NOT NULL,
    created_date          TIMESTAMP    NOT NULL,
    last_modified_by      VARCHAR(50),
    last_modified_date    TIMESTAMP,
    statut                INTEGER REFERENCES statut(id_statut)
);


-- Établissement privé de recherche, rattaché à un unique promoteur.
CREATE TABLE etablissement (
    id_etablissement          BIGSERIAL PRIMARY KEY,
    nom_etablissement         VARCHAR(255) NOT NULL,
    sigle                     VARCHAR(255),
    statut_juridique          VARCHAR(50)  NOT NULL,  -- enum EStatutJuridique
    region                    VARCHAR(255) NOT NULL,
    province                  VARCHAR(255) NOT NULL,
    commune                   VARCHAR(255) NOT NULL,
    adresse_etablissement     VARCHAR(255),
    telephone_etablissement   VARCHAR(255) NOT NULL,
    fax                       VARCHAR(255),
    site_web                  VARCHAR(255),
    email_etablissement       VARCHAR(255) NOT NULL UNIQUE,
    date_creation             DATE         NOT NULL,
    lien_arrete_creation      VARCHAR(255),
    statut_etablissement      VARCHAR(50),  -- enum EStatutEtablissement
    id_promoteur              BIGINT NOT NULL REFERENCES promoteur(id_promoteur),
    id_type_etablissement     BIGINT NOT NULL REFERENCES type_etablissement(id_type_etablissement),
    id_type_recherche         BIGINT NOT NULL REFERENCES type_recherche(id_type_recherche),
    created_by                VARCHAR(50)  NOT NULL,
    created_date              TIMESTAMP    NOT NULL,
    last_modified_by          VARCHAR(50),
    last_modified_date        TIMESTAMP,
    statut                    INTEGER REFERENCES statut(id_statut)
);


-- Responsable d'établissement : la personne physique qui dirige
-- l'établissement (le promoteur peut être une personne morale).
CREATE TABLE responsable_etablissement (
    id_responsable_etablissement   BIGSERIAL PRIMARY KEY,
    nom                            VARCHAR(255) NOT NULL,
    prenom                         VARCHAR(255) NOT NULL,
    titre                          VARCHAR(255),
    grade_responsable              VARCHAR(255),
    date_nomination                DATE         NOT NULL,
    telephone                      VARCHAR(255),
    email                          VARCHAR(255) NOT NULL UNIQUE,
    id_etablissement               BIGINT NOT NULL REFERENCES etablissement(id_etablissement),
    created_by                     VARCHAR(50)  NOT NULL,
    created_date                   TIMESTAMP    NOT NULL,
    last_modified_by               VARCHAR(50),
    last_modified_date             TIMESTAMP,
    statut                         INTEGER REFERENCES statut(id_statut)
);


-- Profil utilisateur lié au compte SSO (Keycloak). Le champ 'password'
-- est conservé pour compatibilité ; l'authentification réelle se fait
-- via Keycloak. Sera simplifié à l'étape 4 (sécurité).
CREATE SEQUENCE seq_secure_user START WITH 1000000000 INCREMENT BY 1;

-- L'ID est généré par Hibernate via @SequenceGenerator (cf. entité User).
CREATE TABLE users (
    id                    BIGINT PRIMARY KEY,
    nom                   VARCHAR(255),
    prenom                VARCHAR(255),
    username              VARCHAR(255) UNIQUE,
    password              VARCHAR(255),
    role                  VARCHAR(50),   -- ADMIN ou PROMOTEUR (enum ERole)
    active                BOOLEAN,
    email                 VARCHAR(255) UNIQUE,
    id_promoteur          BIGINT REFERENCES promoteur(id_promoteur),
    created_by            VARCHAR(50)  NOT NULL,
    created_date          TIMESTAMP    NOT NULL,
    last_modified_by      VARCHAR(50),
    last_modified_date    TIMESTAMP,
    statut                INTEGER REFERENCES statut(id_statut)
);


-- =====================================================================
-- 3) WORKFLOW D'ACCRÉDITATION
-- =====================================================================

-- Session d'accréditation : période de traitement d'un lot de demandes,
-- rattachée à une année. Conservée à la demande du commanditaire.
CREATE TABLE session_accreditation (
    id_session             BIGSERIAL PRIMARY KEY,
    libelle_session        VARCHAR(255),
    description_session    VARCHAR(255),
    date_ouverture         DATE,
    date_fermeture         DATE,
    id_annee               BIGINT NOT NULL REFERENCES annee(id_annee),
    etat_session           VARCHAR(50),   -- enum EEtatSession (OUVERT, FERME)
    created_by             VARCHAR(50)  NOT NULL,
    created_date           TIMESTAMP    NOT NULL,
    last_modified_by       VARCHAR(50),
    last_modified_date     TIMESTAMP,
    statut                 INTEGER REFERENCES statut(id_statut)
);


-- Demande d'accréditation : l'agrégat racine du workflow.
-- Le statut suit l'enum EStatutDemande (sera étoffé en V2 pour coller
-- au cycle de vie du cahier §5.2).
CREATE TABLE demande_accreditation (
    id_demande_accreditation     BIGSERIAL PRIMARY KEY,
    libelle_demande              VARCHAR(255),
    date_soumission              TIMESTAMP,
    statut_demande               VARCHAR(50),   -- enum EStatutDemande
    avis                         VARCHAR(50),   -- enum EAvis (FAVORABLE, DEFAVORABLE)
    id_session                   BIGINT NOT NULL REFERENCES session_accreditation(id_session),
    id_type_demande              BIGINT NOT NULL REFERENCES type_demande(id_type_demande),
    id_promoteur                 BIGINT NOT NULL REFERENCES promoteur(id_promoteur),
    id_etablissement             BIGINT NOT NULL REFERENCES etablissement(id_etablissement),
    created_by                   VARCHAR(50)  NOT NULL,
    created_date                 TIMESTAMP    NOT NULL,
    last_modified_by             VARCHAR(50),
    last_modified_date           TIMESTAMP,
    statut                       INTEGER REFERENCES statut(id_statut)
);


-- Dossier de suivi : trace administrative d'un établissement,
-- regroupant des pièces hors d'une demande spécifique.
CREATE TABLE dossier_suivi (
    id_dossier_suivi             BIGSERIAL PRIMARY KEY,
    libelle_dossier_suivi        VARCHAR(255),
    description_dossier_suivi    VARCHAR(255),
    id_annee                     BIGINT NOT NULL REFERENCES annee(id_annee),
    id_etablissement             BIGINT NOT NULL REFERENCES etablissement(id_etablissement),
    created_by                   VARCHAR(50)  NOT NULL,
    created_date                 TIMESTAMP    NOT NULL,
    last_modified_by             VARCHAR(50),
    last_modified_date           TIMESTAMP,
    statut                       INTEGER REFERENCES statut(id_statut)
);


-- Notification : message envoyé à un acteur du workflow. Sera enrichie
-- en V2 pour distinguer le canal (interne plateforme vs email) et l'état
-- de lecture / envoi.
CREATE TABLE notification (
    id_notification              BIGSERIAL PRIMARY KEY,
    message                      VARCHAR(2000),
    date_envoi                   TIMESTAMP,
    id_type_notification         BIGINT NOT NULL REFERENCES type_notification(id_type_notification),
    id_demande_accreditation     BIGINT NOT NULL REFERENCES demande_accreditation(id_demande_accreditation),
    created_by                   VARCHAR(50)  NOT NULL,
    created_date                 TIMESTAMP    NOT NULL,
    last_modified_by             VARCHAR(50),
    last_modified_date           TIMESTAMP,
    statut                       INTEGER REFERENCES statut(id_statut)
);


-- Document : pièce justificative téléversée. Peut être rattachée à une
-- demande, à un dossier de suivi ou à une notification (FK optionnelles).
CREATE TABLE document (
    id_document                   BIGSERIAL PRIMARY KEY,
    nom_document                  VARCHAR(255),
    date_depot                    TIMESTAMP,
    lien_document                 VARCHAR(500),
    id_type_document              BIGINT NOT NULL REFERENCES type_document(id_type_document),
    id_demande_accreditation      BIGINT REFERENCES demande_accreditation(id_demande_accreditation),
    id_notification               BIGINT REFERENCES notification(id_notification),
    id_dossier_suivi              BIGINT REFERENCES dossier_suivi(id_dossier_suivi),
    created_by                    VARCHAR(50)  NOT NULL,
    created_date                  TIMESTAMP    NOT NULL,
    last_modified_by              VARCHAR(50),
    last_modified_date            TIMESTAMP,
    statut                        INTEGER REFERENCES statut(id_statut)
);


-- =====================================================================
-- 4) INDEX UTILES POUR LES REQUÊTES FRÉQUENTES
-- =====================================================================

-- Recherche des demandes par promoteur (espace personnel, §6.1.3).
CREATE INDEX idx_demande_promoteur     ON demande_accreditation (id_promoteur);
-- Filtrage par statut côté agent instructeur (file d'instruction, §6.2).
CREATE INDEX idx_demande_statut        ON demande_accreditation (statut_demande);
-- Recherche d'un établissement par région (répertoire, §6.4).
CREATE INDEX idx_etablissement_region  ON etablissement (region);
-- Notifications d'une demande triées par date.
CREATE INDEX idx_notification_demande  ON notification (id_demande_accreditation);
-- Documents rattachés à une demande.
CREATE INDEX idx_document_demande      ON document (id_demande_accreditation);
