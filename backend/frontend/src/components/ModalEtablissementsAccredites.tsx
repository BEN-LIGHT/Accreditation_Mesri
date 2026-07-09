import { useEffect, useRef, useState } from 'react';
import { apiClient } from '../api/client';
import { ENDPOINTS } from '../api/endpoints';

interface Etablissement {
  idEtablissement: number;
  nomEtablissement: string;
  typeEtablissement?: string;
  region?: string;
  numeroAccreditation?: string;
  dateExpiration?: string;
}

interface Props {
  onFermer: () => void;
}

/**
 * Modal listant tous les établissements accrédités de la session en cours.
 * Données issues du répertoire public (/repertoire).
 */
export default function ModalEtablissementsAccredites({ onFermer }: Props) {
  const [items, setItems] = useState<Etablissement[]>([]);
  const [filtre, setFiltre] = useState('');
  const [chargement, setChargement] = useState(true);
  const [erreur, setErreur] = useState<string | null>(null);
  const dialogRef = useRef<HTMLDivElement>(null);

  useEffect(() => {
    apiClient
      .get<Etablissement[]>(ENDPOINTS.repertoire)
      .then((r) => setItems(r.data ?? []))
      .catch(() => setErreur('Impossible de charger la liste.'))
      .finally(() => setChargement(false));
  }, []);

  // Fermer sur Échap
  useEffect(() => {
    function onKey(e: KeyboardEvent) { if (e.key === 'Escape') onFermer(); }
    document.addEventListener('keydown', onKey);
    return () => document.removeEventListener('keydown', onKey);
  }, [onFermer]);

  function clickBackdrop(e: React.MouseEvent) {
    if (dialogRef.current && !dialogRef.current.contains(e.target as Node)) onFermer();
  }

  const filtres = filtre.trim().toLowerCase();
  const affichés = filtres
    ? items.filter(
        (e) =>
          e.nomEtablissement?.toLowerCase().includes(filtres) ||
          e.region?.toLowerCase().includes(filtres) ||
          e.numeroAccreditation?.toLowerCase().includes(filtres),
      )
    : items;

  return (
    <div
      className="fixed inset-0 z-50 flex items-center justify-center p-4"
      style={{ background: 'rgba(10,20,10,0.55)' }}
      onClick={clickBackdrop}
    >
      <div
        ref={dialogRef}
        className="bg-white rounded-2xl shadow-2xl w-full max-w-2xl max-h-[85vh] flex flex-col
                   animate-fade-in"
        role="dialog"
        aria-modal="true"
        aria-labelledby="modal-etab-titre"
      >
        {/* En-tête */}
        <div className="flex items-center justify-between p-5 border-b border-sable-100 shrink-0">
          <div>
            <h2 id="modal-etab-titre" className="font-bold text-encre text-lg">
              🏛️ Établissements accrédités
            </h2>
            <p className="text-sm text-encre-claire mt-0.5">
              {chargement ? '…' : `${affichés.length} établissement${affichés.length !== 1 ? 's' : ''}`}
            </p>
          </div>
          <button
            onClick={onFermer}
            className="text-encre-claire hover:text-encre text-2xl leading-none p-1 -mr-1"
            aria-label="Fermer"
          >
            ✕
          </button>
        </div>

        {/* Barre de recherche */}
        <div className="px-5 py-3 border-b border-sable-100 shrink-0">
          <input
            type="text"
            value={filtre}
            onChange={(e) => setFiltre(e.target.value)}
            placeholder="Filtrer par nom, région ou numéro…"
            className="w-full px-3 py-2 rounded-lg border border-sable-200 bg-sable-50 text-sm
                       focus:border-burkina-vert focus:ring-2 focus:ring-burkina-vert/20 transition-colors"
          />
        </div>

        {/* Liste */}
        <div className="overflow-y-auto flex-1">
          {chargement && (
            <div className="p-8 text-center text-encre-claire text-sm">Chargement…</div>
          )}
          {erreur && (
            <div className="p-4 m-4 rounded-lg bg-red-50 text-red-700 text-sm">{erreur}</div>
          )}
          {!chargement && !erreur && affichés.length === 0 && (
            <div className="p-8 text-center text-encre-claire text-sm">
              Aucun établissement trouvé.
            </div>
          )}
          {!chargement && affichés.map((e, i) => (
            <div
              key={e.idEtablissement}
              className={[
                'px-5 py-4 flex items-start gap-3',
                i !== 0 ? 'border-t border-sable-50' : '',
              ].join(' ')}
            >
              <div className="w-9 h-9 rounded-full bg-burkina-vert/10 flex items-center justify-center
                              text-burkina-vert font-bold text-sm shrink-0">
                {(e.nomEtablissement?.[0] ?? '?').toUpperCase()}
              </div>
              <div className="flex-1 min-w-0">
                <div className="font-semibold text-encre text-sm leading-snug">
                  {e.nomEtablissement}
                </div>
                <div className="flex flex-wrap gap-x-4 gap-y-0.5 mt-1 text-xs text-encre-claire">
                  {e.region && <span>📍 {e.region}</span>}
                  {e.typeEtablissement && <span>🔬 {e.typeEtablissement}</span>}
                  {e.numeroAccreditation && (
                    <span className="text-burkina-vert font-medium">
                      ✅ {e.numeroAccreditation}
                    </span>
                  )}
                  {e.dateExpiration && (
                    <span>Expire le {fmtDate(e.dateExpiration)}</span>
                  )}
                </div>
              </div>
            </div>
          ))}
        </div>

        {/* Pied */}
        <div className="p-4 border-t border-sable-100 shrink-0 text-right">
          <button
            onClick={onFermer}
            className="text-sm text-encre-claire hover:text-encre transition-colors"
          >
            Fermer
          </button>
        </div>
      </div>
    </div>
  );
}

function fmtDate(iso: string): string {
  try {
    return new Intl.DateTimeFormat('fr-FR', { day: '2-digit', month: 'short', year: 'numeric' })
      .format(new Date(iso));
  } catch { return iso; }
}
