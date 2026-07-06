import { useEffect, useState } from 'react';
import { useNavigate, useParams } from 'react-router-dom';
import { apiClient } from '../api/client';
import { ENDPOINTS } from '../api/endpoints';
import Carte from '../components/Carte';
import Bouton from '../components/Bouton';
import { IconeCheck } from '../components/Icone';

type Mode = 'MOBILE_MONEY' | 'CARTE_BANCAIRE' | 'VIREMENT';

// Clé de stockage : on mémorise la demande en cours de paiement avant la
// redirection vers Faso Arzéka, pour que la page de retour sache laquelle
// interroger (le statut est confirmé côté serveur via le callback).
export const CLE_PAIEMENT_DEMANDE = 'paiement_demande_id';

// Page de paiement des frais d'analyse via Faso Arzéka.
// - Mode RÉEL  : /paiements/initier renvoie une URL → redirection vers la
//   page de paiement hébergée par Faso Arzéka, puis retour sur /paiement/retour.
// - Mode SIMULÉ (dev) : pas d'URL → on appelle /paiements/simuler.
export default function PagePaiement() {
  const { idDemande } = useParams<{ idDemande: string }>();
  const navigate = useNavigate();

  const [mode, setMode] = useState<Mode>('MOBILE_MONEY');
  const [numero, setNumero] = useState('');
  const [traitement, setTraitement] = useState(false);
  const [succes, setSucces] = useState<string | null>(null);
  const [erreur, setErreur] = useState<string | null>(null);
  const [montant, setMontant] = useState<number | null>(null);
  const [libelleType, setLibelleType] = useState<string | null>(null);

  const id = idDemande ? Number(idDemande) : NaN;

  // Récupère le montant réel des frais (paramétré par type de demande).
  useEffect(() => {
    if (Number.isNaN(id)) return;
    apiClient
      .get(ENDPOINTS.paiementMontant, { params: { idDemande: id } })
      .then((r) => {
        setMontant(r.data?.montant != null ? Number(r.data.montant) : null);
        setLibelleType(r.data?.libelleTypeDemande ?? null);
      })
      .catch(() => {
        /* montant indisponible : on laisse l'affichage neutre */
      });
  }, [id]);

  async function payer() {
    if (Number.isNaN(id)) {
      setErreur('Identifiant de demande invalide.');
      return;
    }
    setTraitement(true);
    setErreur(null);
    try {
      // Le backend n'accepte que MOBILE_MONEY et CARTE_BANCAIRE (enum
      // EModePaiement). On rattache VIREMENT à CARTE_BANCAIRE.
      const modeBackend = mode === 'VIREMENT' ? 'CARTE_BANCAIRE' : mode;

      // 1) Initier la transaction côté backend (crée la transaction Faso Arzéka).
      const init = await apiClient.post(
        `${ENDPOINTS.paiementInitier}?idDemande=${id}&mode=${modeBackend}`,
      );
      const urlRedirection: string | null = init.data?.urlRedirection ?? null;

      if (urlRedirection) {
        // 2a) Mode RÉEL : on mémorise la demande puis on redirige vers la page
        //     de paiement hébergée par Faso Arzéka.
        sessionStorage.setItem(CLE_PAIEMENT_DEMANDE, String(id));
        window.location.href = urlRedirection;
        return; // la navigation quitte la page
      }

      // 2b) Mode SIMULÉ : pas de page hébergée → validation immédiate.
      await apiClient.post(
        `${ENDPOINTS.paiementSimuler}?idDemande=${id}&mode=${modeBackend}`,
      );
      setSucces('Paiement effectué avec succès, votre dossier est en cours d\'instruction');
    } catch (e: any) {
      setErreur(e.response?.data?.message ?? e.message ?? 'Erreur de paiement');
    } finally {
      setTraitement(false);
    }
  }

  return (
    <div className="max-w-3xl mx-auto space-y-6">
      {/* Modale popup de succès : superposée à la page courante.
          Reste affichée jusqu'au clic sur OK qui redirige vers le dashboard. */}
      {succes && (
        <ModaleSucces
          message={succes}
          onFermer={() => navigate('/demandes')}
        />
      )}
      <div>
        <h1 className="text-3xl font-bold text-encre">Paiement des frais d'analyse</h1>
        <p className="text-encre-claire mt-1">
          Le règlement des frais d'analyse est obligatoire pour la prise en charge de votre
          dossier par la DGRI.
        </p>
      </div>

      {/* Sélection du mode */}
      <Carte className="p-6 space-y-4">
        <h2 className="font-semibold text-encre">1. Choisissez votre mode de paiement</h2>
        <div className="grid sm:grid-cols-3 gap-3">
          <Option
            actif={mode === 'MOBILE_MONEY'}
            onClic={() => setMode('MOBILE_MONEY')}
            titre="Mobile Money"
            description="Orange Money, Moov Money"
            emoji="📱"
          />
          <Option
            actif={mode === 'CARTE_BANCAIRE'}
            onClic={() => setMode('CARTE_BANCAIRE')}
            titre="Carte bancaire"
            description="Visa, Mastercard"
            emoji="💳"
          />
          <Option
            actif={mode === 'VIREMENT'}
            onClic={() => setMode('VIREMENT')}
            titre="Virement"
            description="Compte BIB / Coris"
            emoji="🏦"
          />
        </div>
      </Carte>

      {/* Saisie spécifique */}
      <Carte className="p-6 space-y-4">
        <h2 className="font-semibold text-encre">2. Renseignez vos identifiants de paiement</h2>
        <div className="grid sm:grid-cols-2 gap-3">
          {mode === 'MOBILE_MONEY' && (
            <Champ label="Numéro Mobile Money *" placeholder="+226 7X XX XX XX"
                   valeur={numero} onChange={setNumero} />
          )}
          {mode === 'CARTE_BANCAIRE' && (
            <Champ label="Numéro de carte *" placeholder="•••• •••• •••• ••••"
                   valeur={numero} onChange={setNumero} />
          )}
          {mode === 'VIREMENT' && (
            <Champ label="RIB / IBAN *" placeholder="BF00 ••••• •••••"
                   valeur={numero} onChange={setNumero} />
          )}
        </div>
        <div className="text-xs text-encre-claire italic">
          Mode démonstration : aucun débit réel n'est effectué.
        </div>
      </Carte>

      {/* Récapitulatif */}
      <Carte className="p-6 bg-emerald-50/40 border-emerald-200">
        <div className="flex justify-between items-center">
          <div>
            <div className="text-sm text-encre-claire">
              Frais d'analyse{libelleType ? ` — ${libelleType}` : ''}
            </div>
            <div className="font-display text-2xl font-bold text-encre">
              {montant != null ? `${montant.toLocaleString('fr-FR')} FCFA` : '—'}
            </div>
          </div>
          <Bouton onClick={payer} disabled={traitement || !numero}
                  variante="primary" taille="lg">
            {traitement ? 'Traitement…' : 'Payer maintenant'}
          </Bouton>
        </div>
      </Carte>

      {erreur && (
        <Carte className="p-3 border-burkina-rouge/30 bg-red-50 text-burkina-rouge text-sm">
          ❌ {erreur}
        </Carte>
      )}

      <div className="flex flex-col items-center gap-2 text-xs text-encre-claire">
        <span>🔒 Paiement sécurisé via <strong className="text-burkina-vert">Faso Arzéka</strong> (simulation)</span>
      </div>
    </div>
  );
}

function Option({
  actif, onClic, titre, description, emoji,
}: {
  actif: boolean;
  onClic: () => void;
  titre: string;
  description: string;
  emoji: string;
}) {
  return (
    <button
      onClick={onClic}
      className={[
        'p-4 rounded-lg border-2 text-left transition-all',
        actif
          ? 'border-burkina-vert bg-burkina-vert/5 ring-2 ring-burkina-vert/20'
          : 'border-sable-200 hover:border-burkina-vert/50',
      ].join(' ')}
    >
      <div className="text-2xl mb-1">{emoji}</div>
      <div className="font-semibold text-encre">{titre}</div>
      <div className="text-xs text-encre-claire">{description}</div>
    </button>
  );
}

function Champ({ label, valeur, onChange, placeholder }: {
  label: string; valeur: string; onChange: (v: string) => void; placeholder?: string;
}) {
  return (
    <label className="block">
      <span className="block text-sm font-medium text-encre mb-1">{label}</span>
      <input
        type="text"
        value={valeur}
        onChange={(e) => onChange(e.target.value)}
        placeholder={placeholder}
        className="w-full px-3 py-2 rounded-lg border border-sable-200 bg-white
                   focus:border-burkina-vert focus:ring-2 focus:ring-burkina-vert/20 transition-colors"
      />
    </label>
  );
}

// Modale plein-écran (overlay semi-transparent + carte centrée).
// Bloque l'interaction avec la page tant que l'utilisateur n'a pas confirmé.
function ModaleSucces({ message, onFermer }: { message: string; onFermer: () => void }) {
  return (
    <div
      role="dialog"
      aria-modal="true"
      className="fixed inset-0 z-50 flex items-center justify-center bg-encre/60 p-4 animate-fade-in"
    >
      <Carte className="max-w-md w-full p-8 text-center bg-white">
        <div className="w-16 h-16 rounded-full bg-burkina-vert/10 flex items-center justify-center mx-auto mb-4">
          <IconeCheck className="w-10 h-10 text-burkina-vert" />
        </div>
        <h2 className="text-xl font-bold text-encre mb-2">Paiement validé</h2>
        <p className="text-encre-claire mb-6">{message}</p>
        <Bouton variante="primary" onClick={onFermer}>
          OK, voir mes demandes
        </Bouton>
      </Carte>
    </div>
  );
}
