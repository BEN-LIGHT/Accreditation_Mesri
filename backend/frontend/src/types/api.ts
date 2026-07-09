// Types miroirs des DTOs du backend. À synchroniser à la main avec les
// entités Java pour l'instant ; un générateur OpenAPI pourra prendre le
// relais plus tard.

export type StatutDemande =
  | 'BROUILLON'
  | 'SOUMISE'
  | 'EN_INSTRUCTION'
  | 'COMPLEMENTS_REQUIS'
  | 'EN_EVALUATION'
  | 'RESULTATS_UPLOADES'
  | 'EN_COURS_ACCREDITATION'
  | 'ACCREDITEE'
  | 'REJETEE';

export type ModePaiement = 'MOBILE_MONEY' | 'CARTE_BANCAIRE';

export type Avis = 'FAVORABLE' | 'DEFAVORABLE';

export interface Etablissement {
  idEtablissement: number;
  nomEtablissement: string;
  sigle?: string;
  region: string;
  province: string;
  commune: string;
  emailEtablissement: string;
  siteWeb?: string;
}

export interface Promoteur {
  idPromoteur: number;
  nomPromoteur?: string;
  prenomPromoteur?: string;
  gradePromoteur?: string;
  email?: string;
  telephone?: string;
  adresse?: string;
}

export interface TypeDemande {
  idTypeDemande: number;
  libelleTypeDemande: string;
}

export interface DemandeAccreditation {
  idDemandeAccreditation: number;
  libelleDemande?: string;
  statutDemande: StatutDemande;
  avis?: Avis;
  numeroAccreditation?: string;
  dateDecision?: string;
  dateValidite?: string;
  dateExpiration?: string;
  motifComplements?: string;
  motifRejet?: string;
  dateSoumissionString?: string;
  promoteur?: Promoteur;
  etablissement?: Etablissement;
  typeDemande?: TypeDemande;
  paiementValide?: boolean;
  sessionAccreditation?: SessionResume;
}

export type StatutValidationDocument = 'EN_ATTENTE' | 'VALIDEE' | 'REJETEE';

export interface Document {
  idDocument: number;
  nomDocument: string;
  dateDepot?: string;
  dateDepotString?: string;
  lienDocument?: string;
  typeDocument?: { idTypeDocument: number; libelleTypeDocument: string };
  statutValidation?: StatutValidationDocument;
  commentaireValidation?: string;
  validePar?: string;
  dateValidation?: string;
}

export interface Paiement {
  idPaiement: number;
  montant: number;
  modePaiement: ModePaiement;
  statutPaiement: 'EN_ATTENTE' | 'VALIDE' | 'ECHOUE';
  referenceExterne?: string;
  datePaiement?: string;
}

// Miroir de TableauDeBordDTO côté backend.
// `portee` indique si les chiffres couvrent les demandes du promoteur connecté
// ou toute la file (agent/admin). `repartitionParStatut` donne le nombre de
// demandes par statut (tous les statuts sont présents, 0 inclus).
// Vue allégée d'une notification (miroir de NotificationResumeDTO).
export interface NotificationResume {
  idNotification: number;
  message: string;
  dateEnvoiString?: string;
  type?: string; // "Information" | "Action requise" | "Décision finale"
  idDemande?: number;
  libelleDemande?: string;
}

// Session à laquelle un dossier est rattaché (miroir de SessionResumeDTO).
export interface SessionResume {
  idSession: number;
  libelleSession?: string;
}

// Ligne allégée d'une demande (miroir de DemandeResumeDTO).
export interface DemandeResume {
  idDemande: number;
  libelle?: string;
  type?: string;
  dateDepot?: string;
  statut: StatutDemande;
  session?: SessionResume;
}

// Un point du graphique d'évolution mensuelle (miroir de EvolutionMensuelleDTO).
export interface EvolutionMensuelle {
  periode: string; // ex. "2025-11"
  total: number;
}

// KPI d'un commissaire expert (miroir de CommissaireKpiDTO).
export interface CommissaireKpi {
  idCommissaire: number;
  specialite?: string;
  nbAffectations: number;
  nbEvaluees: number;
  tauxEvaluation: number;
}

export interface TableauDeBord {
  portee: 'MES_DEMANDES' | 'TOUTES_LES_DEMANDES' | 'MES_DOSSIERS_ASSIGNES';
  total: number;
  repartitionParStatut: Record<StatutDemande, number>;
  notificationsRecentes: NotificationResume[];
  demandesRecentes: DemandeResume[];
  evolutionMensuelle: EvolutionMensuelle[];
  // Présents uniquement pour ADMIN/AGENT (KPI par commissaire).
  kpiCommissaires?: CommissaireKpi[];
  // Présents uniquement pour COMMISSAIRE_EXPERT (portee MES_DOSSIERS_ASSIGNES).
  totalAffectations?: number;
  affectationsEnAttente?: number;
  affectationsEvaluees?: number;
  repartitionParAvis?: Record<string, number>;
}

// Type de session (diagramme : "type session"), optionnel sur une session.
export interface TypeSession {
  idTypeSession: number;
  libelleTypeSession?: string;
  description?: string;
}

// Session d'accréditation (sous-ensemble de SessionAccreditationDTO).
export interface SessionAccreditation {
  idSession: number;
  libelleSession?: string;
  descriptionSession?: string;
  dateOuverture?: string;
  dateFermeture?: string;
  dateOuvertureString?: string;
  dateFermetureString?: string;
  etatSession?: 'OUVERT' | 'FERME';
  annee?: { idAnnee: number; libelleAnnee?: string };
  typeSession?: TypeSession;
}

// Ligne d'historique de statut d'une demande (miroir du Map renvoyé par
// GET /workflow/demandes/{id}/historique).
export interface HistoriqueStatut {
  ancienStatut?: StatutDemande;
  nouveauStatut: StatutDemande;
  dateChangement: string;
  commentaire?: string;
  changedBy?: string;
}

// Ligne d'historique de statut d'un paiement (miroir du Map renvoyé par
// GET /paiements/{idDemande}/historique).
export interface HistoriquePaiement {
  ancienStatut?: string;
  nouveauStatut: string;
  dateChangement: string;
  commentaire?: string;
}

// Affectation d'un dossier à un commissaire expert (miroir de AffectationDossierDTO).
export interface AffectationDossier {
  idAffectation: number;
  idCommissaire: number;
  specialiteCommissaire?: string;
  demande: DemandeResume;
  dateAffectation?: string;
  statutAffectation: 'EN_ATTENTE' | 'EVALUEE';
  avis?: Avis;
  commentaire?: string;
  dateEvaluation?: string;
}
