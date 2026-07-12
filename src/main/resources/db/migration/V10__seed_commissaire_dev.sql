-- =====================================================================
-- V10 : Compte de test pour le rôle COMMISSAIRE_EXPERT.
--
-- Comme pour les autres rôles (admin/agent/promoteur), l'authentification
-- réelle se fait via Keycloak (cf. V1, commentaire sur la table users) :
-- ce compte "users" sert uniquement aux jointures applicatives (résolution
-- du commissaire depuis l'email du JWT). Le compte Keycloak correspondant
-- doit être créé côté Campus Faso (cf. ACCES_RESUME_ID.md).
--
-- L'id est obtenu via nextval() sur la même séquence que celle utilisée par
-- Hibernate pour les users (@SequenceGenerator sur User), afin de ne pas
-- désynchroniser la séquence.
-- =====================================================================

INSERT INTO users (id, nom, prenom, username, email, role, active, created_by, created_date, statut)
SELECT nextval('seq_secure_user'), 'Commissaire', 'Expert (Test)',
       'commissaire.expert@test.bf', 'commissaire.expert@test.bf',
       'COMMISSAIRE_EXPERT', true, 'system', CURRENT_TIMESTAMP, 1
WHERE NOT EXISTS (SELECT 1 FROM users WHERE email = 'commissaire.expert@test.bf');

INSERT INTO commissaire_expert (id, specialite, diplomes, experience_annees, actif, created_date, last_modified_date)
SELECT u.id, 'Sciences de l''ingénieur', 'PhD Sciences de l''ingénieur, 10 ans d''expérience académique',
       10, true, CURRENT_DATE, CURRENT_DATE
FROM users u
WHERE u.email = 'commissaire.expert@test.bf'
  AND NOT EXISTS (SELECT 1 FROM commissaire_expert ce WHERE ce.id = u.id);
