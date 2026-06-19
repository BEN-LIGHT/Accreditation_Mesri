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
}

export interface Document {
  idDocument: number;
  nomDocument: string;
  dateDepot?: string;
  dateDepotString?: string;
  lienDocument?: string;
  typeDocument?: { idTypeDocument: number; libelleTypeDocument: string };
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

// Ligne allégée d'une demande (miroir de DemandeResumeDTO).
export interface DemandeResume {
  idDemande: number;
  libelle?: string;
  type?: string;
  dateDepot?: string;
  statut: StatutDemande;
}

// Un point du graphique d'évolution mensuelle (miroir de EvolutionMensuelleDTO).
export interface EvolutionMensuelle {
  periode: string; // ex. "2025-11"
  total: number;
}

export interface TableauDeBord {
  portee: 'MES_DEMANDES' | 'TOUTES_LES_DEMANDES';
  total: number;
  repartitionParStatut: Record<StatutDemande, number>;
  notificationsRecentes: NotificationResume[];
  demandesRecentes: DemandeResume[];
  evolutionMensuelle: EvolutionMensuelle[];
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
}
