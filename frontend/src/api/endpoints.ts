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
  demandeExportCsv: (id: number) =>
                              `${PREFIX}/demande-accreditations/${id}/export.csv`,
  resultatsUploadFichier: (id: number) =>
                              `${PREFIX}/workflow/demandes/${id}/uploader-resultats-fichier`,
  resultatsFichier: (id: number) =>
                              `${PREFIX}/workflow/demandes/${id}/resultats-fichier`,
  notifications:              `${PREFIX}/notifications`,
  responsablesEtablissement:  `${PREFIX}/responsable-etablissement`,
  sessions:                   `${PREFIX}/session-accreditation`,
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
  notificationLue: (id: number) => `${PREFIX}/notifications/${id}/lue`,
  notificationsToutLire:     `${PREFIX}/notifications/tout-lire`,

  // Tableau de bord (synthèse promoteur / agent)
  tableauDeBord:              `${PREFIX}/tableau-de-bord`,

  // Admin (CRUD critères et tarifs)
  criteres:                   `${PREFIX}/criteres-eligibilite`,
  critereParId: (id: number) => `${PREFIX}/criteres-eligibilite/${id}`,
  fraisAnalyse:               `${PREFIX}/frais-analyse`,
  fraisAnalyseParId: (id: number) => `${PREFIX}/frais-analyse/${id}`,
};
