-- =====================================================================
-- V5 : Différenciation des frais d'analyse SELON LE TYPE DE DEMANDE.
--
-- V4 avait seedé un montant unique (50 000 FCFA) pour tous les types, ce
-- qui ne reflète pas la réalité : une création d'établissement et une
-- simple autorisation de diriger ne coûtent pas la même chose.
--
-- On insère ici un nouveau tarif par type, daté du 2026-06-01. Comme
-- FraisAnalyseRepository sélectionne le tarif dont 'date_entree_vigueur'
-- est la PLUS RÉCENTE (≤ date du jour), ces lignes prennent le pas sur
-- celles de V4 sans qu'on ait à les supprimer (historique conservé).
--
-- Montants indicatifs en FCFA — l'admin DGRI peut les ajuster ensuite via
-- l'écran d'administration (/frais-analyse).
-- =====================================================================

INSERT INTO frais_analyse (montant, date_entree_vigueur, id_type_demande, created_by, created_date, statut)
SELECT m.montant, DATE '2026-06-01', td.id_type_demande, 'system', CURRENT_TIMESTAMP, 1
FROM type_demande td
JOIN (
    VALUES
        ('Autorisation de création',   150000),
        ('Autorisation d''ouverture',  200000),
        ('Extension d''établissement', 100000),
        ('Transfert de site',           75000),
        ('Transfert de gestion',        75000),
        ('Changement de dénomination',  50000),
        ('Autorisation de diriger',     40000)
) AS m(libelle, montant) ON m.libelle = td.libelle_type_demande;
