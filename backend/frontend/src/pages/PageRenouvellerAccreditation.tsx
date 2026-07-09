import { useEffect, useState } from 'react';
import { useNavigate, useParams } from 'react-router-dom';
import { apiClient } from '../api/client';
import { ENDPOINTS } from '../api/endpoints';
import { telechargerFichier } from '../api/telechargement';
import Carte from '../components/Carte';
import Bouton from '../components/Bouton';
import { IconeCheck, IconeDocument } from '../components/Icone';

interface InfoArrete {
  numero: string;
  dateSignature: string;
  dateExpiration: string;
  etablissement: string;
  promoteur: string;
  idDemande: number;
}

type Etape = 'saisie' | 'confirmation' | 'succes';

/**
 * Workflow de renouvellement d'accréditation.
 *
 * Étape 1 — Saisie du numéro d'arrêté (pré-rempli si venu de /demandes).
 * Étape 2 — Confirmation : affiche les infos actuelles + durée renouvellement.
 * Étape 3 — Succès : nouveau numéro + téléchargement du nouvel arrêté.
 */
export default function PageRenouvellerAccreditation() {
  const { numero: numeroParam } = useParams<{ numero?: string }>();
  const navigate = useNavigate();

  const [etape, setEtape] = useState<Etape>(numeroParam ? 'confirmation' : 'saisie');
  const [numero, setNumero] = useState(numeroParam ?? '');
  const [info, setInfo] = useState<InfoArrete | null>(null);
  const [nouveauNumero, setNouveauNumero] = useState<string | null>(null);
  const [nouvelleDateExpiration, setNouvelleDateExpiration] = useState<string | null>(null);

  const [chargementInfo, setChargementInfo] = useState(false);
  const [renouvellementEnCours, setRenouvellementEnCours] = useState(false);
  const [erreur, setErreur] = useState<string | null>(null);

  // Si numéro pré-rempli, charger les infos immédiatement.
  useEffect(() => {
    if (numeroParam) chargerInfo(numeroParam);
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, []);

  async function chargerInfo(num: string) {
    setChargementInfo(true);
    setErreur(null);
    try {
      const rep = await apiClient.get<InfoArrete>(ENDPOINTS.arreteInfo(num.trim()));
      setInfo(rep.data);
      setEtape('confirmation');
    } catch (e: any) {
      if (e.response?.status === 404) {
        setErreur(`Aucun arrêté trouvé avec le numéro « ${num.trim()} ».`);
      } else {
        setErreur(e.response?.data?.message ?? 'Erreur lors de la vérification du numéro.');
      }
    } finally {
      setChargementInfo(false);
    }
  }

  async function confirmerRenouvellement() {
    if (!info) return;
    setRenouvellementEnCours(true);
    setErreur(null);
    try {
      const rep = await apiClient.post(ENDPOINTS.arreteRenouveler(info.numero));
      setNouveauNumero(rep.data?.nouveauNumero);
      setNouvelleDateExpiration(rep.data?.dateExpiration);
      setEtape('succes');
      // Téléchargement automatique du nouveau PDF.
      if (rep.data?.nouveauNumero) {
        try {
          await telechargerFichier(
            ENDPOINTS.arretePdf(rep.data.nouveauNumero),
            `arrete-${rep.data.nouveauNumero}.pdf`,
          );
        } catch {
          // Le PDF sera téléchargeable manuellement.
        }
      }
    } catch (e: any) {
      setErreur(e.response?.data?.message ?? e.message ?? 'Renouvellement impossible.');
    } finally {
      setRenouvellementEnCours(false);
    }
  }

  return (
    <div className="max-w-2xl mx-auto space-y-6">
      <div>
        <h1 className="text-3xl font-bold text-encre">Renouvellement d'accréditation</h1>
        <p className="text-encre-claire mt-1">
          Renouvelez votre accréditation pour une période supplémentaire d'un an.
        </p>
      </div>

      {/* Indicateur d'étapes */}
      <div className="flex items-center gap-2 text-xs">
        {(['saisie', 'confirmation', 'succes'] as Etape[]).map((e, i) => (
          <div key={e} className="flex items-center gap-2">
            {i > 0 && <div className="h-px w-8 bg-sable-200" />}
            <div className={[
              'flex items-center gap-1.5 px-3 py-1 rounded-full font-medium',
              etape === e ? 'bg-burkina-vert text-white' :
              (['saisie', 'confirmation', 'succes'].indexOf(etape) > i)
                ? 'bg-emerald-100 text-burkina-vert' : 'bg-sable-100 text-encre-claire',
            ].join(' ')}>
              <span>{i + 1}</span>
              <span>
                {e === 'saisie' ? 'Numéro' : e === 'confirmation' ? 'Confirmation' : 'Succès'}
              </span>
            </div>
          </div>
        ))}
      </div>

      {erreur && (
        <Carte className="p-3 border-burkina-rouge/30 bg-red-50 text-burkina-rouge text-sm">
          ❌ {erreur}
        </Carte>
      )}

      {/* ── Étape 1 : saisie du numéro ── */}
      {etape === 'saisie' && (
        <Carte className="p-6 space-y-4">
          <h2 className="font-semibold text-encre">Saisissez votre numéro d'arrêté</h2>
          <p className="text-sm text-encre-claire">
            Le numéro figure sur votre arrêté d'accréditation actuel. Format : BUR-RES-AAAA-XXXX
          </p>
          <div>
            <label className="block text-sm font-medium text-encre mb-1">
              Numéro d'arrêté <span className="text-burkina-rouge">*</span>
            </label>
            <input
              type="text"
              value={numero}
              onChange={(e) => setNumero(e.target.value.toUpperCase())}
              placeholder="BUR-RES-2026-0001"
              className="w-full px-3 py-2 rounded-lg border border-sable-200 bg-white font-mono
                         focus:border-burkina-vert focus:ring-2 focus:ring-burkina-vert/20 transition-colors"
            />
          </div>
          <Bouton
            variante="primary"
            disabled={!numero.trim() || chargementInfo}
            onClick={() => chargerInfo(numero)}
          >
            {chargementInfo ? 'Vérification…' : 'Vérifier le numéro →'}
          </Bouton>
        </Carte>
      )}

      {/* ── Étape 2 : confirmation ── */}
      {etape === 'confirmation' && info && (
        <Carte className="p-6 space-y-5">
          <h2 className="font-semibold text-encre">Confirmez le renouvellement</h2>

          {/* Infos actuelles */}
          <div className="rounded-lg bg-sable-50 border border-sable-200 p-4 space-y-2 text-sm">
            <div className="font-semibold text-encre mb-1">Accréditation actuelle</div>
            <Ligne libelle="Numéro" valeur={info.numero} />
            <Ligne libelle="Établissement" valeur={info.etablissement} />
            <Ligne libelle="Promoteur" valeur={info.promoteur} />
            <Ligne libelle="Date de signature" valeur={fmtDate(info.dateSignature)} />
            <Ligne
              libelle="Expiration actuelle"
              valeur={fmtDate(info.dateExpiration)}
              accentue={isExpireBientot(info.dateExpiration)}
            />
          </div>

          {/* Ce qui va changer */}
          <div className="rounded-lg bg-emerald-50/60 border border-burkina-vert/30 p-4 space-y-2 text-sm">
            <div className="font-semibold text-burkina-vert mb-1">Après renouvellement</div>
            <Ligne libelle="Durée ajoutée" valeur="1 an" />
            <Ligne
              libelle="Nouvelle expiration"
              valeur={calculerNouvelleExpiration(info.dateExpiration)}
            />
            <Ligne libelle="Nouveau numéro" valeur="Généré automatiquement" />
          </div>

          <div className="flex flex-wrap gap-3">
            <Bouton
              variante="primary"
              icone={<IconeCheck className="w-4 h-4" />}
              disabled={renouvellementEnCours}
              onClick={confirmerRenouvellement}
            >
              {renouvellementEnCours ? 'Renouvellement en cours…' : '✅ Confirmer le renouvellement'}
            </Bouton>
            <Bouton variante="ghost" onClick={() => { setEtape('saisie'); setInfo(null); }}>
              ← Modifier le numéro
            </Bouton>
          </div>
        </Carte>
      )}

      {/* ── Étape 3 : succès ── */}
      {etape === 'succes' && nouveauNumero && (
        <Carte className="p-8 text-center bg-white">
          <div className="w-16 h-16 rounded-full bg-burkina-vert/10 flex items-center justify-center mx-auto mb-4">
            <IconeCheck className="w-10 h-10 text-burkina-vert" />
          </div>
          <h2 className="text-xl font-bold text-encre mb-2">🎉 Renouvellement accordé !</h2>
          <p className="text-encre-claire mb-1">Votre accréditation a été renouvelée.</p>
          <p className="text-sm text-encre-claire mb-4">
            Le nouvel arrêté a été téléchargé automatiquement sur votre poste.
          </p>

          <div className="rounded-lg bg-sable-50 border border-sable-200 p-4 mb-6 text-left space-y-2 text-sm">
            <Ligne libelle="Nouveau numéro" valeur={nouveauNumero} />
            {nouvelleDateExpiration && (
              <Ligne libelle="Valable jusqu'au" valeur={fmtDate(nouvelleDateExpiration)} />
            )}
          </div>

          <div className="flex flex-col sm:flex-row gap-3 justify-center">
            <Bouton
              variante="primary"
              icone={<IconeDocument className="w-4 h-4" />}
              onClick={() => telechargerFichier(
                ENDPOINTS.arretePdf(nouveauNumero!), `arrete-${nouveauNumero}.pdf`
              )}
            >
              📄 Re-télécharger l'arrêté
            </Bouton>
            <Bouton variante="secondary" onClick={() => navigate('/demandes')}>
              Voir mes demandes
            </Bouton>
          </div>
        </Carte>
      )}
    </div>
  );
}

function Ligne({ libelle, valeur, accentue }: {
  libelle: string; valeur: string; accentue?: boolean;
}) {
  return (
    <div className="flex justify-between gap-4">
      <span className="text-encre-claire shrink-0">{libelle}</span>
      <span className={['font-medium text-right', accentue ? 'text-amber-600' : 'text-encre'].join(' ')}>
        {valeur}
      </span>
    </div>
  );
}

function fmtDate(iso: string): string {
  try {
    return new Intl.DateTimeFormat('fr-FR', { day: '2-digit', month: 'long', year: 'numeric' })
      .format(new Date(iso));
  } catch { return iso; }
}

function isExpireBientot(iso: string): boolean {
  try {
    const diff = new Date(iso).getTime() - Date.now();
    return diff < 90 * 24 * 60 * 60 * 1000; // moins de 90 jours
  } catch { return false; }
}

function calculerNouvelleExpiration(iso: string): string {
  try {
    const base = new Date(iso).getTime() > Date.now()
      ? new Date(iso)
      : new Date();
    const d = new Date(base);
    d.setFullYear(d.getFullYear() + 1);
    return fmtDate(d.toISOString());
  } catch { return '—'; }
}
