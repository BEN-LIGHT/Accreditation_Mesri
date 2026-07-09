// Sources de vérité des URLs backend, côté frontend.
// Tout est relatif à la baseURL du client axios ('/api'), qui est
// réécrite par le proxy Vite vers '/service/api/dgri' du backend.
//
// Le préfixe '/dgri-accreditations' correspond à EndpointConfig.URI_PREFIX
// côté Java.

const PREFIX = '/dgri-accreditations';

export const ENDPOINTS = {
  // CRUD existants
  promoteurs:                 `${PREFIX}/promoteurs`,
  etablissements:             `${PREFIX}/etablissements`,
  demandes:                   `${PREFIX}/demande-accreditations`,
  demandeSimpleCreation:      `${PREFIX}/demande-accreditations/simpleCreation`,
  demandeDepot:               `${PREFIX}/demande-accreditations/depot`,
  // Endpoint dédié au brouillon : ne demande qu'un libellé, le backend
  // auto-instancie les entités liées (Promoteur, Établissement, Session).
  demandeBrouillon:           `${PREFIX}/workflow/demandes/brouillon`,
  // Mise à jour fine d'un brouillon existant (promoteur + demande + établissement).
  demandeBrouillonMaj: (id: number) => `${PREFIX}/workflow/demandes/${id}/brouillon`,
  typesDemande:               `${PREFIX}/type-demandes`,
  typesDocument:              `${PREFIX}/type-documents`,
  typesEtablissement:         `${PREFIX}/type-etablissements`,
  typesRecherche:             `${PREFIX}/type-recherches`,
  documents:                  `${PREFIX}/documents`,
  documentContenu: (id: number) => `${PREFIX}/documents/${id}/contenu`,
  documentsParDemande: (idDemande: number) =>
                              `${PREFIX}/documents/demande/${idDemande}`,
  documentValider: (id: number) => `${PREFIX}/documents/${id}/valider`,
  documentRejeter: (id: number) => `${PREFIX}/documents/${id}/rejeter`,
  demandeExportCsv: (id: number) =>
                              `${PREFIX}/demande-accreditations/${id}/export.csv`,
  demandeAutresDossiersPromoteur: (id: number) =>
                              `${PREFIX}/demande-accreditations/${id}/autres-dossiers-promoteur`,
  resultatsUploadFichier: (id: number) =>
                              `${PREFIX}/workflow/demandes/${id}/uploader-resultats-fichier`,
  resultatsFichier: (id: number) =>
                              `${PREFIX}/workflow/demandes/${id}/resultats-fichier`,
  notifications:              `${PREFIX}/notifications`,
  responsablesEtablissement:  `${PREFIX}/responsable-etablissement`,
  sessions:                   `${PREFIX}/session-accreditation`,
  sessionParId: (id: number) => `${PREFIX}/session-accreditation/${id}`,
  typeSessions:               `${PREFIX}/type-sessions`,
  annees:                     `${PREFIX}/annees`,

  // Nouveaux endpoints (workflow, paiement, répertoire, arrêté)
  workflowDemande: (id: number, action: string) =>
                              `${PREFIX}/workflow/demandes/${id}/${action}`,
  workflowNotifierPromoteur: (id: number) =>
                              `${PREFIX}/workflow/demandes/${id}/notifier-promoteur`,
  paiementInitier:            `${PREFIX}/paiements/initier`,
  paiementCallback:           `${PREFIX}/paiements/callback`,
  paiementSimuler:            `${PREFIX}/paiements/simuler`,
  paiementMontant:            `${PREFIX}/paiements/montant`,
  paiementStatut:             `${PREFIX}/paiements/statut`,
  paiementHistorique: (idDemande: number) => `${PREFIX}/paiements/${idDemande}/historique`,
  repertoire:                 `${PREFIX}/repertoire`,
  repertoireExportCsv:        `${PREFIX}/repertoire/export.csv`,
  repertoireExportExcel:      `${PREFIX}/repertoire/export.xlsx`,
  arretePdf: (numero: string) => `${PREFIX}/arretes/${numero}/pdf`,
  arreteVerifier: (numero: string) => `${PREFIX}/arretes/verifier/${numero}`,
  arreteInfo: (numero: string) => `${PREFIX}/arretes/${numero}/info`,
  arreteRenouveler: (numero: string) => `${PREFIX}/arretes/${numero}/renouveler`,
  notificationsStream:       `${PREFIX}/notifications/stream`,
  notificationsMes:          `${PREFIX}/notifications/mes-notifications`,
  notificationsMesAgent:     `${PREFIX}/notifications/mes-notifications-agent`,
  notificationsMesCommissaire: `${PREFIX}/notifications/mes-notifications-commissaire`,
  notificationLue: (id: number) => `${PREFIX}/notifications/${id}/lue`,
  notificationsToutLire:     `${PREFIX}/notifications/tout-lire`,
  notificationsToutLireCommissaire: `${PREFIX}/notifications/tout-lire-commissaire`,

  // Tableau de bord (synthèse promoteur / agent)
  tableauDeBord:              `${PREFIX}/tableau-de-bord`,

  // Admin (CRUD critères, tarifs et commissaires experts)
  criteres:                   `${PREFIX}/criteres-eligibilite`,
  critereParId: (id: number) => `${PREFIX}/criteres-eligibilite/${id}`,
  fraisAnalyse:               `${PREFIX}/frais-analyse`,
  fraisAnalyseParId: (id: number) => `${PREFIX}/frais-analyse/${id}`,
  commissairesExperts:        `${PREFIX}/commissaires-experts`,
  commissaireExpertParId: (id: number) => `${PREFIX}/commissaires-experts/${id}`,
  commissaireExpertActiver: (id: number) => `${PREFIX}/commissaires-experts/${id}/activate`,
  commissaireExpertDesactiver: (id: number) => `${PREFIX}/commissaires-experts/${id}/deactivate`,

  // Espace commissaire expert (affectation de dossiers + analyse approfondie)
  commissaireMesAffectations: `${PREFIX}/commissaires-experts/moi/affectations`,
  commissaireEvaluer: (idAffectation: number) =>
                              `${PREFIX}/commissaires-experts/affectations/${idAffectation}/evaluer`,
};
