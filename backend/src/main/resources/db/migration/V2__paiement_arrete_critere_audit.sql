-- =====================================================================
-- V2 : Ajout des entités manquantes au modèle :
--
--   - paiement, frais_analyse           (module Faso Arzéka)
--   - arrete                            (sortie automatique)
--   - critere_eligibilite               (paramétrage admin DGRI)
--   - journal_audit                     (traçabilité §6.3.2)
--
-- Et enrichissement de demande_accreditation avec les champs liés à
-- la décision finale (numéro unique, dates, motifs).
-- =====================================================================


-- ---------------------------------------------------------------------
-- 1) Frais d'analyse paramétrables par type de demande.
-- ---------------------------------------------------------------------
CREATE TABLE frais_analyse (
    id_frais_analyse      BIGSERIAL PRIMARY KEY,
    montant               NUMERIC(12, 0) NOT NULL,
    date_entree_vigueur   DATE           NOT NULL,
    id_type_demande       BIGINT NOT NULL REFERENCES type_demande(id_type_demande),
    created_by            VARCHAR(50)    NOT NULL,
    created_date          TIMESTAMP      NOT NULL,
    last_modified_by      VARCHAR(50),
    last_modified_date    TIMESTAMP,
    statut                INTEGER REFERENCES statut(id_statut)
);


-- ---------------------------------------------------------------------
-- 2) Critères d'éligibilité paramétrables (§6.3.1).
-- ---------------------------------------------------------------------
CREATE TABLE critere_eligibilite (
    id_critere_eligibilite   BIGSERIAL PRIMARY KEY,
    libelle                  VARCHAR(500) NOT NULL,
    categorie                VARCHAR(50),
    niveau                   VARCHAR(50)  NOT NULL,  -- OBLIGATOIRE, RECOMMANDE, INFORMATIF
    date_entree_vigueur      DATE         NOT NULL,
    actif                    BOOLEAN      NOT NULL DEFAULT TRUE,
    id_type_demande          BIGINT NOT NULL REFERENCES type_demande(id_type_demande),
    created_by               VARCHAR(50)  NOT NULL,
    created_date             TIMESTAMP    NOT NULL,
    last_modified_by         VARCHAR(50),
    last_modified_date       TIMESTAMP,
    statut                   INTEGER REFERENCES statut(id_statut)
);

CREATE INDEX idx_critere_type_demande ON critere_eligibilite (id_type_demande);


-- ---------------------------------------------------------------------
-- 3) Enrichissement de demande_accreditation pour la décision.
-- ---------------------------------------------------------------------
-- Un ALTER TABLE par colonne : la syntaxe « ADD COLUMN ..., ADD COLUMN ... »
-- n'est pas universellement supportée (notamment H2 en mode PostgreSQL).
ALTER TABLE demande_accreditation ADD COLUMN numero_accreditation VARCHAR(50);
ALTER TABLE demande_accreditation ADD COLUMN date_decision         DATE;
ALTER TABLE demande_accreditation ADD COLUMN date_validite         DATE;
ALTER TABLE demande_accreditation ADD COLUMN date_expiration       DATE;
ALTER TABLE demande_accreditation ADD COLUMN motif_complements     VARCHAR(2000);
ALTER TABLE demande_accreditation ADD COLUMN motif_rejet           VARCHAR(2000);

ALTER TABLE demande_accreditation
    ADD CONSTRAINT uq_demande_numero UNIQUE (numero_accreditation);


-- ---------------------------------------------------------------------
-- 4) Paiement des frais d'analyse (Faso Arzéka).
-- ---------------------------------------------------------------------
CREATE TABLE paiement (
    id_paiement                 BIGSERIAL PRIMARY KEY,
    montant                     NUMERIC(12, 0) NOT NULL,
    mode_paiement               VARCHAR(50)    NOT NULL,  -- MOBILE_MONEY, CARTE_BANCAIRE
    statut_paiement             VARCHAR(50)    NOT NULL,  -- EN_ATTENTE, VALIDE, ECHOUE
    reference_externe           VARCHAR(255) UNIQUE,
    date_paiement               TIMESTAMP,
    id_demande_accreditation    BIGINT NOT NULL UNIQUE REFERENCES demande_accreditation(id_demande_accreditation),
    created_by                  VARCHAR(50)    NOT NULL,
    created_date                TIMESTAMP      NOT NULL,
    last_modified_by            VARCHAR(50),
    last_modified_date          TIMESTAMP,
    statut                      INTEGER REFERENCES statut(id_statut)
);


-- ---------------------------------------------------------------------
-- 5) Arrêté généré (§7.2).
-- ---------------------------------------------------------------------
CREATE SEQUENCE seq_arrete_numero START WITH 1 INCREMENT BY 1;

CREATE TABLE arrete (
    id_arrete                   BIGSERIAL PRIMARY KEY,
    numero_arrete               VARCHAR(50)  NOT NULL UNIQUE,
    date_signature              DATE         NOT NULL,
    date_expiration             DATE,
    chemin_pdf                  VARCHAR(500),
    url_verification            VARCHAR(500),
    id_demande_accreditation    BIGINT NOT NULL UNIQUE REFERENCES demande_accreditation(id_demande_accreditation),
    created_by                  VARCHAR(50)  NOT NULL,
    created_date                TIMESTAMP    NOT NULL,
    last_modified_by            VARCHAR(50),
    last_modified_date          TIMESTAMP,
    statut                      INTEGER REFERENCES statut(id_statut)
);


-- ---------------------------------------------------------------------
-- 6) Journal d'audit (§6.3.2) — append-only.
-- ---------------------------------------------------------------------
CREATE TABLE journal_audit (
    id_journal_audit    BIGSERIAL PRIMARY KEY,
    date_action         TIMESTAMP    NOT NULL,
    acteur              VARCHAR(100) NOT NULL,
    action              VARCHAR(100) NOT NULL,
    entite              VARCHAR(100),
    entite_id           BIGINT,
    details             VARCHAR(2000)
);

CREATE INDEX idx_audit_date    ON journal_audit (date_action);
CREATE INDEX idx_audit_acteur  ON journal_audit (acteur);
CREATE INDEX idx_audit_entite  ON journal_audit (entite, entite_id);
