-- =====================================================================
-- V9 : Alignement sur le diagramme de classe fourni.
--
-- Regroupe les ajouts additifs suivants (aucune colonne existante n'est
-- modifiée ni supprimée) :
--   1) Description sur les catalogues (type_etablissement, type_recherche)
--      + les 2 types d'établissement demandés (recherche / enseignement).
--   2) est_actif sur etablissement.
--   3) Historique des changements de statut (demande + paiement).
--   4) Validation des pièces justificatives (document).
--   5) Formalisation en base du PV de délibération (resultat_deliberation).
--   6) Enrichissement du journal d'audit (old/new value, IP).
--   7) Affectation des dossiers aux commissaires experts pour analyse
--      approfondie (affectation_dossier).
-- =====================================================================

-- ---------------------------------------------------------------------
-- 1) Catalogues : description + types d'établissement demandés.
-- ---------------------------------------------------------------------
ALTER TABLE type_etablissement ADD COLUMN description VARCHAR(500);
ALTER TABLE type_recherche     ADD COLUMN description VARCHAR(500);

-- Le type "Établissement privé de recherche" existe déjà (seedé par V3) :
-- on complète juste sa description au lieu de le dupliquer.
UPDATE type_etablissement
SET description = 'Établissement privé ayant pour vocation la recherche scientifique.'
WHERE libelle_type_etablissement = 'Établissement privé de recherche'
  AND description IS NULL;

INSERT INTO type_etablissement (libelle_type_etablissement, description, created_by, created_date, statut)
SELECT 'Établissement d''enseignement privé',
       'Établissement privé ayant pour vocation l''enseignement supérieur.',
       'system', CURRENT_TIMESTAMP, 1
WHERE NOT EXISTS (
    SELECT 1 FROM type_etablissement WHERE libelle_type_etablissement = 'Établissement d''enseignement privé'
);

-- ---------------------------------------------------------------------
-- 2) Etablissement : est_actif (parité avec le diagramme).
-- ---------------------------------------------------------------------
ALTER TABLE etablissement ADD COLUMN est_actif BOOLEAN NOT NULL DEFAULT true;

-- ---------------------------------------------------------------------
-- 3) Historique des changements de statut d'une demande.
-- ---------------------------------------------------------------------
CREATE TABLE historique_statut_demande (
    id_historique_statut_demande BIGSERIAL PRIMARY KEY,
    id_demande_accreditation     BIGINT NOT NULL REFERENCES demande_accreditation(id_demande_accreditation),
    ancien_statut                VARCHAR(50),
    nouveau_statut                VARCHAR(50) NOT NULL,
    date_changement               TIMESTAMP NOT NULL,
    commentaire                   VARCHAR(2000),
    changed_by                    VARCHAR(100)
);

CREATE INDEX idx_historique_statut_demande ON historique_statut_demande (id_demande_accreditation);

-- ---------------------------------------------------------------------
-- 4) Historique des changements de statut d'un paiement.
-- ---------------------------------------------------------------------
CREATE TABLE historique_paiement (
    id_historique_paiement       BIGSERIAL PRIMARY KEY,
    id_paiement                  BIGINT NOT NULL REFERENCES paiement(id_paiement),
    ancien_statut                VARCHAR(50),
    nouveau_statut                VARCHAR(50) NOT NULL,
    date_changement               TIMESTAMP NOT NULL,
    commentaire                   VARCHAR(1000)
);

CREATE INDEX idx_historique_paiement ON historique_paiement (id_paiement);

-- ---------------------------------------------------------------------
-- 5) Validation des pièces justificatives ("Gestion Piece Justificative").
-- ---------------------------------------------------------------------
ALTER TABLE document ADD COLUMN statut_validation      VARCHAR(20) NOT NULL DEFAULT 'EN_ATTENTE';
ALTER TABLE document ADD COLUMN commentaire_validation VARCHAR(1000);
ALTER TABLE document ADD COLUMN valide_par             VARCHAR(100);
ALTER TABLE document ADD COLUMN date_validation        TIMESTAMP;

-- ---------------------------------------------------------------------
-- 6) Formalisation en base du PV de délibération.
-- ---------------------------------------------------------------------
CREATE TABLE resultat_deliberation (
    id_resultat_deliberation     BIGSERIAL PRIMARY KEY,
    id_demande_accreditation     BIGINT NOT NULL UNIQUE REFERENCES demande_accreditation(id_demande_accreditation),
    decision                     VARCHAR(50) NOT NULL,
    motif                        VARCHAR(2000),
    chemin_fichier_pv            VARCHAR(500),
    uploade_par                  VARCHAR(100),
    uploade_le                   TIMESTAMP NOT NULL
);

-- ---------------------------------------------------------------------
-- 7) Journal d'audit enrichi.
-- ---------------------------------------------------------------------
ALTER TABLE journal_audit ADD COLUMN old_value  VARCHAR(2000);
ALTER TABLE journal_audit ADD COLUMN new_value  VARCHAR(2000);
ALTER TABLE journal_audit ADD COLUMN ip_address VARCHAR(45);

-- ---------------------------------------------------------------------
-- 8) Affectation des dossiers aux commissaires experts.
-- ---------------------------------------------------------------------
CREATE TABLE affectation_dossier (
    id_affectation                BIGSERIAL PRIMARY KEY,
    id_commissaire                BIGINT NOT NULL REFERENCES commissaire_expert(id),
    id_demande_accreditation      BIGINT NOT NULL REFERENCES demande_accreditation(id_demande_accreditation),
    date_affectation              TIMESTAMP NOT NULL,
    statut_affectation            VARCHAR(20) NOT NULL DEFAULT 'EN_ATTENTE',
    avis                          VARCHAR(50),
    commentaire                   VARCHAR(4000),
    date_evaluation               TIMESTAMP
);

CREATE INDEX idx_affectation_commissaire ON affectation_dossier (id_commissaire);
CREATE INDEX idx_affectation_demande     ON affectation_dossier (id_demande_accreditation);
