-- =====================================================================
-- V11 : EQUIPE / Type Equipe (diagramme de classe).
--
-- Un type d'équipe est rattaché à un type d'établissement ("contient").
-- Un promoteur peut avoir plusieurs équipes ("peut avoir").
-- =====================================================================

CREATE TABLE type_equipe (
    id_type_equipe          BIGSERIAL PRIMARY KEY,
    libelle_type_equipe     VARCHAR(255),
    nombre_personne         INTEGER,
    id_type_etablissement   BIGINT NOT NULL REFERENCES type_etablissement(id_type_etablissement),
    created_by              VARCHAR(50)  NOT NULL,
    created_date            TIMESTAMP    NOT NULL,
    last_modified_by        VARCHAR(50),
    last_modified_date      TIMESTAMP,
    statut                  INTEGER REFERENCES statut(id_statut)
);

CREATE TABLE equipe (
    id_equipe               BIGSERIAL PRIMARY KEY,
    libelle_equipe          VARCHAR(255),
    description             VARCHAR(500),
    id_type_equipe          BIGINT NOT NULL REFERENCES type_equipe(id_type_equipe),
    id_promoteur            BIGINT NOT NULL REFERENCES promoteur(id_promoteur),
    created_by              VARCHAR(50)  NOT NULL,
    created_date            TIMESTAMP    NOT NULL,
    last_modified_by        VARCHAR(50),
    last_modified_date      TIMESTAMP,
    statut                  INTEGER REFERENCES statut(id_statut)
);

CREATE INDEX idx_type_equipe_type_etablissement ON type_equipe (id_type_etablissement);
CREATE INDEX idx_equipe_type_equipe             ON equipe (id_type_equipe);
CREATE INDEX idx_equipe_promoteur               ON equipe (id_promoteur);
