import { useEffect, useState } from 'react';
import { useNavigate, useSearchParams } from 'react-router-dom';
import { apiClient } from '../../api/client';
import { ENDPOINTS } from '../../api/endpoints';
import Carte from '../../components/Carte';
import Bouton from '../../components/Bouton';
import { IconeCheck, IconeFleche, IconeRefresh } from '../../components/Icone';
import { dossierVide, DossierAccreditation } from './types';

// Clé localStorage utilisée pour persister le brouillon courant.
const CLE_LOCAL_STORAGE = 'mesri-depot-brouillon';

interface BrouillonSauvegarde {
  dossier: DossierAccreditation;
  etape: number;
  idDemande: number | null;
  dateMaj: string; // ISO
}

function chargerBrouillon(): BrouillonSauvegarde | null {
  try {
    const brut = localStorage.getItem(CLE_LOCAL_STORAGE);
    if (!brut) return null;
    return JSON.parse(brut) as BrouillonSauvegarde;
  } catch {
    return null;
  }
}

function sauvegarderBrouillonLocal(b: BrouillonSauvegarde) {
  // Les objets File ne sont pas sérialisables → on les exclut.
  const aSauver = {
    ...b,
    dossier: {
      ...b.dossier,
      pieces: b.dossier.pieces.map((p) => ({ ...p, fichier: null })),
    },
  };
  try {
    localStorage.setItem(CLE_LOCAL_STORAGE, JSON.stringify(aSauver));
  } catch (e) {
    console.warn('Sauvegarde brouillon local échouée', e);
  }
}

function viderBrouillonLocal() {
  localStorage.removeItem(CLE_LOCAL_STORAGE);
}

function construireMessageErreur(e: any, etape: string, idDemande: number | null): string {
  const status = e.response?.status;
  const data = e.response?.data;

  if (!e.response) {
    if (e.code === 'ERR_NETWORK' || e.message === 'Network Error') {
      return (
        `Erreur réseau pendant ${etape}. Le backend ne répond pas. ` +
        'Vérifiez qu\'il tourne sur http://localhost:8083 et que les profils Spring (' +
        '"dev,postgres,keycloak") sont actifs.'
      );
    }
    return `Erreur : ${e.message || e.code || 'cause inconnue'} (étape : ${etape})`;
  }

  const messageMetier =
    data?.message ||
    data?.error ||
    (typeof data === 'string' ? data : null);

  if (status === 401) return 'Vous n\'êtes plus authentifié. Veuillez vous reconnecter.';
  if (status === 403) return 'Accès refusé : votre compte n\'a pas le rôle PROMOTEUR requis.';
  if (status === 404) {
    return (
      `Demande introuvable côté serveur (id=${idDemande ?? '?'}). ` +
      'Votre brouillon local pointe vers une demande qui n\'existe plus.'
    );
  }
  if (status === 409 && messageMetier?.includes('Transition interdite')) {
    return 'Cette demande a déjà été soumise. Allez sur « Mes demandes » pour la voir.';
  }
  if (status === 422) {
    const criteres: string[] = Array.isArray(data?.criteresManquants) ? data.criteresManquants : [];
    const liste = criteres.length ? '\n\nCritères obligatoires :\n• ' + criteres.join('\n• ') : '';
    return (messageMetier ?? 'Votre dossier ne respecte pas les critères obligatoires.') + liste;
  }
  if (status === 500) {
    if (messageMetier?.includes('Transition interdite')) {
      return 'Cette demande a déjà été soumise. Allez sur « Mes demandes » pour la voir.';
    }
    return `Erreur serveur (500) : ${messageMetier ?? 'pas de détail'} (étape : ${etape}).`;
  }
  return `Erreur HTTP ${status} : ${messageMetier ?? e.response.statusText ?? 'sans détail'} (étape : ${etape}).`;
}

import Etape1Etablissement  from './etapes/Etape1Etablissement';
import Etape2Demande        from './etapes/Etape2Demande';
import Etape3PiecesJointes  from './etapes/Etape3PiecesJointes';
import Etape4Promoteur      from './etapes/Etape4Promoteur';
import Etape6Recapitulatif  from './etapes/Etape6Recapitulatif';

// -----------------------------------------------------------------------
// Nouvel ordre des étapes (5 étapes, sans Équipe) :
//   1. Promoteur     (profil + CV)
//   2. Demande       (type & domaine)
//   3. Établissement (identité)
//   4. Pièces        (justificatifs)
//   5. Récapitulatif (vérification + soumission)
// -----------------------------------------------------------------------
const ETAPES = [
  { num: 1, titre: 'Promoteur',     sousTitre: 'Profil & CV' },
  { num: 2, titre: 'Demande',       sousTitre: 'Type & domaine' },
  { num: 3, titre: 'Établissement', sousTitre: 'Identité' },
  { num: 4, titre: 'Pièces',        sousTitre: 'Justificatifs' },
  { num: 5, titre: 'Récapitulatif', sousTitre: 'Vérification & soumission' },
];

// -----------------------------------------------------------------------
// Validation par étape — retourne la liste des erreurs bloquantes.
// Une étape sans erreur renvoie un tableau vide.
// -----------------------------------------------------------------------
function validerEtape(n: number, dossier: DossierAccreditation): string[] {
  const err: string[] = [];

  if (n === 1) {
    if (!dossier.promoteur.nom.trim())    err.push('Nom du promoteur requis');
    if (!dossier.promoteur.prenom.trim()) err.push('Prénom du promoteur requis');
    if (!dossier.promoteur.telephone.trim()) err.push('Téléphone du promoteur requis');
    if (!dossier.promoteur.email.trim()) {
      err.push('Email du promoteur requis');
    } else if (!dossier.promoteur.email.toLowerCase().endsWith('@gmail.com')) {
      err.push('Une adresse Gmail (@gmail.com) est requise pour les notifications');
    }
  }

  if (n === 2) {
    if (!dossier.meta.idTypeDemande) err.push('Sélectionnez un type de demande');
    if (!dossier.meta.intituleProjet.trim()) err.push('Intitulé du projet requis');
  }

  if (n === 3) {
    if (!dossier.etablissement.nomEtablissement.trim()) err.push('Nom de l\'établissement requis');
    if (!dossier.etablissement.region.trim())           err.push('Région requise');
    if (!dossier.etablissement.commune.trim())          err.push('Commune requise');
    if (!dossier.etablissement.emailEtablissement.trim())     err.push('Email de l\'établissement requis');
    if (!dossier.etablissement.telephoneEtablissement.trim()) err.push('Téléphone de l\'établissement requis');
  }

  if (n === 4) {
    const nbFournies = dossier.pieces.filter((p) => p.fichier !== null).length;
    if (nbFournies === 0) err.push('Joignez au moins une pièce justificative');
  }

  // Étape 5 : déclarations gérées séparément via toutesDeclarationsCochees()
  return err;
}

export default function PageFormulaireDepot() {
  const navigate = useNavigate();
  const [searchParams] = useSearchParams();

  const idDemandeUrl = (() => {
    const brut = searchParams.get('idDemande');
    if (!brut) return null;
    const n = Number(brut);
    return Number.isFinite(n) && n > 0 ? n : null;
  })();

  const [brouillonRepris] = useState(() =>
    idDemandeUrl !== null ? null : chargerBrouillon(),
  );

  const [etape, setEtape] = useState<number>(brouillonRepris?.etape ?? 1);
  const [dossier, setDossier] = useState<DossierAccreditation>(
    brouillonRepris?.dossier ?? dossierVide(),
  );
  const [idDemande, setIdDemande] = useState<number | null>(
    idDemandeUrl ?? brouillonRepris?.idDemande ?? null,
  );
  const [enregistrement, setEnregistrement] = useState(false);
  const [erreur, setErreur] = useState<string | undefined>();
  // Erreurs de validation de l'étape courante (apparaissent uniquement
  // après que l'utilisateur a cliqué "Suivant" sans remplir les champs).
  const [erreursEtape, setErreursEtape] = useState<string[]>([]);
  const [reprisAffiche, setReprisAffiche] = useState(
    brouillonRepris !== null || idDemandeUrl !== null,
  );

  // Sauvegarde automatique en localStorage à chaque modification.
  useEffect(() => {
    sauvegarderBrouillonLocal({ dossier, etape, idDemande, dateMaj: new Date().toISOString() });
  }, [dossier, etape, idDemande]);

  // Effacer les erreurs de validation quand on change d'étape ou de données.
  useEffect(() => { setErreursEtape([]); }, [etape]);

  async function sauverBrouillon() {
    setEnregistrement(true);
    setErreur(undefined);
    try {
      // Étape 1 : obtenir un idDemande si on n'en a pas encore.
      let id = idDemande;
      if (id === null) {
        const reponse = await apiClient.post(ENDPOINTS.demandeBrouillon, {
          libelleDemande:
            dossier.meta.intituleProjet ||
            dossier.etablissement.nomEtablissement ||
            `Brouillon du ${new Date().toLocaleDateString('fr-FR')}`,
        });
        id = reponse.data.idDemandeAccreditation as number;
        setIdDemande(id);
      }

      // Étape 2 : persister tous les champs remplis.
      await apiClient.put(ENDPOINTS.demandeBrouillonMaj(id!), construirePayloadBrouillon(dossier));
    } catch (e: any) {
      setErreur(construireMessageErreur(e, 'sauvegarde du brouillon', idDemande));
    } finally {
      setEnregistrement(false);
    }
  }

  /** Construit le body JSON pour PUT /workflow/demandes/{id}/brouillon. */
  function construirePayloadBrouillon(d: DossierAccreditation) {
    return {
      // Étape 1 — Promoteur
      nomPromoteur:          d.promoteur.nom         || null,
      prenomPromoteur:       d.promoteur.prenom       || null,
      emailPromoteur:        d.promoteur.email        || null,
      telephonePromoteur:    d.promoteur.telephone    || null,
      gradePromoteur:        d.promoteur.grade        || null,
      national:              d.promoteur.national,
      typePromoteur:         d.promoteur.typePromoteur || null,
      // Étape 2 — Demande
      idTypeDemande:         d.meta.idTypeDemande     || null,
      intituleProjet:        d.meta.intituleProjet    || null,
      // Étape 3 — Établissement
      nomEtablissement:      d.etablissement.nomEtablissement      || null,
      sigle:                 d.etablissement.sigle                 || null,
      statutJuridique:       d.etablissement.statutJuridique       || null,
      region:                d.etablissement.region                || null,
      province:              d.etablissement.province              || null,
      commune:               d.etablissement.commune               || null,
      adresseEtablissement:  d.etablissement.adresseEtablissement  || null,
      telephoneEtablissement:d.etablissement.telephoneEtablissement|| null,
      emailEtablissement:    d.etablissement.emailEtablissement    || null,
      siteWeb:               d.etablissement.siteWeb               || null,
      dateCreation:          d.etablissement.dateCreation          || null,
      idTypeEtablissement:   d.meta.idTypeEtablissement            || null,
      idTypeRecherche:       d.meta.idTypeRecherche                || null,
    };
  }

  async function soumettre() {
    setEnregistrement(true);
    setErreur(undefined);
    let etapeCourante = 'initialisation';
    try {
      let id = idDemande;
      const idEstValide = typeof id === 'number' && Number.isFinite(id) && id > 0;

      if (!idEstValide) {
        etapeCourante = 'création du brouillon (POST /workflow/demandes/brouillon)';
        const reponse = await apiClient.post(ENDPOINTS.demandeBrouillon, {
          libelleDemande:
            dossier.meta.intituleProjet ||
            dossier.etablissement.nomEtablissement ||
            `Demande du ${new Date().toLocaleDateString('fr-FR')}`,
        });
        id = reponse.data?.idDemandeAccreditation ?? reponse.data?.id ?? null;
        if (typeof id !== 'number' || !Number.isFinite(id) || id <= 0) {
          throw new Error(
            "Le backend a créé un brouillon mais n'a pas renvoyé son identifiant. Body : " +
              JSON.stringify(reponse.data),
          );
        }
        setIdDemande(id);
      }

      // Persister les données du formulaire avant de soumettre.
      etapeCourante = `mise à jour du brouillon (PUT /workflow/demandes/${id}/brouillon)`;
      await apiClient.put(ENDPOINTS.demandeBrouillonMaj(id!), construirePayloadBrouillon(dossier));

      etapeCourante = `soumission (POST /workflow/demandes/${id}/soumettre)`;
      await apiClient.post(ENDPOINTS.workflowDemande(id!, 'soumettre'));

      viderBrouillonLocal();
      navigate(`/demandes?soumis=${id}`);
    } catch (e: any) {
      const messageAffiche = construireMessageErreur(e, etapeCourante, idDemande);
      setErreur(
        e.response?.status === 404 || e.response?.status === 500
          ? messageAffiche + ' Vous pouvez cliquer sur « 🗑️ Recommencer » pour repartir.'
          : messageAffiche,
      );
    } finally {
      setEnregistrement(false);
    }
  }

  function recommencer() {
    if (confirm('Effacer le brouillon en cours et recommencer ?')) {
      viderBrouillonLocal();
      setDossier(dossierVide());
      setEtape(1);
      setIdDemande(null);
      setReprisAffiche(false);
      setErreursEtape([]);
    }
  }

  function modifier<K extends keyof DossierAccreditation>(
    cle: K,
    valeur: DossierAccreditation[K],
  ) {
    setDossier((d) => ({ ...d, [cle]: valeur }));
  }

  // Tenter d'avancer à l'étape suivante : valide d'abord l'étape courante.
  function avancer() {
    const erreurs = validerEtape(etape, dossier);
    if (erreurs.length > 0) {
      setErreursEtape(erreurs);
      return;
    }
    setErreursEtape([]);
    setEtape((e) => e + 1);
  }

  return (
    <div className="space-y-6">
      <div className="flex flex-col sm:flex-row sm:items-end sm:justify-between gap-3">
        <div>
          <h1 className="text-3xl font-bold text-encre">Dépôt d'une demande d'accréditation</h1>
          <p className="text-encre-claire mt-1">
            Renseignez les informations en 5 étapes. Le brouillon est sauvegardé automatiquement
            dans votre navigateur — vous pouvez fermer la page et revenir plus tard.
          </p>
        </div>
        <Bouton
          variante="warning"
          taille="sm"
          onClick={recommencer}
          icone={<IconeRefresh className="w-4 h-4" />}
          className="self-start sm:self-end"
        >
          Recommencer
        </Bouton>
      </div>

      {reprisAffiche && brouillonRepris && (
        <Carte className="p-3 bg-emerald-50 border-emerald-200 flex items-center justify-between text-sm">
          <div className="text-encre">
            ✅ Brouillon repris (étape {brouillonRepris.etape} / 5) — dernière modification le{' '}
            {new Date(brouillonRepris.dateMaj).toLocaleString('fr-FR')}
          </div>
          <button
            onClick={() => setReprisAffiche(false)}
            className="text-encre-claire hover:text-encre text-lg leading-none"
            aria-label="Fermer"
          >
            ×
          </button>
        </Carte>
      )}
      {reprisAffiche && !brouillonRepris && idDemande !== null && (
        <Carte className="p-3 bg-emerald-50 border-emerald-200 flex items-center justify-between text-sm">
          <div className="text-encre">
            ✏️ Modification du brouillon #{idDemande}. Vos changements seront pris en compte
            après « 💾 Brouillon » ou « Soumettre ».
          </div>
          <button
            onClick={() => setReprisAffiche(false)}
            className="text-encre-claire hover:text-encre text-lg leading-none"
            aria-label="Fermer"
          >
            ×
          </button>
        </Carte>
      )}

      <Stepper etapeCourante={etape} onClic={(n) => setEtape(n)} />

      <Carte className="overflow-hidden animate-slide-up">
        {/* En-tête d'étape : bandeau dégradé vert + pastille numérotée */}
        <div className="bg-gradient-to-r from-burkina-vert to-emerald-600 px-6 py-4 flex items-center gap-3">
          <div className="w-9 h-9 rounded-full bg-white/20 text-white flex items-center justify-center font-bold shrink-0">
            {etape}
          </div>
          <div className="text-white">
            <div className="font-semibold leading-tight">{ETAPES[etape - 1].titre}</div>
            <div className="text-xs text-white/80">{ETAPES[etape - 1].sousTitre}</div>
          </div>
          <div className="ml-auto text-xs text-white/80 font-medium">Étape {etape} / 5</div>
        </div>

        <div className="p-6">
        {etape === 1 && (
          <Etape4Promoteur
            valeur={dossier.promoteur}
            onChange={(v) => modifier('promoteur', v)}
          />
        )}
        {etape === 2 && (
          <Etape2Demande valeur={dossier.meta} onChange={(v) => modifier('meta', v)} />
        )}
        {etape === 3 && (
          <Etape1Etablissement
            valeur={dossier.etablissement}
            onChange={(v) => modifier('etablissement', v)}
          />
        )}
        {etape === 4 && (
          <Etape3PiecesJointes valeur={dossier.pieces} onChange={(v) => modifier('pieces', v)} />
        )}
        {etape === 5 && (
          <Etape6Recapitulatif
            dossier={dossier}
            onChangeDeclarations={(v) => modifier('declarations', v)}
          />
        )}
        </div>
      </Carte>

      {/* Erreurs de validation de l'étape courante */}
      {erreursEtape.length > 0 && (
        <Carte className="p-3 border-amber-300 bg-amber-50">
          <div className="text-sm font-semibold text-amber-800 mb-1">
            ⚠️ Complétez les champs obligatoires avant de continuer :
          </div>
          <ul className="list-disc list-inside space-y-0.5">
            {erreursEtape.map((e) => (
              <li key={e} className="text-sm text-amber-700">{e}</li>
            ))}
          </ul>
        </Carte>
      )}

      {/* Erreurs de soumission (réseau / backend) */}
      {erreur && (
        <Carte className="p-3 border-burkina-rouge/30 bg-red-50 text-burkina-rouge text-sm">
          {erreur}
        </Carte>
      )}

      {/* Barre d'actions */}
      <div className="flex flex-col sm:flex-row justify-between gap-3">
        <Bouton variante="secondary" onClick={sauverBrouillon} disabled={enregistrement}>
          {enregistrement ? 'Sauvegarde…' : '💾 Brouillon'}
        </Bouton>

        <div className="flex gap-2">
          {etape > 1 && (
            <Bouton variante="ghost" onClick={() => setEtape((e) => e - 1)}>
              ← Précédent
            </Bouton>
          )}
          {etape < 5 && (
            <Bouton onClick={avancer} icone={<IconeFleche className="w-4 h-4 order-2" />}>
              Suivant
            </Bouton>
          )}
          {etape === 5 && (
            <div className="flex flex-col items-end gap-1">
              <Bouton
                variante="primary"
                onClick={soumettre}
                disabled={!toutesDeclarationsCochees(dossier) || enregistrement}
                icone={<IconeCheck className="w-4 h-4" />}
              >
                {enregistrement ? 'Soumission…' : 'Soumettre la demande'}
              </Bouton>
              {!toutesDeclarationsCochees(dossier) && (
                <div className="text-xs text-burkina-rouge">
                  ⚠️ Cochez les 3 déclarations ci-dessus pour activer ce bouton.
                </div>
              )}
            </div>
          )}
        </div>
      </div>
    </div>
  );
}

function toutesDeclarationsCochees(d: DossierAccreditation): boolean {
  return (
    d.declarations.informationsExactes &&
    d.declarations.pasDejaDeposee &&
    d.declarations.conditionsAcceptees
  );
}

// -----------------------------------------------------------------------------
// Stepper visuel : 5 étapes avec ronds numérotés et lignes de progression.
// -----------------------------------------------------------------------------
function Stepper({
  etapeCourante,
  onClic,
}: {
  etapeCourante: number;
  onClic: (n: number) => void;
}) {
  return (
    <div className="bg-white border border-sable-200 rounded-xl p-4">
      <div className="flex items-center justify-between">
        {ETAPES.map((e, idx) => {
          const fait = e.num < etapeCourante;
          const courant = e.num === etapeCourante;
          return (
            <div key={e.num} className="flex items-center flex-1">
              <button
                onClick={() => onClic(e.num)}
                className="flex flex-col items-center gap-1 group"
              >
                <div
                  className={[
                    'w-10 h-10 rounded-full flex items-center justify-center font-bold text-sm transition-all',
                    fait
                      ? 'bg-burkina-vert text-white'
                      : courant
                      ? 'bg-burkina-vert text-white ring-4 ring-burkina-vert/20'
                      : 'bg-sable-100 text-encre-claire group-hover:bg-sable-200',
                  ].join(' ')}
                >
                  {fait ? '✓' : e.num}
                </div>
                <div className="text-xs text-center hidden sm:block">
                  <div className={courant || fait ? 'font-semibold text-encre' : 'text-encre-claire'}>
                    {e.titre}
                  </div>
                  <div className="text-encre-claire text-[10px]">{e.sousTitre}</div>
                </div>
              </button>
              {idx < ETAPES.length - 1 && (
                <div
                  className={[
                    'flex-1 h-1 mx-2 rounded',
                    e.num < etapeCourante ? 'bg-burkina-vert' : 'bg-sable-200',
                  ].join(' ')}
                />
              )}
            </div>
          );
        })}
      </div>
    </div>
  );
}
