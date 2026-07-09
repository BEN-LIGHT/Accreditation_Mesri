import { useEffect, useRef } from 'react';
import type { DemandeAccreditation } from '../types/api';
import { BadgeStatut } from './Badge';
import Bouton from './Bouton';
import { Link } from 'react-router-dom';
import { IconeCheck } from './Icone';

interface Props {
  dossier: DemandeAccreditation;
  onFermer: () => void;
}

/**
 * Modal promoteur : détails complets d'un dossier — statut, dates, motifs,
 * arrêté, et bouton renouvellement si accrédité.
 * Se ferme via bouton ✕ ou clic sur le backdrop.
 */
export default function ModalDetailDossier({ dossier: d, onFermer }: Props) {
  const dialogRef = useRef<HTMLDivElement>(null);

  // Fermer sur Échap
  useEffect(() => {
    function onKey(e: KeyboardEvent) { if (e.key === 'Escape') onFermer(); }
    document.addEventListener('keydown', onKey);
    return () => document.removeEventListener('keydown', onKey);
  }, [onFermer]);

  // Fermer si clic sur le backdrop (hors de la boîte)
  function clickBackdrop(e: React.MouseEvent) {
    if (dialogRef.current && !dialogRef.current.contains(e.target as Node)) onFermer();
  }

  const typeLibelle = TYPE_LIBELLE[d.statutDemande] ?? d.statutDemande;
  const icon        = ICONE_STATUT[d.statutDemande] ?? '📄';

  return (
    <div
      className="fixed inset-0 z-50 flex items-center justify-center p-4"
      style={{ background: 'rgba(10,20,10,0.55)' }}
      onClick={clickBackdrop}
    >
      <div
        ref={dialogRef}
        className="bg-white rounded-2xl shadow-2xl w-full max-w-lg max-h-[90vh] overflow-y-auto
                   animate-fade-in"
        role="dialog"
        aria-modal="true"
        aria-labelledby="modal-titre"
      >
        {/* En-tête */}
        <div className="flex items-start justify-between p-5 border-b border-sable-100">
          <div>
            <div className="flex items-center gap-2">
              <span className="text-2xl">{icon}</span>
              <h2 id="modal-titre" className="font-bold text-encre text-lg leading-tight">
                {d.libelleDemande ?? `Dossier #${d.idDemandeAccreditation}`}
              </h2>
            </div>
            <div className="flex items-center gap-2 mt-2">
              <span className="text-xs font-mono text-encre-claire">
                #{d.idDemandeAccreditation}
              </span>
              <BadgeStatut statut={d.statutDemande} />
            </div>
          </div>
          <button
            onClick={onFermer}
            className="text-encre-claire hover:text-encre text-2xl leading-none p-1 -mr-1"
            aria-label="Fermer"
          >
            ✕
          </button>
        </div>

        {/* Corps */}
        <div className="p-5 space-y-5">
          {/* Section statut */}
          <Section titre="État du dossier">
            <Ligne libelle="Statut" valeur={typeLibelle} />
            {d.dateDecision && <Ligne libelle="Date de décision" valeur={fmt(d.dateDecision)} />}
            {d.dateValidite  && <Ligne libelle="Date de validation" valeur={fmt(d.dateValidite)} />}
          </Section>

          {/* Accréditation */}
          {d.numeroAccreditation && (
            <Section titre="Accréditation">
              <Ligne libelle="Numéro d'arrêté" valeur={d.numeroAccreditation} accent="vert" />
              {d.dateExpiration && (
                <Ligne
                  libelle="Expire le"
                  valeur={fmt(d.dateExpiration)}
                  accent={isExpireBientot(d.dateExpiration) ? 'ambre' : undefined}
                />
              )}
            </Section>
          )}

          {/* Compléments demandés */}
          {d.motifComplements && (
            <Section titre="Compléments demandés" couleur="ambre">
              <p className="text-sm text-amber-800 bg-amber-50 rounded-lg p-3 leading-relaxed">
                {d.motifComplements}
              </p>
            </Section>
          )}

          {/* Motif de rejet */}
          {d.motifRejet && (
            <Section titre="Motif du rejet" couleur="rouge">
              <p className="text-sm text-red-800 bg-red-50 rounded-lg p-3 leading-relaxed">
                {d.motifRejet}
              </p>
            </Section>
          )}
        </div>

        {/* Pied */}
        <div className="p-5 pt-0 flex flex-wrap gap-3">
          {d.statutDemande === 'ACCREDITEE' && d.numeroAccreditation && (
            <Link to={`/renouveler/${d.numeroAccreditation}`} onClick={onFermer}>
              <Bouton
                variante="primary"
                taille="sm"
                icone={<IconeCheck className="w-4 h-4" />}
              >
                🔄 Renouveler l'accréditation
              </Bouton>
            </Link>
          )}
          <Bouton variante="ghost" taille="sm" onClick={onFermer}>
            Fermer
          </Bouton>
        </div>
      </div>
    </div>
  );
}

function Section({
  titre, children, couleur,
}: {
  titre: string; children: React.ReactNode; couleur?: 'ambre' | 'rouge';
}) {
  const border = couleur === 'ambre' ? 'border-amber-200' : couleur === 'rouge' ? 'border-red-200' : 'border-sable-100';
  const titreClass = couleur === 'ambre' ? 'text-amber-700' : couleur === 'rouge' ? 'text-red-700' : 'text-encre-claire';
  return (
    <div className={`border-t ${border} pt-4`}>
      <div className={`text-xs font-semibold uppercase tracking-wide mb-2 ${titreClass}`}>
        {titre}
      </div>
      {children}
    </div>
  );
}

function Ligne({
  libelle, valeur, accent,
}: {
  libelle: string; valeur: string; accent?: 'vert' | 'ambre';
}) {
  const vc = accent === 'vert' ? 'text-burkina-vert font-semibold'
           : accent === 'ambre' ? 'text-amber-600 font-medium' : 'text-encre';
  return (
    <div className="flex justify-between gap-4 text-sm py-0.5">
      <span className="text-encre-claire shrink-0">{libelle}</span>
      <span className={`text-right ${vc}`}>{valeur}</span>
    </div>
  );
}

function fmt(iso: string): string {
  try {
    return new Intl.DateTimeFormat('fr-FR', { day: '2-digit', month: 'long', year: 'numeric' })
      .format(new Date(iso));
  } catch { return iso; }
}

function isExpireBientot(iso: string): boolean {
  try { return new Date(iso).getTime() - Date.now() < 90 * 24 * 60 * 60 * 1000; }
  catch { return false; }
}

const TYPE_LIBELLE: Record<string, string> = {
  BROUILLON: 'Brouillon (non soumis)',
  SOUMISE: 'Soumis — en attente de prise en charge',
  EN_INSTRUCTION: 'En cours d\'instruction par la DGRI',
  COMPLEMENTS_REQUIS: 'Compléments requis',
  EN_EVALUATION: 'Soumis à la commission d\'évaluation',
  RESULTATS_UPLOADES: 'Résultats de la commission disponibles',
  ACCREDITEE: 'Accréditation accordée ✅',
  REJETEE: 'Dossier rejeté',
};

const ICONE_STATUT: Record<string, string> = {
  BROUILLON: '✏️',
  SOUMISE: '📬',
  EN_INSTRUCTION: '🔍',
  COMPLEMENTS_REQUIS: '⚠️',
  EN_EVALUATION: '🏛️',
  RESULTATS_UPLOADES: '📊',
  ACCREDITEE: '🏆',
  REJETEE: '❌',
};
