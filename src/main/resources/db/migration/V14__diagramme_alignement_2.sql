-- =====================================================================
-- V14 : Petits écarts de diagramme découverts lors de l'audit complet du
-- lot 2 (colonnes/tables additives, aucune donnée existante affectée) :
--   1) Catégorie du critère d'éligibilité (ADMINISTRATIF/SCIENTIFIQUE/FINANCIER)
--   2) Catalogue des types de session + FK optionnelle sur session_accreditation
--   3) Frais d'analyse : origine du diplôme
--   4) Paiement : libellé + description libres
-- =====================================================================

-- ---------------------------------------------------------------------
-- 1) Critère d'éligibilité : type de critère.
-- ---------------------------------------------------------------------
ALTER TABLE critere_eligibilite ADD COLUMN type_critere VARCHAR(20);

-- ---------------------------------------------------------------------
-- 2) Catalogue des types de session.
-- ---------------------------------------------------------------------
CREATE TABLE type_session (
    id_type_session        BIGSERIAL PRIMARY KEY,
    libelle_type_session   VARCHAR(255),
    description            VARCHAR(500),
    created_by             VARCHAR(50)  NOT NULL,
    created_date           TIMESTAMP    NOT NULL,
    last_modified_by       VARCHAR(50),
    last_modified_date     TIMESTAMP,
    statut                 INTEGER REFERENCES statut(id_statut)
);

ALTER TABLE session_accreditation ADD COLUMN id_type_session BIGINT REFERENCES type_session(id_type_session);

-- ---------------------------------------------------------------------
-- 3) Frais d'analyse : origine du diplôme.
-- ---------------------------------------------------------------------
ALTER TABLE frais_analyse ADD COLUMN origine_diplome VARCHAR(100);

-- ---------------------------------------------------------------------
-- 4) Paiement : libellé + description libres (affichables sur un reçu).
-- ---------------------------------------------------------------------
ALTER TABLE paiement ADD COLUMN libelle     VARCHAR(255);
ALTER TABLE paiement ADD COLUMN description VARCHAR(1000);
