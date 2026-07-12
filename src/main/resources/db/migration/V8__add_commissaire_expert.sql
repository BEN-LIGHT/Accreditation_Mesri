-- V8__add_commissaire_expert.sql
-- Migration pour ajouter le support du rôle COMMISSAIRE_EXPERT

-- Crée la table commissaire_expert
-- Chaque commissaire est un User avec role='COMMISSAIRE_EXPERT'
CREATE TABLE IF NOT EXISTS commissaire_expert (
    id BIGINT PRIMARY KEY,
    specialite VARCHAR(255) NOT NULL,
    diplomes TEXT,
    experience_annees INTEGER,
    actif BOOLEAN NOT NULL DEFAULT true,
    created_date DATE,
    last_modified_date DATE,
    CONSTRAINT fk_commissaire_user FOREIGN KEY (id) 
        REFERENCES users(id) ON DELETE CASCADE
);

-- Index sur specialite pour les requêtes de filtrage
CREATE INDEX idx_commissaire_specialite ON commissaire_expert(specialite);

-- Index sur actif pour les requêtes de filtrage des commissaires actifs
CREATE INDEX idx_commissaire_actif ON commissaire_expert(actif);

-- Index combiné specialite + actif pour l'affectation de dossiers
CREATE INDEX idx_commissaire_specialite_actif ON commissaire_expert(specialite, actif);

-- Commentaires pour la documentation
COMMENT ON TABLE commissaire_expert IS 'Représente un commissaire expert, membre de la commission d''évaluation des demandes d''accréditation';
COMMENT ON COLUMN commissaire_expert.id IS 'Identifiant unique du commissaire (référence vers users.id)';
COMMENT ON COLUMN commissaire_expert.specialite IS 'Domaine d''expertise du commissaire (Informatique, Génie Civil, etc.)';
COMMENT ON COLUMN commissaire_expert.diplomes IS 'Diplômes et qualifications du commissaire';
COMMENT ON COLUMN commissaire_expert.experience_annees IS 'Nombre d''années d''expérience dans le domaine';
COMMENT ON COLUMN commissaire_expert.actif IS 'Statut d''activité: true=actif (peut consulter/exporter), false=inactif';
COMMENT ON COLUMN commissaire_expert.created_date IS 'Date de création du commissaire dans le système';
COMMENT ON COLUMN commissaire_expert.last_modified_date IS 'Date de dernière modification des données du commissaire';
