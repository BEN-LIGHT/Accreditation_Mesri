// Structure du dossier d'accréditation tel que rempli au fil des 5 étapes.
// Chaque étape correspond à une sous-section du dossier. Les champs
// obligatoires sont marqués dans les composants par '*'.

export type StatutJuridique = 'SARL' | 'SA' | 'EURL';
export type TypePromoteur = 'PHYSIQUE' | 'MORALE';

export interface InfosEtablissement {
  nomEtablissement: string;
  sigle: string;
  statutJuridique: StatutJuridique | '';
  region: string;
  province: string;
  commune: string;
  adresseEtablissement: string;
  telephoneEtablissement: string;
  emailEtablissement: string;
  siteWeb: string;
  dateCreation: string; // ISO yyyy-MM-dd
}

export interface DemandeMeta {
  idTypeDemande: number | '';     // PK du type de demande (catalog backend)
  idTypeEtablissement: number | '';
  idTypeRecherche: number | '';
  intituleProjet: string;         // résumé court du projet d'établissement
}

export interface PieceJointe {
  code: string;          // identifiant logique (ex : 'STATUTS')
  libelle: string;       // libellé affiché à l'utilisateur
  fichier: File | null;  // fichier sélectionné (null = manquant)
}

export interface ProfilPromoteur {
  nom: string;
  prenom: string;
  email: string;
  telephone: string;
  grade: string;          // Pr / Dr / Mr / Mme
  nationalite: string;
  dateNaissance: string;  // ISO
  national: boolean;      // promoteur burkinabè ?
  typePromoteur: TypePromoteur;
  formations: EntreeCv[];
  certifications: EntreeCv[];
  experiences: EntreeCv[];
}

export interface EntreeCv {
  intitule: string;
  etablissement: string;  // ou organisme / entreprise
  dateDebut: string;
  dateFin: string;        // peut être vide si "actuel"
  lieu: string;
  description: string;
}

export interface Declarations {
  informationsExactes: boolean;
  pasDejaDeposee: boolean;
  conditionsAcceptees: boolean;
}

export interface DossierAccreditation {
  etablissement: InfosEtablissement;
  meta: DemandeMeta;
  pieces: PieceJointe[];
  promoteur: ProfilPromoteur;
  declarations: Declarations;
}

/** État initial vide d'un dossier (pour useState). */
export function dossierVide(): DossierAccreditation {
  return {
    etablissement: {
      nomEtablissement: '',
      sigle: '',
      statutJuridique: '',
      region: '',
      province: '',
      commune: '',
      adresseEtablissement: '',
      telephoneEtablissement: '',
      emailEtablissement: '',
      siteWeb: '',
      dateCreation: '',
    },
    meta: {
      idTypeDemande: '',
      idTypeEtablissement: '',
      idTypeRecherche: '',
      intituleProjet: '',
    },
    pieces: [
      { code: 'STATUTS',     libelle: 'Statuts juridiques de l\'établissement',     fichier: null },
      { code: 'PLAN',        libelle: 'Plan de localisation',                       fichier: null },
      { code: 'DIPLOME',     libelle: 'Diplôme du responsable d\'établissement',    fichier: null },
      { code: 'BAIL',        libelle: 'Bail ou titre de propriété',                 fichier: null },
      { code: 'PROGRAMME',   libelle: 'Programme pédagogique / projet de recherche',fichier: null },
      { code: 'CV_PROMOTEUR',libelle: 'CV du promoteur',                            fichier: null },
    ],
    promoteur: {
      nom: '',
      prenom: '',
      email: '',
      telephone: '',
      grade: '',
      nationalite: 'Burkinabè',
      dateNaissance: '',
      national: true,
      typePromoteur: 'PHYSIQUE',
      formations: [],
      certifications: [],
      experiences: [],
    },
    declarations: {
      informationsExactes: false,
      pasDejaDeposee: false,
      conditionsAcceptees: false,
    },
  };
}
