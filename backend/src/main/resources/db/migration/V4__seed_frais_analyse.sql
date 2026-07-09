-- =====================================================================
-- V4 : Tarifs (frais d'analyse) par type de demande.
--
-- Sans cette migration, PaiementService.creerNouveauPaiement échoue avec
-- IllegalStateException("Aucun tarif configure...") → 500 sur l'endpoint
-- /paiements/simuler.
--
-- Montants indicatifs en FCFA, alignés avec l'affichage frontend
-- (50 000 FCFA dans PagePaiement). À paramétrer par l'admin DGRI.
-- =====================================================================

INSERT INTO frais_analyse (montant, date_entree_vigueur, id_type_demande, created_by, created_date, statut)
SELECT 50000, DATE '2026-01-01', id_type_demande, 'system', CURRENT_TIMESTAMP, 1
FROM type_demande;
