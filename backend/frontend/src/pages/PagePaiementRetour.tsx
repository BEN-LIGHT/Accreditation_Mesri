import { useEffect, useRef, useState } from 'react';
import { useNavigate, useSearchParams } from 'react-router-dom';
import { apiClient } from '../api/client';
import { ENDPOINTS } from '../api/endpoints';
import Carte from '../components/Carte';
import Bouton from '../components/Bouton';
import { IconeCheck, IconeAlerte } from '../components/Icone';
import { CLE_PAIEMENT_DEMANDE } from './PagePaiement';

// Page de retour après paiement Faso Arzéka.
// Faso Arzéka redirige le promoteur ici après la page de paiement hébergée.
// Le statut réel est confirmé côté serveur par le callback signé ; on se
// contente d'interroger /paiements/statut jusqu'à obtenir VALIDE ou ECHOUE.
type Etat = 'attente' | 'valide' | 'echoue' | 'introuvable';

const INTERVALLE_MS = 2500;
const MAX_TENTATIVES = 24; // ~60 s de polling

export default function PagePaiementRetour() {
  const navigate = useNavigate();
  const [params] = useSearchParams();
  const [etat, setEtat] = useState<Etat>('attente');
  const tentatives = useRef(0);

  // idDemande : priorité au query-param, sinon ce qu'on a mémorisé avant la
  // redirection (sessionStorage).
  const idDepuisQuery = params.get('idDemande');
  const idDemande = idDepuisQuery ?? sessionStorage.getItem(CLE_PAIEMENT_DEMANDE);

  useEffect(() => {
    if (!idDemande) {
      setEtat('introuvable');
      return;
    }

    let actif = true;
    let timer: ReturnType<typeof setTimeout>;

    async function verifier() {
      try {
        const r = await apiClient.get(ENDPOINTS.paiementStatut, {
          params: { idDemande },
        });
        const statut = r.data?.statutPaiement;
        if (!actif) return;

        if (statut === 'VALIDE') {
          sessionStorage.removeItem(CLE_PAIEMENT_DEMANDE);
          setEtat('valide');
          return;
        }
        if (statut === 'ECHOUE') {
          setEtat('echoue');
          return;
        }
      } catch {
        /* on retente : un aléa réseau ne doit pas figer l'écran */
      }

      tentatives.current += 1;
      if (tentatives.current >= MAX_TENTATIVES) {
        // Toujours en attente après le délai max : on laisse l'utilisateur
        // revenir à ses demandes (le callback finira par confirmer).
        return;
      }
      if (actif) timer = setTimeout(verifier, INTERVALLE_MS);
    }

    verifier();
    return () => {
      actif = false;
      clearTimeout(timer);
    };
  }, [idDemande]);

  return (
    <div className="max-w-lg mx-auto mt-10">
      <Carte className="p-8 text-center">
        {etat === 'attente' && (
          <>
            <div className="w-16 h-16 rounded-full border-4 border-burkina-vert/30 border-t-burkina-vert animate-spin mx-auto mb-5" />
            <h1 className="text-xl font-bold text-encre mb-2">Confirmation du paiement…</h1>
            <p className="text-encre-claire text-sm">
              Nous vérifions la confirmation de Faso Arzéka. Merci de patienter
              quelques instants sans fermer cette page.
            </p>
          </>
        )}

        {etat === 'valide' && (
          <>
            <div className="w-16 h-16 rounded-full bg-burkina-vert/10 flex items-center justify-center mx-auto mb-4">
              <IconeCheck className="w-10 h-10 text-burkina-vert" />
            </div>
            <h1 className="text-xl font-bold text-encre mb-2">Paiement confirmé</h1>
            <p className="text-encre-claire mb-6">
              Vos frais d'analyse ont bien été réglés. Votre dossier va être pris
              en charge par la DGRI.
            </p>
            <Bouton variante="primary" onClick={() => navigate('/demandes')}>
              Voir mes demandes
            </Bouton>
          </>
        )}

        {etat === 'echoue' && (
          <>
            <div className="w-16 h-16 rounded-full bg-red-50 flex items-center justify-center mx-auto mb-4">
              <IconeAlerte className="w-10 h-10 text-burkina-rouge" />
            </div>
            <h1 className="text-xl font-bold text-encre mb-2">Paiement non abouti</h1>
            <p className="text-encre-claire mb-6">
              Le paiement n'a pas pu être confirmé. Vous pouvez réessayer depuis
              la liste de vos demandes.
            </p>
            <Bouton variante="primary" onClick={() => navigate('/demandes')}>
              Retour à mes demandes
            </Bouton>
          </>
        )}

        {etat === 'introuvable' && (
          <>
            <h1 className="text-xl font-bold text-encre mb-2">Demande introuvable</h1>
            <p className="text-encre-claire mb-6">
              Impossible d'identifier le dossier concerné par ce paiement.
            </p>
            <Bouton variante="primary" onClick={() => navigate('/demandes')}>
              Retour à mes demandes
            </Bouton>
          </>
        )}
      </Carte>
    </div>
  );
}
