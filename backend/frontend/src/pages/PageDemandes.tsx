import { useEffect, useState } from 'react';
import { Link, useNavigate, useSearchParams } from 'react-router-dom';
import { apiClient } from '../api/client';
import { ENDPOINTS } from '../api/endpoints';
import { telechargerFichier } from '../api/telechargement';
import type { DemandeAccreditation, StatutDemande } from '../types/api';
import Carte from '../components/Carte';
import Bouton from '../components/Bouton';
import { BadgeStatut } from '../components/Badge';
import ModalDetailDossier from '../components/ModalDetailDossier';
import ModalEtablissementsAccredites from '../components/ModalEtablissementsAccredites';
import {
  IconePlus,
  IconeDocument,
  IconeTelecharger,
  IconeCheck,
  IconeCrayon,
  IconePoubelle,
  IconeListe,
  IconeRefresh,
  IconeCarte,
} from '../components/Icone';

const LIBELLE_STATUT: Record<StatutDemande, string> = {
  BROUILLON:          'Brouillon',
  SOUMISE:            'Soumise',
  EN_INSTRUCTION:     'En instruction',
  COMPLEMENTS_REQUIS: 'Compléments requis',
  EN_EVALUATION:      'En évaluation',
  RESULTATS_UPLOADES: 'Résultats déposés',
  EN_COURS_ACCREDITATION: 'En cours d\'accréditation',
  ACCREDITEE:         'Accréditée',
  REJETEE:            'Rejetée',
};

const TOUS_LES_STATUTS: StatutDemande[] = [
  'BROUILLON', 'SOUMISE', 'EN_INSTRUCTION', 'COMPLEMENTS_REQUIS',
  'EN_EVALUATION', 'RESULTATS_UPLOADES', 'EN_COURS_ACCREDITATION', 'ACCREDITEE', 'REJETEE',
];

export default function PageDemandes() {
  const navigate = useNavigate();
  const [demandes, setDemandes] = useState<DemandeAccreditation[]>([]);
  const [erreur, setErreur] = useState<string | undefined>(undefined);
  const [chargement, setChargement] = useState(true);
  const [telechargementEnCours, setTelechargementEnCours] = useState<string | null>(null);
  const [dossierDetail, setDossierDetail] = useState<DemandeAccreditation | null>(null);
  const [modalEtab, setModalEtab] = useState(false);
  const [filtreStatut, setFiltreStatut] = useState<StatutDemande | 'TOUS'>('TOUS');
  const [recherchesParams] = useSearchParams();
  const idSoumis = recherchesParams.get('soumis');

  async function telechargerArrete(numero: string) {
    setTelechargementEnCours(numero);
    setErreur(undefined);
    try {
      await telechargerFichier(ENDPOINTS.arretePdf(numero), `arrete-${numero}.pdf`);
    } catch {
      setErreur("Erreur lors du téléchargement de l'arrêté. Veuillez réessayer.");
    } finally {
      setTelechargementEnCours(null);
    }
  }

  function recharger() {
    setChargement(true);
    apiClient
      .get<DemandeAccreditation[]>(ENDPOINTS.demandes)
      .then((r) => setDemandes(r.data))
      .catch((e) => setErreur(e.message))
      .finally(() => setChargement(false));
  }

  useEffect(recharger, []);

  function modifierBrouillon(id: number) {
    navigate(`/depot?idDemande=${id}`);
  }

  async function supprimerBrouillon(id: number) {
    const ok = confirm(
      `Supprimer définitivement le brouillon #${id} ? Cette action est irréversible.`,
    );
    if (!ok) return;
    try {
      await apiClient.delete(ENDPOINTS.workflowDemande(id, 'brouillon'));
      recharger();
    } catch (e: any) {
      setErreur(e.response?.data?.message ?? e.message ?? 'Suppression impossible');
    }
  }

  // Tri par id décroissant (nouvel ajout = id plus grand = en haut).
  const demandesTri = [...demandes].sort(
    (a, b) => b.idDemandeAccreditation - a.idDemandeAccreditation,
  );

  const demandesFiltrees =
    filtreStatut === 'TOUS'
      ? demandesTri
      : demandesTri.filter((d) => d.statutDemande === filtreStatut);

  return (
    <div className="space-y-6">
      {/* Modals */}
      {dossierDetail && (
        <ModalDetailDossier dossier={dossierDetail} onFermer={() => setDossierDetail(null)} />
      )}
      {modalEtab && (
        <ModalEtablissementsAccredites onFermer={() => setModalEtab(false)} />
      )}

      {/* En-tête de page */}
      <div className="flex flex-col sm:flex-row sm:items-end sm:justify-between gap-3">
        <div>
          <h1 className="text-3xl font-bold text-encre">Mes demandes d'accréditation</h1>
          <p className="text-encre-claire mt-1">
            Suivez l'état de vos dossiers et téléchargez vos arrêtés une fois la décision rendue.
          </p>
        </div>
        <div className="flex flex-wrap gap-2">
          <Bouton
            variante="ghost"
            taille="sm"
            icone={<IconeListe className="w-4 h-4" />}
            onClick={() => setModalEtab(true)}
          >
            Liste des accrédités
          </Bouton>
          <Link to="/depot">
            <Bouton icone={<IconePlus className="w-4 h-4" />}>
              Nouvelle demande
            </Bouton>
          </Link>
        </div>
      </div>

      {/* Filtre par statut */}
      <div className="flex flex-wrap gap-2 items-center">
        <span className="text-sm text-encre-claire font-medium">Filtrer :</span>
        <button
          onClick={() => setFiltreStatut('TOUS')}
          className={[
            'px-3 py-1 rounded-full text-sm font-medium border transition-colors',
            filtreStatut === 'TOUS'
              ? 'bg-encre text-white border-encre'
              : 'bg-white text-encre-claire border-sable-200 hover:border-encre-claire',
          ].join(' ')}
        >
          Tous ({demandes.length})
        </button>
        {TOUS_LES_STATUTS.filter((s) => demandes.some((d) => d.statutDemande === s)).map((s) => (
          <button
            key={s}
            onClick={() => setFiltreStatut(s)}
            className={[
              'px-3 py-1 rounded-full text-sm font-medium border transition-colors',
              filtreStatut === s
                ? 'bg-encre text-white border-encre'
                : 'bg-white text-encre-claire border-sable-200 hover:border-encre-claire',
            ].join(' ')}
          >
            {LIBELLE_STATUT[s]} ({demandes.filter((d) => d.statutDemande === s).length})
          </button>
        ))}
      </div>

      {/* Bandeau de succès après soumission */}
      {idSoumis && (
        <Carte className="p-4 border-emerald-300 bg-emerald-50 flex items-start gap-3">
          <IconeCheck className="w-6 h-6 text-burkina-vert shrink-0 mt-0.5" />
          <div>
            <div className="font-semibold text-encre">
              Votre dossier #{idSoumis} a bien été soumis.
            </div>
            <div className="text-sm text-encre-claire mt-0.5">
              Pour déclencher l'instruction par la DGRI, veuillez régler les frais
              d'analyse via le bouton « Payer les frais » ci-dessous.
            </div>
          </div>
        </Carte>
      )}

      {erreur && (
        <Carte className="p-4 border-burkina-rouge/30 bg-red-50 text-burkina-rouge text-sm">
          Erreur : {erreur}
        </Carte>
      )}

      {/* Liste des demandes */}
      {chargement ? (
        <Carte className="p-8 text-center text-encre-claire">Chargement…</Carte>
      ) : demandesFiltrees.length === 0 ? (
        <Carte className="p-10 text-center">
          <IconeDocument className="w-12 h-12 mx-auto text-sable-300" />
          <div className="mt-4 font-semibold text-encre">
            {filtreStatut === 'TOUS'
              ? 'Aucune demande pour le moment'
              : `Aucune demande avec le statut « ${LIBELLE_STATUT[filtreStatut as StatutDemande]} »`}
          </div>
          {filtreStatut === 'TOUS' && (
            <div className="text-sm text-encre-claire mt-1">
              Cliquez sur « Nouvelle demande » pour démarrer un dossier.
            </div>
          )}
        </Carte>
      ) : (
        <div className="space-y-3">
          {demandesFiltrees.map((d) => (
            <Carte key={d.idDemandeAccreditation} survol className="p-5">
              <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-3">
                <div className="flex-1">
                  <div className="flex items-center gap-3 mb-1">
                    <span className="text-xs font-mono text-encre-claire">
                      #{d.idDemandeAccreditation}
                    </span>
                    <BadgeStatut statut={d.statutDemande} />
                    {d.sessionAccreditation?.libelleSession && (
                      <span className="text-xs text-encre-claire">
                        Session : {d.sessionAccreditation.libelleSession}
                      </span>
                    )}
                  </div>
                  <div className="font-semibold text-encre">
                    {d.libelleDemande ?? 'Demande sans libellé'}
                  </div>
                  {d.numeroAccreditation && (
                    <div className="text-sm text-burkina-vert font-medium mt-1">
                      Numéro d'arrêté : {d.numeroAccreditation}
                    </div>
                  )}
                  {d.motifComplements && (
                    <div className="text-sm text-amber-700 mt-1">
                      Compléments demandés : {d.motifComplements}
                    </div>
                  )}
                  {d.motifRejet && (
                    <div className="text-sm text-burkina-rouge mt-1">
                      Motif du rejet : {d.motifRejet}
                    </div>
                  )}
                </div>

                <div className="flex flex-col sm:flex-row gap-2 shrink-0">
                  {/* "En savoir plus" disponible pour tous les statuts */}
                  <Bouton
                    variante="ghost"
                    taille="sm"
                    onClick={() => setDossierDetail(d)}
                  >
                    En savoir plus
                  </Bouton>

                  {/* BROUILLON : modifier + supprimer */}
                  {d.statutDemande === 'BROUILLON' && (
                    <>
                      <Bouton
                        variante="info"
                        taille="sm"
                        icone={<IconeCrayon className="w-4 h-4" />}
                        onClick={() => modifierBrouillon(d.idDemandeAccreditation)}
                      >
                        Modifier
                      </Bouton>
                      <Bouton
                        variante="danger"
                        taille="sm"
                        icone={<IconePoubelle className="w-4 h-4" />}
                        onClick={() => supprimerBrouillon(d.idDemandeAccreditation)}
                      >
                        Supprimer
                      </Bouton>
                    </>
                  )}

                  {/* SOUMISE + paiement non encore fait → proposer de payer */}
                  {d.statutDemande === 'SOUMISE' && !d.paiementValide && (
                    <Link to={`/paiement/${d.idDemandeAccreditation}`}>
                      <Bouton
                        variante="primary"
                        taille="sm"
                        icone={<IconeCarte className="w-4 h-4" />}
                      >
                        Payer les frais
                      </Bouton>
                    </Link>
                  )}

                  {/* SOUMISE + paiement déjà validé → message d'attente */}
                  {d.statutDemande === 'SOUMISE' && d.paiementValide && (
                    <span className="text-xs text-emerald-700 font-medium flex items-center gap-1">
                      <IconeCheck className="w-4 h-4" />
                      Frais réglés · en attente d'instruction
                    </span>
                  )}

                  {/* REJETEE : recommencer (nouvelle demande) */}
                  {d.statutDemande === 'REJETEE' && (
                    <Link to="/depot">
                      <Bouton
                        variante="warning"
                        taille="sm"
                        icone={<IconeRefresh className="w-4 h-4" />}
                      >
                        Recommencer
                      </Bouton>
                    </Link>
                  )}

                  {/* ACCREDITEE : télécharger l'arrêté + renouveler */}
                  {d.numeroAccreditation && (
                    <Bouton
                      variante="secondary"
                      taille="sm"
                      icone={<IconeTelecharger className="w-4 h-4" />}
                      disabled={telechargementEnCours === d.numeroAccreditation}
                      onClick={() => telechargerArrete(d.numeroAccreditation!)}
                    >
                      {telechargementEnCours === d.numeroAccreditation
                        ? 'Téléchargement…'
                        : 'Arrêté PDF'}
                    </Bouton>
                  )}
                  {d.statutDemande === 'ACCREDITEE' && d.numeroAccreditation && (
                    <Link to={`/renouveler/${d.numeroAccreditation}`}>
                      <Bouton
                        variante="primary"
                        taille="sm"
                        icone={<IconeRefresh className="w-4 h-4" />}
                      >
                        Renouveler
                      </Bouton>
                    </Link>
                  )}
                </div>
              </div>
            </Carte>
          ))}
        </div>
      )}
    </div>
  );
}
