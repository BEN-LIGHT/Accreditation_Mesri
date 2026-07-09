import { ReactNode } from 'react';
import type { StatutDemande } from '../types/api';

// Mappage statut -> couleur. Couleurs alignées sur la sémantique :
// - bleu : en cours (neutre positif)
// - ambre : action attendue
// - rouge : rejet / blocage
// - vert : succès final
const couleurParStatut: Record<StatutDemande, string> = {
  BROUILLON:           'bg-sable-100 text-sable-500 border-sable-200',
  SOUMISE:             'bg-blue-50 text-blue-700 border-blue-200',
  EN_INSTRUCTION:      'bg-indigo-50 text-indigo-700 border-indigo-200',
  COMPLEMENTS_REQUIS:  'bg-amber-50 text-amber-700 border-amber-200',
  EN_EVALUATION:       'bg-purple-50 text-purple-700 border-purple-200',
  RESULTATS_UPLOADES:  'bg-teal-50 text-teal-700 border-teal-200',
  EN_COURS_ACCREDITATION: 'bg-cyan-50 text-cyan-700 border-cyan-200',
  ACCREDITEE:          'bg-emerald-50 text-emerald-700 border-emerald-200',
  REJETEE:             'bg-red-50 text-red-700 border-red-200',
};

const libelleParStatut: Record<StatutDemande, string> = {
  BROUILLON:           'Brouillon',
  SOUMISE:             'Soumise',
  EN_INSTRUCTION:      'En instruction',
  COMPLEMENTS_REQUIS:  'Compléments requis',
  EN_EVALUATION:       'En évaluation',
  RESULTATS_UPLOADES:  'Résultats uploadés',
  EN_COURS_ACCREDITATION: 'En cours d\'accréditation',
  ACCREDITEE:          'Accréditée',
  REJETEE:             'Rejetée',
};

export function BadgeStatut({ statut }: { statut: StatutDemande }) {
  return (
    <span
      className={[
        'inline-flex items-center gap-1.5',
        'px-2.5 py-1 rounded-full',
        'text-xs font-semibold border',
        couleurParStatut[statut],
      ].join(' ')}
    >
      <span className="w-1.5 h-1.5 rounded-full bg-current opacity-80" />
      {libelleParStatut[statut]}
    </span>
  );
}

// Badge générique (pour rôles, infos, etc.).
export default function Badge({
  children,
  ton = 'neutre',
}: {
  children: ReactNode;
  ton?: 'neutre' | 'info' | 'succes' | 'avert' | 'erreur';
}) {
  const tons: Record<string, string> = {
    neutre: 'bg-sable-100 text-encre',
    info:   'bg-blue-50 text-blue-700',
    succes: 'bg-emerald-50 text-emerald-700',
    avert:  'bg-amber-50 text-amber-700',
    erreur: 'bg-red-50 text-red-700',
  };
  return (
    <span className={`inline-flex items-center px-2 py-0.5 rounded text-xs font-medium ${tons[ton]}`}>
      {children}
    </span>
  );
}
