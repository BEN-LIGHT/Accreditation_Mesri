import { useCallback, useEffect, useState } from 'react';
import { apiClient } from '../api/client';
import { ENDPOINTS } from '../api/endpoints';
import { ouvrirFichier, telechargerFichier } from '../api/telechargement';
import type { AffectationDossier, Avis, Document, DemandeAccreditation } from '../types/api';
import { getUsername } from '../features/auth/keycloak';
import Carte from '../components/Carte';
import Bouton from '../components/Bouton';
import { BadgeStatut } from '../components/Badge';
import {
  IconeCheck,
  IconeAlerte,
  IconeDocument,
  IconeRecherche,
  IconeTelecharger,
} from '../components/Icone';

// Réponse de POST /commissaires-experts/affectations/{id}/evaluer : en plus
// de l'affectation, le backend expose les champs de décision de la demande
// (numéro d'arrêté, motif de rejet…) — même logique que /finaliser côté agent.
interface ReponseEvaluer {
  success: boolean;
  message: string;
  data: AffectationDossier;
  numeroAccreditation?: string;
  dateDecision?: string;
  dateValidite?: string;
  dateExpiration?: string;
  motifRejet?: string;
}

// -----------------------------------------------------------------------------
// Espace commissaire expert : liste des dossiers qui lui ont été affectés
// pour analyse approfondie, et formulaire de saisie de son avis.
// -----------------------------------------------------------------------------
export default function PageCommissaire() {
  const [affectations, setAffectations] = useState<AffectationDossier[]>([]);
  const [chargement, setChargement] = useState(true);
  const [erreur, setErreur] = useState<string | undefined>(undefined);
  const [affectationEnCours, setAffectationEnCours] = useState<AffectationDossier | null>(null);

  const charger = useCallback(() => {
    apiClient
      .get<any>(ENDPOINTS.commissaireMesAffectations)
      .then((r) => setAffectations(r.data.data))
      .catch((e) => setErreur(e.response?.data?.message ?? e.message))
      .finally(() => setChargement(false));
  }, []);

  useEffect(charger, [charger]);

  const enAttente = affectations.filter((a) => a.statutAffectation === 'EN_ATTENTE');
  const evaluees = affectations.filter((a) => a.statutAffectation === 'EVALUEE');

  if (chargement) {
    return <Carte className="p-8 text-center text-encre-claire">Chargement…</Carte>;
  }
  if (erreur) {
    return (
      <Carte className="p-4 border-burkina-rouge/30 bg-red-50 text-burkina-rouge text-sm">
        Erreur : {erreur}
      </Carte>
    );
  }

  return (
    <div className="space-y-6">
      <Carte className="p-6 bg-emerald-50 border-emerald-100">
        <div className="text-xs uppercase tracking-widest text-burkina-vert/80">
          DGRI · Espace Commissaire expert
        </div>
        <h1 className="text-3xl font-bold text-encre mt-1">Mes dossiers assignés</h1>
        <p className="text-encre-claire mt-1">
          Bienvenue <span className="font-semibold text-encre">{getUsername()}</span> ! Voici les
          dossiers qui vous ont été confiés pour une analyse approfondie.
        </p>
      </Carte>

      <div className="grid grid-cols-2 sm:grid-cols-3 gap-4">
        <StatCard titre="Total assignés" valeur={affectations.length}
                  icone={<IconeDocument className="w-6 h-6" />} couleur="text-encre" fond="bg-sable-100" />
        <StatCard titre="En attente d'analyse" valeur={enAttente.length}
                  icone={<IconeRecherche className="w-6 h-6" />} couleur="text-amber-700" fond="bg-amber-50" />
        <StatCard titre="Analysés" valeur={evaluees.length}
                  icone={<IconeCheck className="w-6 h-6" />} couleur="text-emerald-700" fond="bg-emerald-50" />
      </div>

      <Carte className="p-5">
        <h2 className="font-semibold text-encre mb-4">Dossiers en attente d'analyse</h2>
        {enAttente.length === 0 ? (
          <div className="text-sm text-encre-claire italic">
            Aucun dossier en attente d'analyse pour le moment.
          </div>
        ) : (
          <ul className="divide-y divide-sable-100">
            {enAttente.map((a) => (
              <li key={a.idAffectation} className="py-3 flex items-center justify-between gap-3">
                <div className="min-w-0">
                  <div className="font-medium text-encre truncate">
                    {a.demande.libelle ?? `Dossier #${a.demande.idDemande}`}
                  </div>
                  <div className="text-xs text-encre-claire mt-0.5 flex items-center gap-2">
                    <span>{a.demande.type ?? '—'}</span>
                    <BadgeStatut statut={a.demande.statut} />
                    {a.demande.session?.libelleSession && (
                      <span>Session : {a.demande.session.libelleSession}</span>
                    )}
                  </div>
                </div>
                <Bouton
                  variante="primary"
                  taille="sm"
                  className="shrink-0"
                  icone={<IconeCheck className="w-4 h-4" />}
                  onClick={() => setAffectationEnCours(a)}
                >
                  Soumettre mon analyse
                </Bouton>
              </li>
            ))}
          </ul>
        )}
      </Carte>

      <Carte className="p-5">
        <h2 className="font-semibold text-encre mb-4">Dossiers déjà analysés</h2>
        {evaluees.length === 0 ? (
          <div className="text-sm text-encre-claire italic">Aucun dossier analysé pour le moment.</div>
        ) : (
          <ul className="divide-y divide-sable-100">
            {evaluees.map((a) => (
              <li key={a.idAffectation} className="py-3">
                <div className="flex items-center justify-between gap-3">
                  <div className="min-w-0">
                    <div className="font-medium text-encre truncate">
                      {a.demande.libelle ?? `Dossier #${a.demande.idDemande}`}
                    </div>
                    <div className="text-xs text-encre-claire mt-0.5">
                      {a.demande.type ?? '—'}
                      {a.demande.session?.libelleSession && ` · Session : ${a.demande.session.libelleSession}`}
                    </div>
                  </div>
                  <span
                    className={[
                      'inline-flex items-center gap-1.5 px-2.5 py-1 rounded-full text-xs font-semibold border',
                      a.avis === 'FAVORABLE'
                        ? 'bg-emerald-50 text-emerald-700 border-emerald-200'
                        : 'bg-red-50 text-red-700 border-red-200',
                    ].join(' ')}
                  >
                    {a.avis === 'FAVORABLE' ? <IconeCheck className="w-3.5 h-3.5" /> : <IconeAlerte className="w-3.5 h-3.5" />}
                    {a.avis ?? '—'}
                  </span>
                </div>
                {a.commentaire && (
                  <p className="text-sm text-encre-claire mt-2 italic">« {a.commentaire} »</p>
                )}
              </li>
            ))}
          </ul>
        )}
      </Carte>

      {affectationEnCours && (
        <ModaleEvaluer
          affectation={affectationEnCours}
          onFermer={() => setAffectationEnCours(null)}
          onSuccess={() => {
            setAffectationEnCours(null);
            charger();
          }}
        />
      )}
    </div>
  );
}

function StatCard({
  titre,
  valeur,
  icone,
  couleur,
  fond,
}: {
  titre: string;
  valeur: number;
  icone: React.ReactNode;
  couleur: string;
  fond: string;
}) {
  return (
    <Carte className="p-5">
      <div className="flex items-center gap-3">
        <div className={`w-11 h-11 rounded-lg flex items-center justify-center ${fond} ${couleur}`}>
          {icone}
        </div>
        <div>
          <div className={`text-2xl font-bold ${couleur}`}>{valeur}</div>
          <div className="text-xs text-encre-claire">{titre}</div>
        </div>
      </div>
    </Carte>
  );
}

// Bloc d'information encadré (section du dossier) affiché dans la modale
// d'évaluation. Reproduit visuellement les "Section" de la page agent.
function BlocInfo({ titre, children }: { titre: string; children: React.ReactNode }) {
  return (
    <div className="rounded-lg border border-sable-100 p-3">
      <div className="text-xs font-semibold uppercase tracking-wide text-encre-claire mb-2">
        {titre}
      </div>
      {children}
    </div>
  );
}

// Grille clé/valeur : masque les lignes vides pour rester compact.
function GrilleInfo({ lignes }: { lignes: Array<[string, string | undefined]> }) {
  const remplies = lignes.filter(([, v]) => v != null && v !== '');
  if (remplies.length === 0) {
    return <VideInfo>Aucune donnée renseignée.</VideInfo>;
  }
  return (
    <div className="grid grid-cols-1 sm:grid-cols-2 gap-x-4 gap-y-2">
      {remplies.map(([cle, val]) => (
        <div key={cle} className="min-w-0">
          <div className="text-xs text-encre-claire">{cle}</div>
          <div className="text-sm text-encre truncate">{val}</div>
        </div>
      ))}
    </div>
  );
}

function VideInfo({ children }: { children: React.ReactNode }) {
  return <div className="text-sm text-encre-claire italic">{children}</div>;
}

// -----------------------------------------------------------------------------
// Modale de soumission de l'analyse approfondie (avis + commentaire).
// -----------------------------------------------------------------------------
function ModaleEvaluer({
  affectation,
  onFermer,
  onSuccess,
}: {
  affectation: AffectationDossier;
  onFermer: () => void;
  onSuccess: () => void;
}) {
  // Étapes : formulaire (choix avis + commentaire) → confirmation (aperçu de
  // la notification promoteur) → succès (numéro d'arrêté / motif de rejet).
  // Même déroulé que côté agent (ModaleRejet / ModaleConfirmerValidation /
  // ModaleArreteGenere dans PageInstructionDetail.tsx).
  const [etape, setEtape] = useState<'formulaire' | 'confirmation' | 'succes'>('formulaire');
  const [avis, setAvis] = useState<Avis>('FAVORABLE');
  const [commentaire, setCommentaire] = useState('');
  const [erreur, setErreur] = useState<string | null>(null);
  const [encours, setEnCours] = useState(false);
  const [documents, setDocuments] = useState<Document[]>([]);
  const [erreurDocument, setErreurDocument] = useState<string | null>(null);
  const [resultat, setResultat] = useState<ReponseEvaluer | null>(null);
  // Dossier complet : mêmes données que ce que voit l'agent instructeur
  // (promoteur, établissement, métadonnées). Chargé via le même endpoint
  // GET /demande-accreditations/{id} que PageInstructionDetail.
  const [demande, setDemande] = useState<DemandeAccreditation | null>(null);

  const nomDossier = affectation.demande.libelle ?? `#${affectation.demande.idDemande}`;

  useEffect(() => {
    apiClient
      .get<Document[]>(ENDPOINTS.documentsParDemande(affectation.demande.idDemande))
      .then((r) => setDocuments(r.data))
      .catch(() => setDocuments([]));
    apiClient
      .get<DemandeAccreditation>(`${ENDPOINTS.demandes}/${affectation.demande.idDemande}`)
      .then((r) => setDemande(r.data))
      .catch(() => setDemande(null));
  }, [affectation.demande.idDemande]);

  async function ouvrirDocument(idDocument: number) {
    setErreurDocument(null);
    try {
      await ouvrirFichier(ENDPOINTS.documentContenu(idDocument));
    } catch {
      setErreurDocument("Impossible d'ouvrir le document. Veuillez réessayer.");
    }
  }

  function passerAConfirmation() {
    if (avis === 'DEFAVORABLE' && !commentaire.trim()) {
      setErreur('Le motif de rejet est obligatoire.');
      return;
    }
    setErreur(null);
    setEtape('confirmation');
  }

  async function confirmer() {
    setEnCours(true);
    setErreur(null);
    try {
      const r = await apiClient.post<ReponseEvaluer>(
        ENDPOINTS.commissaireEvaluer(affectation.idAffectation),
        { avis, commentaire: commentaire.trim() || undefined },
      );
      setResultat(r.data);
      setEtape('succes');
    } catch (e: any) {
      setErreur(e.response?.data?.message ?? e.message ?? 'Envoi impossible');
    } finally {
      setEnCours(false);
    }
  }

  async function telechargerArrete() {
    if (!resultat?.numeroAccreditation) return;
    try {
      await telechargerFichier(
        ENDPOINTS.arretePdf(resultat.numeroAccreditation),
        `arrete-${resultat.numeroAccreditation}.pdf`,
      );
    } catch {
      setErreur("Impossible de télécharger l'arrêté. Veuillez réessayer.");
    }
  }

  if (etape === 'succes' && resultat) {
    const favorable = avis === 'FAVORABLE';
    return (
      <div
        role="dialog"
        aria-modal="true"
        className="fixed inset-0 z-50 flex items-center justify-center bg-encre/60 p-4 animate-fade-in"
      >
        <Carte className="max-w-lg w-full p-8 bg-white">
          <div className="flex items-start gap-4 mb-6">
            <div
              className={[
                'w-14 h-14 rounded-full flex items-center justify-center shrink-0',
                favorable ? 'bg-burkina-vert/10' : 'bg-red-50',
              ].join(' ')}
            >
              {favorable ? (
                <IconeCheck className="w-9 h-9 text-burkina-vert" />
              ) : (
                <IconeAlerte className="w-9 h-9 text-burkina-rouge" />
              )}
            </div>
            <div>
              <h2 className="text-xl font-bold text-encre">
                {favorable ? '🎉 Dossier validé' : 'Dossier rejeté'}
              </h2>
              <p className="text-sm text-encre-claire mt-1">
                {favorable
                  ? "Avis favorable transmis. Le dossier passe en cours d'accréditation."
                  : "Avis défavorable transmis. Le dossier est marqué rejeté."}
              </p>
            </div>
          </div>

          {favorable && resultat.numeroAccreditation && (
            <div className="rounded-lg bg-sable-50 border border-sable-200 px-4 py-3 mb-5">
              <div className="text-xs text-encre-claire uppercase tracking-wider mb-1">
                Numéro d'arrêté
              </div>
              <div className="font-mono text-lg font-bold text-burkina-vert mb-3">
                {resultat.numeroAccreditation}
              </div>
              <Bouton
                variante="secondary"
                taille="sm"
                icone={<IconeTelecharger className="w-4 h-4" />}
                onClick={telechargerArrete}
              >
                Télécharger l'arrêté (PDF)
              </Bouton>
            </div>
          )}

          {!favorable && resultat.motifRejet && (
            <div className="rounded-lg bg-red-50 border border-red-200 px-4 py-3 mb-5">
              <div className="text-xs text-burkina-rouge uppercase tracking-wider mb-1">
                Motif du rejet
              </div>
              <p className="text-sm text-encre">{resultat.motifRejet}</p>
            </div>
          )}

          {erreur && <p className="text-sm text-burkina-rouge mb-4">{erreur}</p>}

          <div className="rounded-lg border border-sable-200 bg-white p-3 flex items-center gap-3">
            <span className="w-6 h-6 rounded-full bg-burkina-vert text-white text-xs font-bold flex items-center justify-center shrink-0">
              ✓
            </span>
            <div className="flex-1 text-sm text-encre">
              Le promoteur a été notifié automatiquement (email + tableau de bord).
            </div>
          </div>

          <div className="mt-6 text-right">
            <Bouton variante="primary" onClick={onSuccess}>
              Terminer
            </Bouton>
          </div>
        </Carte>
      </div>
    );
  }

  if (etape === 'confirmation') {
    const favorable = avis === 'FAVORABLE';
    return (
      <div
        role="dialog"
        aria-modal="true"
        className="fixed inset-0 z-50 flex items-center justify-center bg-encre/60 p-4 animate-fade-in"
      >
        <Carte className="max-w-lg w-full p-6 bg-white">
          <h2 className="text-xl font-bold text-encre mb-2">
            {favorable ? '✅ Confirmer la validation' : '❌ Confirmer le rejet'}
          </h2>
          <p className="text-sm text-encre-claire mb-4">
            Dossier : <strong>{nomDossier}</strong>. Cette décision est transmise immédiatement au
            promoteur, sans retour possible.
          </p>

          <div
            className={[
              'rounded-lg border p-4',
              favorable ? 'border-emerald-200 bg-emerald-50' : 'border-red-200 bg-red-50',
            ].join(' ')}
          >
            <div className="text-xs font-semibold uppercase tracking-wide mb-1.5 text-encre-claire">
              📬 Aperçu — notification envoyée au promoteur
            </div>
            <p className="text-sm text-encre">
              {favorable
                ? '« Votre demande d\'accréditation a reçu un avis favorable de la commission d\'évaluation. Le dossier est désormais en cours d\'accréditation. »'
                : `« Votre demande d'accréditation n'a pas été retenue. Motif de la décision : ${commentaire.trim()} »`}
            </p>
          </div>

          {erreur && (
            <div className="mt-3 text-sm text-burkina-rouge bg-red-50 border border-red-200 rounded p-2">
              ❌ {erreur}
            </div>
          )}

          <div className="flex justify-end gap-2 mt-5">
            <Bouton variante="ghost" onClick={() => setEtape('formulaire')} disabled={encours}>
              ← Retour
            </Bouton>
            <Bouton variante="ghost" onClick={onFermer} disabled={encours}>
              Annuler
            </Bouton>
            <Bouton
              variante={favorable ? 'primary' : 'danger'}
              onClick={confirmer}
              disabled={encours}
            >
              {encours ? 'Envoi…' : favorable ? 'Confirmer la validation' : 'Confirmer le rejet'}
            </Bouton>
          </div>
        </Carte>
      </div>
    );
  }

  return (
    <div
      role="dialog"
      aria-modal="true"
      className="fixed inset-0 z-50 flex items-center justify-center bg-encre/60 p-4 animate-fade-in"
    >
      <Carte className="max-w-2xl w-full p-6 bg-white max-h-[90vh] overflow-y-auto">
        <h2 className="text-xl font-bold text-encre mb-1">Analyse approfondie</h2>
        <p className="text-sm text-encre-claire mb-4">
          Dossier : <strong>{nomDossier}</strong>
          {demande && <BadgeStatut statut={demande.statutDemande} />}
        </p>

        {/* Dossier complet : exactement les mêmes informations que celles
            consultées par l'agent instructeur (promoteur, établissement,
            métadonnées du dossier). */}
        {demande && (
          <div className="space-y-4 mb-4">
            <BlocInfo titre="Promoteur">
              {demande.promoteur ? (
                <GrilleInfo
                  lignes={[
                    ['Nom', demande.promoteur.nomPromoteur],
                    ['Prénom', demande.promoteur.prenomPromoteur],
                    ['Grade', demande.promoteur.gradePromoteur],
                    ['Email', demande.promoteur.email],
                    ['Téléphone', demande.promoteur.telephone],
                    ['Adresse', demande.promoteur.adresse],
                  ]}
                />
              ) : (
                <VideInfo>Aucune information promoteur.</VideInfo>
              )}
            </BlocInfo>

            <BlocInfo titre="Établissement">
              {demande.etablissement ? (
                <GrilleInfo
                  lignes={[
                    ['Nom', demande.etablissement.nomEtablissement],
                    ['Sigle', demande.etablissement.sigle],
                    ['Région', demande.etablissement.region],
                    ['Province', demande.etablissement.province],
                    ['Commune', demande.etablissement.commune],
                    ['Email', demande.etablissement.emailEtablissement],
                    ['Site web', demande.etablissement.siteWeb],
                  ]}
                />
              ) : (
                <VideInfo>Aucune information établissement.</VideInfo>
              )}
            </BlocInfo>

            <BlocInfo titre="Dossier">
              <GrilleInfo
                lignes={[
                  ['Type de demande', demande.typeDemande?.libelleTypeDemande],
                  ['Date de soumission', demande.dateSoumissionString],
                  ['Statut', demande.statutDemande],
                  ['Session', demande.sessionAccreditation?.libelleSession],
                ]}
              />
            </BlocInfo>
          </div>
        )}

        <div className="mb-4">
          <span className="block text-sm font-medium text-encre mb-1">
            Pièces jointes ({documents.length})
          </span>
          {documents.length === 0 ? (
            <div className="text-sm text-encre-claire italic">Aucune pièce déposée sur ce dossier.</div>
          ) : (
            <ul className="divide-y divide-sable-100 border border-sable-100 rounded-lg">
              {documents.map((doc) => (
                <li key={doc.idDocument} className="py-2 px-3 flex items-center justify-between gap-3">
                  <div className="min-w-0 flex items-center gap-2">
                    <IconeDocument className="w-4 h-4 text-burkina-vert shrink-0" />
                    <span className="text-sm text-encre truncate">{doc.nomDocument}</span>
                  </div>
                  <Bouton variante="secondary" taille="sm" onClick={() => ouvrirDocument(doc.idDocument)}>
                    👁 Prévisualiser
                  </Bouton>
                </li>
              ))}
            </ul>
          )}
          {erreurDocument && (
            <div className="mt-2 text-sm text-burkina-rouge">{erreurDocument}</div>
          )}
        </div>

        <div className="space-y-3">
          <label className="block">
            <span className="block text-sm font-medium text-encre mb-1">Avis *</span>
            <div className="flex gap-3">
              <button
                type="button"
                onClick={() => setAvis('FAVORABLE')}
                className={[
                  'flex-1 p-3 rounded-lg border-2 text-sm font-medium transition-all',
                  avis === 'FAVORABLE'
                    ? 'border-burkina-vert bg-emerald-50 text-burkina-vert'
                    : 'border-sable-200 text-encre-claire hover:border-sable-300',
                ].join(' ')}
              >
                ✅ Favorable
              </button>
              <button
                type="button"
                onClick={() => setAvis('DEFAVORABLE')}
                className={[
                  'flex-1 p-3 rounded-lg border-2 text-sm font-medium transition-all',
                  avis === 'DEFAVORABLE'
                    ? 'border-burkina-rouge bg-red-50 text-burkina-rouge'
                    : 'border-sable-200 text-encre-claire hover:border-sable-300',
                ].join(' ')}
              >
                ❌ Défavorable
              </button>
            </div>
          </label>

          <label className="block">
            <span className="block text-sm font-medium text-encre mb-1">
              Commentaire d'analyse {avis === 'DEFAVORABLE' ? '*' : '(optionnel)'}
            </span>
            <textarea
              autoFocus
              value={commentaire}
              onChange={(e) => setCommentaire(e.target.value)}
              rows={5}
              placeholder={
                avis === 'DEFAVORABLE'
                  ? 'Motif du rejet, détaillé — sera transmis au promoteur (obligatoire).'
                  : "Détaillez votre analyse du dossier (pièces examinées, points forts, réserves…)"
              }
              className="w-full px-3 py-2 rounded-lg border border-sable-300 focus:border-burkina-vert focus:ring-2 focus:ring-burkina-vert/20"
            />
          </label>
        </div>

        {erreur && (
          <div className="mt-3 text-sm text-burkina-rouge bg-red-50 border border-red-200 rounded p-2">
            ❌ {erreur}
          </div>
        )}

        <div className="flex justify-end gap-2 mt-5">
          <Bouton variante="ghost" onClick={onFermer} disabled={encours}>
            Annuler
          </Bouton>
          <Bouton
            variante={avis === 'FAVORABLE' ? 'primary' : 'danger'}
            onClick={passerAConfirmation}
            disabled={encours}
          >
            {avis === 'FAVORABLE' ? '✅ Valider le dossier' : '❌ Rejeter le dossier'}
          </Bouton>
        </div>
      </Carte>
    </div>
  );
}
