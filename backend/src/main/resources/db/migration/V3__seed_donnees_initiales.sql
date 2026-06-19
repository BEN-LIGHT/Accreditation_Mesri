-- =====================================================================
-- V3 : Données de référence initiales (catalogues lookup).
--
-- Ces données sont nécessaires au fonctionnement du workflow car les FK
-- de demande_accreditation, etablissement, etc. exigent l'existence
-- d'au moins une ligne dans les catalogues correspondants.
-- =====================================================================

-- Année courante (peut être complétée à chaque rentrée par l'admin).
INSERT INTO annee (libelle_annee, created_by, created_date, statut)
VALUES ('2026', 'system', CURRENT_TIMESTAMP, 1);

-- Types de demande couverts par le cahier (§6.1.2).
INSERT INTO type_demande (libelle_type_demande, created_by, created_date, statut) VALUES
    ('Autorisation de création',         'system', CURRENT_TIMESTAMP, 1),
    ('Autorisation d''ouverture',        'system', CURRENT_TIMESTAMP, 1),
    ('Extension d''établissement',       'system', CURRENT_TIMESTAMP, 1),
    ('Transfert de site',                'system', CURRENT_TIMESTAMP, 1),
    ('Transfert de gestion',             'system', CURRENT_TIMESTAMP, 1),
    ('Changement de dénomination',       'system', CURRENT_TIMESTAMP, 1),
    ('Autorisation de diriger',          'system', CURRENT_TIMESTAMP, 1);

-- Types de documents les plus courants (à enrichir par l'admin DGRI).
INSERT INTO type_document (libelle_type_document, created_by, created_date, statut) VALUES
    ('Statuts juridiques',             'system', CURRENT_TIMESTAMP, 1),
    ('Plan de localisation',           'system', CURRENT_TIMESTAMP, 1),
    ('Diplôme du responsable',         'system', CURRENT_TIMESTAMP, 1),
    ('Bail ou titre de propriété',     'system', CURRENT_TIMESTAMP, 1),
    ('Programme pédagogique',          'system', CURRENT_TIMESTAMP, 1);

-- Type d'établissement par défaut : recherche privée.
INSERT INTO type_etablissement (libelle_type_etablissement, created_by, created_date, statut) VALUES
    ('Établissement privé de recherche', 'system', CURRENT_TIMESTAMP, 1);

-- Domaines de recherche d'exemple.
INSERT INTO type_recherche (libelle_type_recherche, created_by, created_date, statut) VALUES
    ('Sciences de la santé',           'system', CURRENT_TIMESTAMP, 1),
    ('Sciences de l''agriculture',     'system', CURRENT_TIMESTAMP, 1),
    ('Sciences sociales',              'system', CURRENT_TIMESTAMP, 1),
    ('Sciences de l''ingénieur',       'system', CURRENT_TIMESTAMP, 1);

-- Types de notification.
INSERT INTO type_notification (libelle_type_notification, created_by, created_date, statut) VALUES
    ('Information',                    'system', CURRENT_TIMESTAMP, 1),
    ('Action requise',                 'system', CURRENT_TIMESTAMP, 1),
    ('Décision finale',                'system', CURRENT_TIMESTAMP, 1);
