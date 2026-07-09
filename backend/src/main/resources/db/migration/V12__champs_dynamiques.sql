-- =====================================================================
-- V12 : Champs dynamiques par type de demande (diagramme de classe :
-- "DONNES DYNAMYQUE" = gabarit par type de demande, "DONNE DYNAMIQUE
-- demande" = valeurs soumises par dossier).
--
-- Purement informatif : aucune contrainte applicative ne rend un champ
-- "obligatoire" bloquant pour la soumission (décision produit actée).
-- =====================================================================

CREATE TABLE donnee_dynamique_template (
    id_donnee_dynamique_template  BIGSERIAL PRIMARY KEY,
    id_type_demande               BIGINT NOT NULL REFERENCES type_demande(id_type_demande),
    type_donnee                   VARCHAR(20) NOT NULL,
    obligatoire                   BOOLEAN NOT NULL DEFAULT false,
    intitule                      VARCHAR(255) NOT NULL,
    description                   VARCHAR(1000),
    ordre_affichage               INTEGER NOT NULL DEFAULT 0,
    semantique                    VARCHAR(100),
    nombre_fichier                INTEGER,
    peut_ajouter_description      BOOLEAN NOT NULL DEFAULT false
);

CREATE TABLE donnee_dynamique_valeur (
    id_donnee_dynamique_valeur     BIGSERIAL PRIMARY KEY,
    id_demande_accreditation       BIGINT NOT NULL REFERENCES demande_accreditation(id_demande_accreditation),
    id_donnee_dynamique_template   BIGINT NOT NULL REFERENCES donnee_dynamique_template(id_donnee_dynamique_template),
    valeur                         VARCHAR(2000),
    est_supprime                   BOOLEAN NOT NULL DEFAULT false,
    created_by                     VARCHAR(50)  NOT NULL,
    created_date                   TIMESTAMP    NOT NULL,
    last_modified_by               VARCHAR(50),
    last_modified_date             TIMESTAMP,
    statut                         INTEGER REFERENCES statut(id_statut)
);

CREATE INDEX idx_donnee_dynamique_template_type_demande ON donnee_dynamique_template (id_type_demande);
CREATE INDEX idx_donnee_dynamique_valeur_demande        ON donnee_dynamique_valeur (id_demande_accreditation);
CREATE INDEX idx_donnee_dynamique_valeur_template        ON donnee_dynamique_valeur (id_donnee_dynamique_template);
