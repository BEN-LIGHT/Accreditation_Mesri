-- =====================================================================
-- V15 : Programme des sessions — l'admin peut désormais choisir un type
-- de session (Normale/Spéciale) et les types de demande couverts par une
-- session (lien purement informatif, aucun dépôt n'est bloqué). Une
-- session par défaut est programmée pour la première campagne 2026.
-- =====================================================================

-- ---------------------------------------------------------------------
-- 1) Catalogue des types de session (table créée vide en V14).
-- ---------------------------------------------------------------------
INSERT INTO type_session (libelle_type_session, description, created_by, created_date, statut)
SELECT 'Normale', 'Session ordinaire d''accréditation', 'system', CURRENT_TIMESTAMP, 1
WHERE NOT EXISTS (SELECT 1 FROM type_session WHERE libelle_type_session = 'Normale');

INSERT INTO type_session (libelle_type_session, description, created_by, created_date, statut)
SELECT 'Spéciale', 'Session exceptionnelle (hors calendrier normal)', 'system', CURRENT_TIMESTAMP, 1
WHERE NOT EXISTS (SELECT 1 FROM type_session WHERE libelle_type_session = 'Spéciale');

-- ---------------------------------------------------------------------
-- 2) Lien informatif Session <-> Type de demande (M:N — une session
--    couvre généralement plusieurs types de demande à la fois).
-- ---------------------------------------------------------------------
CREATE TABLE session_type_demande (
    id_session      BIGINT NOT NULL REFERENCES session_accreditation(id_session),
    id_type_demande BIGINT NOT NULL REFERENCES type_demande(id_type_demande),
    PRIMARY KEY (id_session, id_type_demande)
);

-- ---------------------------------------------------------------------
-- 3) Session par défaut : campagne normale 2026 (8 juillet -> 8 novembre).
-- ---------------------------------------------------------------------
INSERT INTO session_accreditation (libelle_session, description_session, date_ouverture, date_fermeture,
                                    id_annee, etat_session, id_type_session,
                                    created_by, created_date, statut)
SELECT 'Session normale 2026', 'Campagne normale d''accréditation 2026',
       DATE '2026-07-08', DATE '2026-11-08',
       (SELECT id_annee FROM annee WHERE libelle_annee = '2026'),
       'OUVERT',
       (SELECT id_type_session FROM type_session WHERE libelle_type_session = 'Normale'),
       'system', CURRENT_TIMESTAMP, 1
WHERE NOT EXISTS (SELECT 1 FROM session_accreditation WHERE libelle_session = 'Session normale 2026');

-- Couvre par défaut tous les types de demande existants (session généraliste).
INSERT INTO session_type_demande (id_session, id_type_demande)
SELECT s.id_session, td.id_type_demande
FROM session_accreditation s
CROSS JOIN type_demande td
WHERE s.libelle_session = 'Session normale 2026'
  AND NOT EXISTS (
      SELECT 1 FROM session_type_demande std
      WHERE std.id_session = s.id_session AND std.id_type_demande = td.id_type_demande
  );
