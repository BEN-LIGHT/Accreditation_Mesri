-- =====================================================================
-- V7 : Tarif unique de 100 FCFA pour tous les types de demande.
--
-- Même mécanique que V5 : on insère de nouvelles lignes avec une date
-- d'entrée en vigueur plus récente (2026-06-04). FraisAnalyseRepository
-- sélectionne toujours le tarif le plus récent (≤ aujourd'hui), donc
-- ces 100 FCFA prennent le pas sur les tarifs différenciés de V5.
-- L'historique des anciens tarifs est conservé en base.
-- =====================================================================

INSERT INTO frais_analyse (montant, date_entree_vigueur, id_type_demande, created_by, created_date, statut)
SELECT 100, DATE '2026-06-04', td.id_type_demande, 'system', CURRENT_TIMESTAMP, 1
FROM type_demande td;
