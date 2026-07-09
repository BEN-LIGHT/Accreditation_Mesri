-- =====================================================================
-- V6 : Notifications temps-réel + renouvellement.
--
-- 1. Colonne `lu` (BOOLEAN) : distinguer les notifications déjà consultées.
--    Défaut FALSE → non lue à la création.
--
-- 2. Colonne `canal` (VARCHAR) : canal SSE de destination.
--    Format : 'PROMOTEUR:<email>' pour un promoteur, 'AGENT' pour les agents.
-- =====================================================================

ALTER TABLE notification ADD COLUMN lu    BOOLEAN NOT NULL DEFAULT FALSE;
ALTER TABLE notification ADD COLUMN canal VARCHAR(255);
