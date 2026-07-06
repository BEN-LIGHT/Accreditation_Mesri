import { useEffect, useRef, useState } from 'react';
import { Link, useNavigate, useParams } from 'react-router-dom';
import { apiClient } from '../api/client';
import { ENDPOINTS } from '../api/endpoints';
import { telechargerFichier, ouvrirFichier } from '../api/telechargement';
import type { DemandeAccreditation, Document, DemandeResume, HistoriqueStatut, HistoriquePaiement } from '../types/api';
import Carte from '../components/Carte';
import Bouton from '../components/Bouton';
import { BadgeStatut } from '../components/Badge';
import {
  IconeCheck,
  IconeAlerte,
  IconeDocument,
  IconeTelecharger,
  IconeFleche,
} from '../components/Icone';

// -----------------------------------------------------------------------------
// Page détail dossier côté Agent DGRI.
//
// Affiche l'ensemble des informations soumises par le promoteur :
//   - Identité du promoteur
//   - Fiche de l'établissement
//   - Type de demande + statut + dates
//   - Liste des documents avec ouverture inline
//
// En bas : deux boutons principaux
//   - ✅ Valider  → transition EN_INSTRUCTION → EN_EVALUATION + modale Export
//   - ❌ Rejeter → modale à 2 sous-options (complément avec motif / rejet total)
// -----------------------------------------------------------------------------
export default function PageInstructionDetail() {
  const { idDemande } = useParams<{ idDemande: string }>();
  const navigate = useNavigate();
  const id = idDemande ? Number(idDemande) : NaN;

  const [demande, setDemande] = useState<DemandeAccreditation | null>(null);
  const [documents, setDocuments] = useState<Document[]>([]);
  const [historiqueStatut, setHistoriqueStatut] = useState<HistoriqueStatut[]>([]);
  const [historiquePaiement, setHistoriquePaiement] = useState<HistoriquePaiement[]>([]);
  const [autresDossiers, setAutresDossiers] = useState<DemandeResume[]>([]);
  const [chargement, setChargement] = useState(true);
  const [erreur, setErreur] = useState<string | null>(null);
  const [documentEnCours, setDocumentEnCours] = useState<number | null>(null);

  const [modale, setModale] = useState<'valide' | 'rejet' | 'accredite' | 'confirmer-validation' | 'confirmer-instruction' | null>(null);
  const [uploadEnCours, setUploadEnCours] = useState(false);
  const [accreditationEnCours, setAccreditationEnCours] = useState(false);
  const [notificationEnCours, setNotificationEnCours] = useState(false);
  // Erreur de téléchargement/ouverture : volontairement séparée de `erreur`,
  // car `erreur` déclenche un rendu plein écran (return anticipé plus bas).
  // Ici on veut juste un bandeau non bloquant au-dessus du dossier.
  const [erreurTelechargement, setErreurTelechargement] = useState<string | null>(null);
  // RG-04 : message affiché quand l'instruction est bloquée faute de paiement
  // des frais d'analyse. Non bloquant : le dossier reste consultable.
  const [attentePaiement, setAttentePaiement] = useState<string | null>(null);

  // Ouvre un document soumis dans un nouvel onglet (via apiClient → token).
  async function ouvrirDocument(idDocument: number) {
    setErreurTelechargement(null);
    try {
      await ouvrirFichier(ENDPOINTS.documentContenu(idDocument));
    } catch {
      setErreurTelechargement("Impossible d'ouvrir le document. Veuillez réessayer.");
    }
  }

  // Ouvre le fichier de résultats de la commission dans un nouvel onglet.
  async function ouvrirResultats() {
    setErreurTelechargement(null);
    try {
      await ouvrirFichier(ENDPOINTS.resultatsFichier(id));
    } catch {
      setErreurTelechargement('Impossible d\'ouvrir le fichier des résultats. Veuillez réessayer.');
    }
  }

  // Télécharge l'arrêté PDF (via apiClient → token).
  async function telechargerArrete(numero: string) {
    setErreurTelechargement(null);
    try {
      await telechargerFichier(ENDPOINTS.arretePdf(numero), `arrete-${numero}.pdf`);
    } catch {
      setErreurTelechargement("Impossible de télécharger l'arrêté. Veuillez réessayer.");
    }
  }

  function recharger() {
    if (Number.isNaN(id)) {
      setErreur('Identifiant de dossier invalide.');
      setChargement(false);
      return;
    }
    setChargement(true);
    Promise.all([
      apiClient.get<DemandeAccreditation>(`${ENDPOINTS.demandes}/${id}`),
      apiClient.get<Document[]>(ENDPOINTS.documentsParDemande(id)),
    ])
      .then(([d, docs]) => {
        setDemande(d.data);
        setDocuments(docs.data);
      })
      .catch((e) => setErreur(e.response?.data?.message ?? e.message))
      .finally(() => setChargement(false));

    // Historique statut/paiement : best-effort, ne bloque jamais l'affichage
    // du dossier (utile même si l'un des deux appels échoue).
    apiClient
      .get<HistoriqueStatut[]>(ENDPOINTS.workflowDemande(id, 'historique'))
      .then((r) => setHistoriqueStatut(r.data))
      .catch(() => setHistoriqueStatut([]));
    apiClient
      .get<HistoriquePaiement[]>(ENDPOINTS.paiementHistorique(id))
      .then((r) => setHistoriquePaiement(r.data))
      .catch(() => setHistoriquePaiement([]));
    // Portefeuille promoteur : autres dossiers du même promoteur (utile pour
    // un renouvellement ou pour retrouver l'historique de ce promoteur).
    apiClient
      .get<DemandeResume[]>(ENDPOINTS.demandeAutresDossiersPromoteur(id))
      .then((r) => setAutresDossiers(r.data))
      .catch(() => setAutresDossiers([]));
  }

  useEffect(recharger, [id]);

  /** Valide une pièce justificative (agent instructeur). */
  async function validerDocument(idDocument: number) {
    setDocumentEnCours(idDocument);
    try {
      await apiClient.post(ENDPOINTS.documentValider(idDocument), null, {
        params: { commentaire: '' },
      });
      recharger();
    } catch (e: any) {
      setErreurTelechargement(e.response?.data?.message ?? e.message ?? 'Validation impossible.');
    } finally {
      setDocumentEnCours(null);
    }
  }

  /** Rejette une pièce justificative avec un motif obligatoire. */
  async function rejeterDocument(idDocument: number) {
    const motif = prompt('Motif du rejet de cette pièce :');
    if (!motif || !motif.trim()) return;
    setDocumentEnCours(idDocument);
    try {
      await apiClient.post(ENDPOINTS.documentRejeter(idDocument), null, {
        params: { motif: motif.trim() },
      });
      recharger();
    } catch (e: any) {
      setErreurTelechargement(e.response?.data?.message ?? e.message ?? 'Rejet impossible.');
    } finally {
      setDocumentEnCours(null);
    }
  }

  // Affiche une modale de confirmation avant de prendre en instruction
  // (statut SOUMISE). L'agent voit la notification qui sera envoyée au
  // promoteur avant de valider — traçabilité des statuts (point 5).
  useEffect(() => {
    if (demande && demande.statutDemande === 'SOUMISE') {
      setModale('confirmer-instruction');
    }
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [demande?.idDemandeAccreditation]);

  async function confirmerInstruction() {
    setModale(null);
    try {
      await apiClient.post(ENDPOINTS.workflowDemande(id, 'prendre-en-instruction'));
      setAttentePaiement(null);
      recharger();
    } catch (e: any) {
      if (e.response?.status === 402) {
        setAttentePaiement(
          e.response?.data?.message ??
            "En attente du paiement des frais d'analyse par le promoteur.",
        );
      } else {
        setErreur(e.response?.data?.message ?? e.message);
      }
    }
  }

  async function valider() {
    try {
      await apiClient.post(ENDPOINTS.workflowDemande(id, 'transmettre-commission'));
      setModale('valide');
      recharger();
    } catch (e: any) {
      setErreur(e.response?.data?.message ?? e.message ?? 'Validation impossible');
    }
  }

  async function demanderComplements(motif: string) {
    try {
      await apiClient.post(
        `${ENDPOINTS.workflowDemande(id, 'demander-complements')}?motif=${encodeURIComponent(motif)}`,
        { motif },
      );
      setModale(null);
      navigate('/instruction');
    } catch (e: any) {
      setErreur(e.response?.data?.message ?? e.message ?? 'Action impossible');
    }
  }

  /**
   * Upload du fichier de délibération de la commission.
   * Côté UI : tout type de fichier accepté (le bouton "Uploader" déclenche
   * un input file caché). Côté backend : stocké dans uploadDir/resultats/.
   * Une fois uploadé, le statut passe de EN_EVALUATION à RESULTATS_UPLOADES.
   */
  async function uploaderFichierResultats(fichier: File) {
    setUploadEnCours(true);
    setErreur(null);
    try {
      const fd = new FormData();
      fd.append('fichier', fichier);
      await apiClient.post(
        `${ENDPOINTS.resultatsUploadFichier(id)}?avis=FAVORABLE`,
        fd,
        { headers: { 'Content-Type': 'multipart/form-data' } },
      );
      recharger();
    } catch (e: any) {
      setErreur(
        e.response?.data?.message ?? e.message ?? 'Upload des résultats impossible',
      );
    } finally {
      setUploadEnCours(false);
    }
  }

  /**
   * Génère l'arrêté en ligne : transition RESULTATS_UPLOADES → ACCREDITEE.
   * Le backend génère le PDF enrichi (numéro, infos, QR code, attestation).
   * On télécharge le PDF immédiatement puis on ouvre la modale de notification.
   */
  async function genererArrete() {
    setAccreditationEnCours(true);
    setErreurTelechargement(null);
    setErreur(null);
    try {
      const rep = await apiClient.post(
        `${ENDPOINTS.workflowDemande(id, 'finaliser')}?favorable=true`,
      );
      const numero: string = rep.data?.numeroAccreditation;
      recharger();
      // Téléchargement automatique du PDF dès que le numéro est disponible.
      if (numero) {
        try {
          await telechargerFichier(ENDPOINTS.arretePdf(numero), `arrete-${numero}.pdf`);
        } catch {
          setErreurTelechargement("L'arrêté a été généré mais le téléchargement a échoué. Réessayez via le bouton ci-dessous.");
        }
      }
      setModale('accredite');
    } catch (e: any) {
      setErreur(
        e.response?.data?.message ?? e.message ?? 'Génération de l\'arrêté impossible',
      );
    } finally {
      setAccreditationEnCours(false);
    }
  }

  /** Envoie la notification officielle au promoteur (dashboard + email). */
  async function notifierPromoteur() {
    setNotificationEnCours(true);
    setErreurTelechargement(null);
    try {
      await apiClient.post(ENDPOINTS.workflowNotifierPromoteur(id));
    } catch (e: any) {
      setErreurTelechargement(
        e.response?.data?.message ?? e.message ?? 'Notification impossible. Veuillez réessayer.',
      );
    } finally {
      setNotificationEnCours(false);
    }
  }

  async function rejeterTotal(motif: string) {
    try {
      // Le rejet total exige le passage par EN_EVALUATION + RESULTATS_UPLOADES
      // dans la state machine actuelle. On envoie d'abord à la commission,
      // puis on upload un avis DEFAVORABLE, puis on finalise. C'est la
      // séquence supportée par le workflow existant.
      await apiClient.post(ENDPOINTS.workflowDemande(id, 'transmettre-commission'));
      await apiClient.post(
        `${ENDPOINTS.workflowDemande(id, 'uploader-resultats')}?avis=DEFAVORABLE`,
      );
      await apiClient.post(
        `${ENDPOINTS.workflowDemande(id, 'finaliser')}?favorable=false&motif=${encodeURIComponent(motif)}`,
      );
      setModale(null);
      navigate('/instruction');
    } catch (e: any) {
      setErreur(e.response?.data?.message ?? e.message ?? 'Rejet impossible');
    }
  }

  if (chargement) {
    return <Carte className="p-8 text-center text-encre-claire">Chargement du dossier…</Carte>;
  }
  if (erreur) {
    return (
      <Carte className="p-6 border-burkina-rouge/30 bg-red-50 text-burkina-rouge text-sm">
        ❌ {erreur}
      </Carte>
    );
  }
  if (!demande) {
    return <Carte className="p-8 text-center">Dossier introuvable.</Carte>;
  }

  return (
    <div className="space-y-6">
      {/* Bandeau d'erreur non bloquant (téléchargement / ouverture de fichier). */}
      {erreurTelechargement && (
        <Carte className="p-4 border-burkina-rouge/30 bg-red-50 text-burkina-rouge text-sm">
          {erreurTelechargement}
        </Carte>
      )}

      {/* RG-04 : instruction en attente du paiement des frais d'analyse. */}
      {attentePaiement && (
        <Carte className="p-4 border-amber-300 bg-amber-50 text-amber-800 text-sm flex items-start gap-2">
          <IconeAlerte className="w-5 h-5 shrink-0 mt-0.5" />
          <span>{attentePaiement}</span>
        </Carte>
      )}

      {/* En-tête */}
      <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-3">
        <div>
          <Link to="/instruction" className="text-sm text-burkina-vert hover:underline inline-flex items-center gap-1">
            <IconeFleche className="w-4 h-4 rotate-180" />
            Retour à la liste
          </Link>
          <h1 className="text-3xl font-bold text-encre mt-2">
            Instruction du dossier #{demande.idDemandeAccreditation}
          </h1>
          <div className="flex items-center gap-3 mt-2">
            <BadgeStatut statut={demande.statutDemande} />
            <span className="text-sm text-encre-claire">
              {demande.libelleDemande ?? 'Sans libellé'}
            </span>
          </div>
        </div>
      </div>

      {/* Section Promoteur */}
      <Section titre="Promoteur">
        {demande.promoteur ? (
          <Grille2>
            <Champ libelle="Nom" valeur={demande.promoteur.nomPromoteur} />
            <Champ libelle="Prénom" valeur={demande.promoteur.prenomPromoteur} />
            <Champ libelle="Grade" valeur={demande.promoteur.gradePromoteur} />
            <Champ libelle="Email" valeur={demande.promoteur.email} />
            <Champ libelle="Téléphone" valeur={demande.promoteur.telephone} />
            <Champ libelle="Adresse" valeur={demande.promoteur.adresse} />
          </Grille2>
        ) : (
          <Vide>Aucune information promoteur.</Vide>
        )}
      </Section>

      {/* Portefeuille promoteur : autres dossiers déposés par ce même promoteur. */}
      {autresDossiers.length > 0 && (
        <Section titre={`Autres dossiers de ce promoteur (${autresDossiers.length})`}>
          <ul className="divide-y divide-sable-100">
            {autresDossiers.map((d) => (
              <li key={d.idDemande} className="py-2.5 flex items-center justify-between gap-3 flex-wrap">
                <div className="min-w-0">
                  <span className="text-xs font-mono text-encre-claire mr-2">#{d.idDemande}</span>
                  <span className="font-medium text-encre">{d.libelle ?? 'Sans libellé'}</span>
                  {d.session?.libelleSession && (
                    <span className="text-xs text-encre-claire ml-2">
                      Session : {d.session.libelleSession}
                    </span>
                  )}
                </div>
                <div className="flex items-center gap-3 shrink-0">
                  <BadgeStatut statut={d.statut} />
                  <Link
                    to={`/instruction/${d.idDemande}`}
                    className="text-sm text-burkina-vert hover:underline inline-flex items-center gap-1"
                  >
                    Voir <IconeFleche className="w-3.5 h-3.5" />
                  </Link>
                </div>
              </li>
            ))}
          </ul>
        </Section>
      )}

      {/* Section Établissement */}
      <Section titre="Établissement">
        {demande.etablissement ? (
          <Grille2>
            <Champ libelle="Nom" valeur={demande.etablissement.nomEtablissement} />
            <Champ libelle="Sigle" valeur={demande.etablissement.sigle} />
            <Champ libelle="Région" valeur={demande.etablissement.region} />
            <Champ libelle="Province" valeur={demande.etablissement.province} />
            <Champ libelle="Commune" valeur={demande.etablissement.commune} />
            <Champ libelle="Email" valeur={demande.etablissement.emailEtablissement} />
            <Champ libelle="Site web" valeur={demande.etablissement.siteWeb} />
          </Grille2>
        ) : (
          <Vide>Aucune information établissement.</Vide>
        )}
      </Section>

      {/* Section Dossier */}
      <Section titre="Dossier">
        <Grille2>
          <Champ libelle="Type de demande" valeur={demande.typeDemande?.libelleTypeDemande} />
          <Champ libelle="Date de soumission" valeur={demande.dateSoumissionString} />
          <Champ libelle="Statut" valeur={demande.statutDemande} />
          <Champ libelle="Avis commission" valeur={demande.avis} />
        </Grille2>
      </Section>

      {/* Section Documents */}
      <Section titre={`Documents soumis (${documents.length})`}>
        {documents.length === 0 ? (
          <Vide>Aucun document n'a été déposé sur ce dossier.</Vide>
        ) : (
          <ul className="divide-y divide-sable-100">
            {documents.map((doc) => (
              <li key={doc.idDocument} className="py-3 flex items-center justify-between gap-3 flex-wrap">
                <div className="flex items-center gap-3 min-w-0">
                  <IconeDocument className="w-5 h-5 text-burkina-vert shrink-0" />
                  <div className="min-w-0">
                    <div className="font-medium text-encre truncate">{doc.nomDocument}</div>
                    {doc.typeDocument && (
                      <div className="text-xs text-encre-claire truncate">
                        {doc.typeDocument.libelleTypeDocument}
                      </div>
                    )}
                    {doc.commentaireValidation && (
                      <div className="text-xs text-encre-claire italic mt-0.5">
                        « {doc.commentaireValidation} »
                      </div>
                    )}
                  </div>
                </div>
                <div className="flex items-center gap-2 shrink-0">
                  <BadgeValidationDocument statut={doc.statutValidation} />
                  <Bouton
                    variante="secondary"
                    taille="sm"
                    onClick={() => ouvrirDocument(doc.idDocument)}
                  >
                    👁 Ouvrir
                  </Bouton>
                  <Bouton
                    variante="primary"
                    taille="sm"
                    disabled={documentEnCours === doc.idDocument || doc.statutValidation === 'VALIDEE'}
                    onClick={() => validerDocument(doc.idDocument)}
                  >
                    ✅ Valider
                  </Bouton>
                  <Bouton
                    variante="danger"
                    taille="sm"
                    disabled={documentEnCours === doc.idDocument || doc.statutValidation === 'REJETEE'}
                    onClick={() => rejeterDocument(doc.idDocument)}
                  >
                    ❌ Rejeter
                  </Bouton>
                </div>
              </li>
            ))}
          </ul>
        )}
      </Section>

      {/* Section Historique : statuts + paiement, fusionnés par date. */}
      <Section titre="Historique du dossier">
        <HistoriqueDossier statuts={historiqueStatut} paiements={historiquePaiement} />
      </Section>

      {/* Actions Valider / Rejeter — visibles tant qu'on est en instruction */}
      {demande.statutDemande === 'EN_INSTRUCTION' && (
        <Carte className="p-6 bg-emerald-50/30 border-emerald-200">
          <h3 className="font-semibold text-encre mb-3">Décision d'instruction</h3>
          <p className="text-sm text-encre-claire mb-4">
            Après avoir vérifié toutes les pièces ci-dessus, validez le dossier pour le transmettre
            à la commission d'experts, ou rejetez-le si des éléments sont incorrects.
          </p>
          <div className="flex flex-wrap gap-3">
            <Bouton
              variante="primary"
              taille="lg"
              onClick={() => setModale('confirmer-validation')}
              icone={<IconeCheck className="w-5 h-5" />}
            >
              ✅ Valider le dossier
            </Bouton>
            <Bouton
              variante="danger"
              taille="lg"
              onClick={() => setModale('rejet')}
              icone={<IconeAlerte className="w-5 h-5" />}
            >
              ❌ Rejeter
            </Bouton>
          </div>
        </Carte>
      )}

      {/* Étape suivante : upload des résultats de la commission. */}
      {demande.statutDemande === 'EN_EVALUATION' && (
        <ZoneUploadResultats
          enCours={uploadEnCours}
          onFichier={uploaderFichierResultats}
          onNotifier={notifierPromoteur}
        />
      )}

      {/* Une fois les résultats uploadés : générer l'arrêté en ligne. */}
      {demande.statutDemande === 'RESULTATS_UPLOADES' && (
        <Carte className="p-6 bg-burkina-vert/5 border-burkina-vert/30">
          <h3 className="font-semibold text-encre mb-2">Générer l'arrêté officiel</h3>
          <p className="text-sm text-encre-claire mb-3">
            Le procès-verbal de la commission a bien été déposé.&nbsp;
            <button
              type="button"
              onClick={ouvrirResultats}
              className="text-burkina-vert font-medium hover:underline"
            >
              👁 Consulter le fichier déposé
            </button>
          </p>
          <p className="text-sm text-encre-claire mb-4">
            Cliquez sur <strong>« Générer l'arrêté en ligne »</strong> pour produire
            l'arrêté PDF officiel (numéro d'accréditation, informations de l'établissement,
            attestation DGRI, QR code de vérification). Le PDF sera téléchargé sur votre
            poste automatiquement. Vous pourrez ensuite notifier le promoteur.
          </p>
          <Bouton
            variante="primary"
            taille="lg"
            onClick={genererArrete}
            disabled={accreditationEnCours}
            icone={<IconeDocument className="w-5 h-5" />}
          >
            {accreditationEnCours ? 'Génération en cours…' : '📄 Générer l\'arrêté en ligne'}
          </Bouton>
        </Carte>
      )}

      {/* Dossier accrédité : téléchargement + notification promoteur. */}
      {demande.statutDemande === 'ACCREDITEE' && demande.numeroAccreditation && (
        <Carte className="p-6 bg-burkina-vert/10 border-burkina-vert">
          <div className="flex items-start gap-3">
            <IconeCheck className="w-8 h-8 text-burkina-vert shrink-0 mt-1" />
            <div className="flex-1">
              <h3 className="font-semibold text-encre">Dossier accrédité</h3>
              <p className="text-sm text-encre-claire mt-1">
                Numéro d'arrêté : <strong className="font-mono">{demande.numeroAccreditation}</strong>
              </p>
              {demande.dateExpiration && (
                <p className="text-sm text-encre-claire">
                  Validité jusqu'au : {new Date(demande.dateExpiration).toLocaleDateString('fr-FR')}
                </p>
              )}
            </div>
            <div className="flex flex-col gap-2 shrink-0">
              <Bouton
                variante="primary"
                icone={<IconeTelecharger className="w-4 h-4" />}
                onClick={() => telechargerArrete(demande.numeroAccreditation!)}
              >
                📄 Télécharger l'arrêté
              </Bouton>
              <Bouton
                variante="secondary"
                icone={<IconeCheck className="w-4 h-4" />}
                disabled={notificationEnCours}
                onClick={notifierPromoteur}
              >
                {notificationEnCours ? 'Envoi…' : '🔔 Notifier le promoteur'}
              </Bouton>
            </div>
          </div>
        </Carte>
      )}

      {modale === 'valide' && (
        <ModaleValidation
          idDemande={id}
          onFermer={() => {
            setModale(null);
            // Pas de navigate : on reste sur la page pour enchaîner sur l'upload
            // des résultats (la zone apparaît automatiquement car le statut
            // est passé à EN_EVALUATION).
          }}
        />
      )}
      {modale === 'rejet' && (
        <ModaleRejet
          onComplements={demanderComplements}
          onRejetTotal={rejeterTotal}
          onFermer={() => setModale(null)}
        />
      )}
      {modale === 'accredite' && demande.numeroAccreditation && (
        <ModaleArreteGenere
          idDemande={id}
          numero={demande.numeroAccreditation}
          onFermer={() => setModale(null)}
        />
      )}
      {modale === 'confirmer-validation' && (
        <ModaleConfirmerValidation
          nomDossier={demande.libelleDemande ?? `#${id}`}
          onConfirmer={() => { setModale(null); valider(); }}
          onFermer={() => setModale(null)}
        />
      )}
      {modale === 'confirmer-instruction' && (
        <ModaleConfirmerInstruction
          idDemande={id}
          nomDossier={demande.libelleDemande ?? `#${id}`}
          onConfirmer={confirmerInstruction}
          onAnnuler={() => { setModale(null); navigate('/instruction'); }}
        />
      )}
    </div>
  );
}

// -----------------------------------------------------------------------------
// Zone d'upload des résultats de délibération (statut EN_EVALUATION).
// Champ de fichier libre : PDF, scans, Word, Excel — accepté tel quel par
// le backend (qui conserve l'extension d'origine).
// Une fois le fichier sélectionné, le bouton de soumission devient
// "Consulter le dossier" et ouvre une modale de confirmation.
// -----------------------------------------------------------------------------
function ZoneUploadResultats({
  enCours,
  onFichier,
  onNotifier,
}: {
  enCours: boolean;
  onFichier: (f: File) => Promise<void>;
  onNotifier: () => Promise<void>;
}) {
  const inputRef = useRef<HTMLInputElement | null>(null);
  const [fichier, setFichier] = useState<File | null>(null);
  const [showModal, setShowModal] = useState(false);

  return (
    <>
      <Carte className="p-6 bg-emerald-50/30 border-emerald-200">
        <h3 className="font-semibold text-encre mb-2">Résultats de la délibération</h3>
        <p className="text-sm text-encre-claire mb-4">
          La commission d'experts a délibéré hors plateforme. Uploadez ici le
          procès-verbal ou le compte-rendu de la décision (PDF, CSV, image, etc.)
          avant de procéder à l'accréditation officielle.
        </p>
        <input
          ref={inputRef}
          type="file"
          className="hidden"
          onChange={(e) => setFichier(e.target.files?.[0] ?? null)}
        />
        <div className="flex flex-wrap items-center gap-3">
          <Bouton
            variante="secondary"
            onClick={() => inputRef.current?.click()}
            icone={<IconeDocument className="w-4 h-4" />}
          >
            {fichier ? 'Changer le PV' : 'Upload résultats'}
          </Bouton>
          {fichier && (
            <span className="text-sm text-encre truncate max-w-xs">
              📎 {fichier.name}
            </span>
          )}
          <Bouton
            variante="primary"
            onClick={() => fichier && setShowModal(true)}
            disabled={!fichier || enCours}
            icone={<IconeTelecharger className="w-4 h-4 rotate-180" />}
          >
            {enCours ? 'Upload…' : fichier ? '📋 Consulter le dossier' : '📤 Uploader les résultats'}
          </Bouton>
        </div>
      </Carte>

      {showModal && fichier && (
        <ModaleConsulterDossier
          nomFichier={fichier.name}
          enCours={enCours}
          onConfirmer={async (notifier) => {
            setShowModal(false);
            await onFichier(fichier);
            if (notifier) await onNotifier();
          }}
          onFermer={() => setShowModal(false)}
        />
      )}
    </>
  );
}

// -----------------------------------------------------------------------------
// Modale affichée après la génération de l'arrêté.
// Permet à l'agent de (re)télécharger le PDF et de notifier le promoteur.
// -----------------------------------------------------------------------------
function ModaleArreteGenere({
  idDemande,
  numero,
  onFermer,
}: {
  idDemande: number;
  numero: string;
  onFermer: () => void;
}) {
  const [erreur, setErreur] = useState<string | null>(null);
  const [telechargementEnCours, setTelechargementEnCours] = useState(false);
  const [notifEnCours, setNotifEnCours] = useState(false);
  const [notifEnvoyee, setNotifEnvoyee] = useState(false);

  async function telecharger() {
    setTelechargementEnCours(true);
    setErreur(null);
    try {
      await telechargerFichier(ENDPOINTS.arretePdf(numero), `arrete-${numero}.pdf`);
    } catch {
      setErreur("Impossible de télécharger l'arrêté. Veuillez réessayer.");
    } finally {
      setTelechargementEnCours(false);
    }
  }

  async function notifier() {
    setNotifEnCours(true);
    setErreur(null);
    try {
      await apiClient.post(ENDPOINTS.workflowNotifierPromoteur(idDemande));
      setNotifEnvoyee(true);
    } catch (e: any) {
      setErreur(e.response?.data?.message ?? e.message ?? 'Notification impossible.');
    } finally {
      setNotifEnCours(false);
    }
  }

  return (
    <div
      role="dialog"
      aria-modal="true"
      className="fixed inset-0 z-50 flex items-center justify-center bg-encre/60 p-4 animate-fade-in"
    >
      <Carte className="max-w-lg w-full p-8 bg-white">
        {/* En-tête */}
        <div className="flex items-start gap-4 mb-6">
          <div className="w-14 h-14 rounded-full bg-burkina-vert/10 flex items-center justify-center shrink-0">
            <IconeCheck className="w-9 h-9 text-burkina-vert" />
          </div>
          <div>
            <h2 className="text-xl font-bold text-encre">🎉 Arrêté généré</h2>
            <p className="text-sm text-encre-claire mt-1">
              L'arrêté officiel d'accréditation a été produit et téléchargé.
            </p>
          </div>
        </div>

        {/* Numéro */}
        <div className="rounded-lg bg-sable-50 border border-sable-200 px-4 py-3 mb-5">
          <div className="text-xs text-encre-claire uppercase tracking-wider mb-1">Numéro d'arrêté</div>
          <div className="font-mono text-lg font-bold text-burkina-vert">{numero}</div>
        </div>

        {erreur && (
          <p className="text-sm text-burkina-rouge mb-4">{erreur}</p>
        )}

        {/* Actions */}
        <div className="space-y-3">
          {/* Étape 1 : (re)télécharger le PDF */}
          <div className="flex items-center gap-3 p-3 rounded-lg border border-sable-200 bg-white">
            <span className="w-6 h-6 rounded-full bg-burkina-vert/10 text-burkina-vert text-xs font-bold flex items-center justify-center shrink-0">1</span>
            <div className="flex-1 text-sm text-encre">PDF déjà téléchargé automatiquement.</div>
            <Bouton
              variante="secondary"
              taille="sm"
              icone={<IconeTelecharger className="w-4 h-4" />}
              disabled={telechargementEnCours}
              onClick={telecharger}
            >
              {telechargementEnCours ? '…' : 'Re-télécharger'}
            </Bouton>
          </div>

          {/* Étape 2 : notifier le promoteur */}
          <div className={[
            'flex items-center gap-3 p-3 rounded-lg border',
            notifEnvoyee
              ? 'border-burkina-vert/40 bg-emerald-50/50'
              : 'border-sable-200 bg-white',
          ].join(' ')}>
            <span className={[
              'w-6 h-6 rounded-full text-xs font-bold flex items-center justify-center shrink-0',
              notifEnvoyee ? 'bg-burkina-vert text-white' : 'bg-amber-100 text-amber-700',
            ].join(' ')}>2</span>
            <div className="flex-1 text-sm text-encre">
              {notifEnvoyee
                ? 'Promoteur notifié (email + tableau de bord).'
                : 'Notifier le promoteur du résultat de la délibération.'}
            </div>
            {!notifEnvoyee && (
              <Bouton
                variante="primary"
                taille="sm"
                icone={<IconeCheck className="w-4 h-4" />}
                disabled={notifEnCours}
                onClick={notifier}
              >
                {notifEnCours ? 'Envoi…' : '🔔 Notifier le promoteur'}
              </Bouton>
            )}
          </div>
        </div>

        <div className="mt-6 text-right">
          <Bouton variante="ghost" onClick={onFermer}>Fermer</Bouton>
        </div>
      </Carte>
    </div>
  );
}

// -----------------------------------------------------------------------------
// Modale "Dossier validé" : confirmation + accès à l'export CSV.
// -----------------------------------------------------------------------------
function ModaleValidation({
  idDemande,
  onFermer,
}: {
  idDemande: number;
  onFermer: () => void;
}) {
  const [erreur, setErreur] = useState<string | null>(null);
  const [enCours, setEnCours] = useState(false);

  async function exporter() {
    setEnCours(true);
    setErreur(null);
    try {
      await telechargerFichier(
        ENDPOINTS.demandeExportCsv(idDemande),
        `demande-${idDemande}.csv`,
      );
    } catch {
      setErreur("Impossible d'exporter les données. Veuillez réessayer.");
    } finally {
      setEnCours(false);
    }
  }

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
        <h2 className="text-xl font-bold text-encre mb-2">Dossier validé</h2>
        <p className="text-encre-claire mb-6">
          Le dossier a été transmis à la commission d'experts. Vous pouvez à présent
          exporter les données et résultats de l'analyse au format CSV pour archivage.
        </p>
        {erreur && (
          <p className="text-sm text-burkina-rouge mb-4">{erreur}</p>
        )}
        <div className="flex flex-col sm:flex-row gap-2 justify-center">
          <Bouton
            variante="primary"
            icone={<IconeTelecharger className="w-4 h-4" />}
            disabled={enCours}
            onClick={exporter}
          >
            {enCours ? 'Export…' : '📥 Exporter les données (CSV)'}
          </Bouton>
          <Bouton variante="secondary" onClick={onFermer}>
            Fermer
          </Bouton>
        </div>
      </Carte>
    </div>
  );
}

// -----------------------------------------------------------------------------
// Modale "Rejeter" : choix entre demande de compléments et rejet définitif.
// Chacune des deux options exige un motif (textarea) saisi par l'agent.
// -----------------------------------------------------------------------------
function ModaleRejet({
  onComplements,
  onRejetTotal,
  onFermer,
}: {
  onComplements: (motif: string) => void;
  onRejetTotal: (motif: string) => void;
  onFermer: () => void;
}) {
  const [choix, setChoix] = useState<'complements' | 'rejet' | null>(null);
  const [motif, setMotif] = useState('');

  function valider() {
    if (!motif.trim()) return;
    if (choix === 'complements') onComplements(motif.trim());
    else if (choix === 'rejet') onRejetTotal(motif.trim());
  }

  return (
    <div
      role="dialog"
      aria-modal="true"
      className="fixed inset-0 z-50 flex items-center justify-center bg-encre/60 p-4 animate-fade-in"
    >
      <Carte className="max-w-lg w-full p-6 bg-white">
        {choix === null && (
          <>
            <h2 className="text-xl font-bold text-encre mb-2">Refus du dossier</h2>
            <p className="text-sm text-encre-claire mb-5">
              Choisissez une action. Le promoteur sera notifié dans son tableau de bord
              et par email du motif que vous saisirez.
            </p>
            <div className="grid sm:grid-cols-2 gap-3">
              <button
                onClick={() => setChoix('complements')}
                className="p-5 rounded-lg border-2 border-amber-200 hover:border-amber-400 hover:bg-amber-50 text-left transition-all"
              >
                <div className="text-2xl mb-1">📝</div>
                <div className="font-semibold text-encre">Demander des compléments</div>
                <div className="text-xs text-encre-claire mt-1">
                  Le promoteur pourra corriger et resoumettre son dossier avant la fin
                  de la session.
                </div>
              </button>
              <button
                onClick={() => setChoix('rejet')}
                className="p-5 rounded-lg border-2 border-red-200 hover:border-burkina-rouge hover:bg-red-50 text-left transition-all"
              >
                <div className="text-2xl mb-1">❌</div>
                <div className="font-semibold text-encre">Rejet total</div>
                <div className="text-xs text-encre-claire mt-1">
                  Décision définitive. Le dossier passe au statut REJETÉE et le promoteur
                  devra déposer un nouveau dossier corrigé.
                </div>
              </button>
            </div>
            <div className="mt-5 text-right">
              <Bouton variante="ghost" onClick={onFermer}>Annuler</Bouton>
            </div>
          </>
        )}

        {choix !== null && (
          <>
            <h2 className="text-xl font-bold text-encre mb-2">
              {choix === 'complements' ? '📝 Demande de compléments' : '❌ Rejet total'}
            </h2>
            <p className="text-sm text-encre-claire mb-3">
              Motif (obligatoire) — sera inclus dans la notification au promoteur :
            </p>
            <textarea
              autoFocus
              value={motif}
              onChange={(e) => setMotif(e.target.value)}
              rows={4}
              placeholder={
                choix === 'complements'
                  ? "Ex. : Le diplôme du responsable est illisible, merci de le re-déposer en couleur."
                  : 'Ex. : Dossier non conforme aux critères §6.3.1 (motif détaillé requis).'
              }
              className="w-full px-3 py-2 rounded-lg border border-sable-300 focus:border-burkina-vert focus:ring-2 focus:ring-burkina-vert/20"
            />

            {/* Aperçu de la notification qui sera envoyée au promoteur */}
            {motif.trim() && (
              <div className={[
                'mt-3 rounded-lg border p-3',
                choix === 'rejet'
                  ? 'border-red-200 bg-red-50'
                  : 'border-amber-200 bg-amber-50',
              ].join(' ')}>
                <div className="text-xs font-semibold uppercase tracking-wide mb-1.5 text-encre-claire">
                  📬 Aperçu — notification envoyée au promoteur
                </div>
                <p className="text-sm text-encre">
                  {choix === 'complements'
                    ? `« Suite à l'examen de votre dossier, des compléments vous sont demandés : ${motif.trim()} »`
                    : `« Votre dossier d'accréditation a été rejeté pour le motif suivant : ${motif.trim()} »`}
                </p>
              </div>
            )}

            <div className="flex flex-col sm:flex-row gap-2 justify-end mt-4">
              <Bouton variante="ghost" onClick={() => setChoix(null)}>
                ← Retour
              </Bouton>
              <Bouton variante="ghost" onClick={onFermer}>
                Annuler
              </Bouton>
              <Bouton
                variante={choix === 'rejet' ? 'danger' : 'primary'}
                onClick={valider}
                disabled={!motif.trim()}
              >
                {choix === 'complements' ? 'Envoyer la demande' : 'Confirmer le rejet'}
              </Bouton>
            </div>
          </>
        )}
      </Carte>
    </div>
  );
}

// -----------------------------------------------------------------------------
// Modale "Confirmer la prise en instruction" : s'affiche quand un agent ouvre
// un dossier SOUMIS. Lui montre la notification qui sera envoyée au promoteur
// avant toute transition — traçabilité des statuts.
// -----------------------------------------------------------------------------
function ModaleConfirmerInstruction({
  idDemande,
  nomDossier,
  onConfirmer,
  onAnnuler,
}: {
  idDemande: number;
  nomDossier: string;
  onConfirmer: () => void;
  onAnnuler: () => void;
}) {
  return (
    <div
      role="dialog"
      aria-modal="true"
      className="fixed inset-0 z-50 flex items-center justify-center bg-encre/60 p-4 animate-fade-in"
    >
      <Carte className="max-w-lg w-full p-6 bg-white space-y-5">
        <div className="flex items-start gap-4">
          <div className="w-12 h-12 rounded-full bg-indigo-50 flex items-center justify-center shrink-0">
            <span className="text-2xl">🔍</span>
          </div>
          <div>
            <h2 className="text-lg font-bold text-encre">Prendre en instruction</h2>
            <p className="text-sm text-encre-claire mt-1">
              Vous allez prendre en charge le dossier <strong>« {nomDossier} »</strong> (#{idDemande}).
              Cette action changera le statut en <strong>En instruction</strong>.
            </p>
          </div>
        </div>

        {/* Aperçu notification promoteur */}
        <div className="rounded-lg border border-blue-200 bg-blue-50 p-4">
          <div className="text-xs font-semibold text-blue-700 uppercase tracking-wide mb-2">
            📬 Notification envoyée au promoteur
          </div>
          <p className="text-sm text-blue-900">
            « Votre dossier est en cours d'instruction par les services compétents de la
            Direction Générale de la Recherche et de l'Innovation (DGRI). Nous vous tiendrons
            informé(e) de l'évolution de votre dossier. »
          </p>
        </div>

        <div className="flex gap-3 justify-end">
          <Bouton variante="ghost" onClick={onAnnuler}>
            ← Retour à la liste
          </Bouton>
          <Bouton
            variante="primary"
            onClick={onConfirmer}
            icone={<IconeCheck className="w-4 h-4" />}
          >
            🔍 Démarrer l'instruction
          </Bouton>
        </div>
      </Carte>
    </div>
  );
}

// -----------------------------------------------------------------------------
// Modale "Consulter le dossier" : confirmation avant dépôt du PV + notification.
// L'agent choisit si la notification est envoyée immédiatement au promoteur.
// -----------------------------------------------------------------------------
function ModaleConsulterDossier({
  nomFichier,
  enCours,
  onConfirmer,
  onFermer,
}: {
  nomFichier: string;
  enCours: boolean;
  onConfirmer: (notifier: boolean) => Promise<void>;
  onFermer: () => void;
}) {
  const [notifier, setNotifier] = useState(true);
  const [traitement, setTraitement] = useState(false);

  async function confirmer() {
    setTraitement(true);
    await onConfirmer(notifier);
    setTraitement(false);
  }

  return (
    <div
      role="dialog"
      aria-modal="true"
      className="fixed inset-0 z-50 flex items-center justify-center bg-encre/60 p-4 animate-fade-in"
    >
      <Carte className="max-w-lg w-full p-6 bg-white space-y-5">
        <div className="flex items-start gap-4">
          <div className="w-12 h-12 rounded-full bg-blue-50 flex items-center justify-center shrink-0">
            <IconeDocument className="w-7 h-7 text-blue-600" />
          </div>
          <div>
            <h2 className="text-lg font-bold text-encre">Dépôt du procès-verbal</h2>
            <p className="text-sm text-encre-claire mt-1">
              Vous êtes sur le point de déposer le fichier de délibération de la commission.
              Ce dépôt est définitif et fera passer le dossier au statut <strong>Résultats uploadés</strong>.
            </p>
          </div>
        </div>

        {/* Aperçu fichier */}
        <div className="rounded-lg border border-sable-200 bg-sable-50 px-4 py-3 flex items-center gap-3">
          <span className="text-2xl">📎</span>
          <span className="text-sm font-medium text-encre truncate">{nomFichier}</span>
        </div>

        {/* Option notification */}
        <div className="rounded-lg border border-amber-200 bg-amber-50 p-4">
          <label className="flex items-start gap-3 cursor-pointer">
            <input
              type="checkbox"
              checked={notifier}
              onChange={(e) => setNotifier(e.target.checked)}
              className="mt-0.5 accent-burkina-vert"
            />
            <div>
              <div className="font-semibold text-encre text-sm">
                Notifier le promoteur immédiatement
              </div>
              <div className="text-xs text-encre-claire mt-0.5">
                Le promoteur recevra une notification dans son tableau de bord et par email :
                <em className="block mt-1 text-amber-800">
                  « Votre dossier est en cours d'analyse par la commission d'experts.
                  Les résultats vous seront communiqués prochainement. »
                </em>
              </div>
            </div>
          </label>
        </div>

        <div className="flex gap-3 justify-end">
          <Bouton variante="ghost" onClick={onFermer} disabled={traitement || enCours}>
            Annuler
          </Bouton>
          <Bouton
            variante="primary"
            onClick={confirmer}
            disabled={traitement || enCours}
            icone={<IconeCheck className="w-4 h-4" />}
          >
            {traitement || enCours ? 'Dépôt en cours…' : 'Confirmer le dépôt'}
          </Bouton>
        </div>
      </Carte>
    </div>
  );
}

// -----------------------------------------------------------------------------
// Modale "Confirmer la validation" : l'agent voit la notification qui sera
// envoyée au promoteur avant de valider l'instruction.
// -----------------------------------------------------------------------------
function ModaleConfirmerValidation({
  nomDossier,
  onConfirmer,
  onFermer,
}: {
  nomDossier: string;
  onConfirmer: () => void;
  onFermer: () => void;
}) {
  return (
    <div
      role="dialog"
      aria-modal="true"
      className="fixed inset-0 z-50 flex items-center justify-center bg-encre/60 p-4 animate-fade-in"
    >
      <Carte className="max-w-lg w-full p-6 bg-white space-y-5">
        <div className="flex items-start gap-4">
          <div className="w-12 h-12 rounded-full bg-emerald-50 flex items-center justify-center shrink-0">
            <IconeCheck className="w-7 h-7 text-burkina-vert" />
          </div>
          <div>
            <h2 className="text-lg font-bold text-encre">Valider et transmettre</h2>
            <p className="text-sm text-encre-claire mt-1">
              Vous allez transmettre le dossier <strong>« {nomDossier} »</strong> à la
              commission d'experts. Cette action est irréversible.
            </p>
          </div>
        </div>

        {/* Aperçu notification promoteur */}
        <div className="rounded-lg border border-blue-200 bg-blue-50 p-4">
          <div className="text-xs font-semibold text-blue-700 uppercase tracking-wide mb-2">
            📬 Notification envoyée au promoteur
          </div>
          <p className="text-sm text-blue-900">
            « Votre dossier est en cours d'instruction par la Direction Générale de la
            Recherche et de l'Innovation (DGRI). Une décision vous sera communiquée dans
            les meilleurs délais. »
          </p>
        </div>

        <div className="flex gap-3 justify-end">
          <Bouton variante="ghost" onClick={onFermer}>Annuler</Bouton>
          <Bouton
            variante="primary"
            onClick={onConfirmer}
            icone={<IconeCheck className="w-4 h-4" />}
          >
            ✅ Confirmer la validation
          </Bouton>
        </div>
      </Carte>
    </div>
  );
}

// -----------------------------------------------------------------------------
// Petits composants de présentation, locaux à cette page pour rester lisible.
// -----------------------------------------------------------------------------
function Section({ titre, children }: { titre: string; children: React.ReactNode }) {
  return (
    <Carte className="p-6">
      <h2 className="font-semibold text-encre mb-4 text-lg">{titre}</h2>
      {children}
    </Carte>
  );
}

function Grille2({ children }: { children: React.ReactNode }) {
  return <div className="grid sm:grid-cols-2 gap-x-6 gap-y-3">{children}</div>;
}

function Champ({ libelle, valeur }: { libelle: string; valeur?: string | null }) {
  return (
    <div className="flex flex-col">
      <span className="text-xs uppercase tracking-wider text-encre-claire">{libelle}</span>
      <span className="text-encre mt-0.5">{valeur || <i className="text-sable-300">non renseigné</i>}</span>
    </div>
  );
}

function Vide({ children }: { children: React.ReactNode }) {
  return <div className="text-sm text-encre-claire italic">{children}</div>;
}

// -----------------------------------------------------------------------------
// Badge de statut de validation d'une pièce justificative.
// -----------------------------------------------------------------------------
function BadgeValidationDocument({ statut }: { statut?: string }) {
  const style: Record<string, string> = {
    EN_ATTENTE: 'bg-sable-100 text-sable-500 border-sable-200',
    VALIDEE: 'bg-emerald-50 text-emerald-700 border-emerald-200',
    REJETEE: 'bg-red-50 text-red-700 border-red-200',
  };
  const libelle: Record<string, string> = {
    EN_ATTENTE: 'En attente',
    VALIDEE: 'Validée',
    REJETEE: 'Rejetée',
  };
  const s = statut ?? 'EN_ATTENTE';
  return (
    <span className={`inline-flex items-center px-2 py-0.5 rounded text-xs font-medium border ${style[s]}`}>
      {libelle[s]}
    </span>
  );
}

// -----------------------------------------------------------------------------
// Frise chronologique fusionnant l'historique des statuts de la demande et
// celui du paiement, triée du plus récent au plus ancien.
// -----------------------------------------------------------------------------
function HistoriqueDossier({
  statuts,
  paiements,
}: {
  statuts: HistoriqueStatut[];
  paiements: HistoriquePaiement[];
}) {
  type Ligne = {
    date: string;
    source: 'statut' | 'paiement';
    texte: string;
    commentaire?: string;
    auteur?: string;
  };

  const lignes: Ligne[] = [
    ...statuts.map((h) => ({
      date: h.dateChangement,
      source: 'statut' as const,
      texte: h.ancienStatut ? `${h.ancienStatut} → ${h.nouveauStatut}` : `Statut initial : ${h.nouveauStatut}`,
      commentaire: h.commentaire,
      auteur: h.changedBy,
    })),
    ...paiements.map((h) => ({
      date: h.dateChangement,
      source: 'paiement' as const,
      texte: h.ancienStatut ? `Paiement : ${h.ancienStatut} → ${h.nouveauStatut}` : `Paiement initié : ${h.nouveauStatut}`,
      commentaire: h.commentaire,
    })),
  ].sort((a, b) => new Date(b.date).getTime() - new Date(a.date).getTime());

  if (lignes.length === 0) {
    return <Vide>Aucun événement enregistré pour ce dossier.</Vide>;
  }

  return (
    <ul className="space-y-3">
      {lignes.map((l, i) => (
        <li key={i} className="border-l-2 border-sable-200 pl-3 py-0.5">
          <div className="flex items-center gap-2 text-sm">
            <span className={l.source === 'paiement' ? 'text-blue-700' : 'text-encre'}>
              {l.texte}
            </span>
          </div>
          <div className="text-xs text-encre-claire mt-0.5">
            {new Date(l.date).toLocaleString('fr-FR')}
            {l.auteur ? ` · ${l.auteur}` : ''}
          </div>
          {l.commentaire && (
            <div className="text-xs text-encre-claire italic mt-0.5">« {l.commentaire} »</div>
          )}
        </li>
      ))}
    </ul>
  );
}
