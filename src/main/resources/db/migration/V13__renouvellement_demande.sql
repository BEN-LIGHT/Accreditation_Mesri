-- =====================================================================
-- V13 : Historique des renouvellements d'accréditation (diagramme :
-- "RENOUVELLEMENT DEMANDE").
--
-- Corrige une perte d'historique réelle : ArreteService.renouvelerAccreditation
-- écrasait auparavant l'ancien numéro d'arrêté sans trace structurée
-- (seul le journal d'audit en texte libre en gardait une trace).
-- =====================================================================

CREATE TABLE renouvellement_demande (
    id_renouvellement              BIGSERIAL PRIMARY KEY,
    id_demande_accreditation       BIGINT NOT NULL REFERENCES demande_accreditation(id_demande_accreditation),
    libelle                        VARCHAR(255),
    ancien_numero_accreditation    VARCHAR(50),
    nouveau_numero_accreditation   VARCHAR(50),
    description                    VARCHAR(2000),
    date_renouvellement            TIMESTAMP NOT NULL,
    renouvele_par                  VARCHAR(100)
);

CREATE INDEX idx_renouvellement_demande ON renouvellement_demande (id_demande_accreditation);
