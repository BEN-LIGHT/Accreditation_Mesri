import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { apiClient } from '../api/client';
import { ENDPOINTS } from '../api/endpoints';
import Carte from '../components/Carte';
import Bouton from '../components/Bouton';
import { IconePlus, IconeAdmin, IconePoubelle } from '../components/Icone';

// -----------------------------------------------------------------------------
// Page d'administration DGRI : paramétrage du système.
//
// Quatre sections CRUD :
//   - Critères d'éligibilité (POST /criteres-eligibilite)
//   - Tarifs des frais d'analyse (POST /frais-analyse)
//   - Types de demande (POST /type-demandes)
//   - Domaines de recherche (POST /type-recherches)
//
// Chaque bouton "Ajouter" ouvre une modale formulaire. La liste des
// éléments existants est affichée au-dessus, avec possibilité de suppression.
// -----------------------------------------------------------------------------
type SectionId = 'critere' | 'tarif' | 'type-demande' | 'domaine' | 'commissaire' | 'session';

interface OptionsModale {
  section: SectionId;
}

export default function PageAdmin() {
  const [modale, setModale] = useState<OptionsModale | null>(null);
  // Bump pour forcer le re-fetch des listes après création/suppression.
  const [revision, setRevision] = useState(0);

  function rafraichir() {
    setRevision((r) => r + 1);
  }

  return (
    <div className="space-y-6">
      <div className="flex flex-col sm:flex-row sm:items-end sm:justify-between gap-4">
        <div>
          <h1 className="text-3xl font-bold text-encre">Paramétrage</h1>
          <p className="text-encre-claire mt-1">
            Paramétrez les critères, tarifs et acteurs de la plateforme.
          </p>
        </div>
        <Link to="/admin/dashboard">
          <Bouton variante="secondary" taille="sm" icone={<IconeAdmin className="w-4 h-4" />}>
            Tableau de bord
          </Bouton>
        </Link>
      </div>

      <div className="grid lg:grid-cols-2 gap-5">
        <SectionAdmin
          titre="Critères d'éligibilité"
          description="Définissez les pièces et conditions requises par type de demande. Chaque critère peut être OBLIGATOIRE, RECOMMANDÉ ou INFORMATIF."
          actionLabel="Ajouter un critère"
          onAjouter={() => setModale({ section: 'critere' })}
        >
          <ListeCriteres revision={revision} onChangement={rafraichir} />
        </SectionAdmin>

        <SectionAdmin
          titre="Tarifs des frais d'analyse"
          description="Configurez le montant des frais d'analyse par type de demande et la date d'entrée en vigueur."
          actionLabel="Ajouter un tarif"
          onAjouter={() => setModale({ section: 'tarif' })}
        >
          <ListeTarifs revision={revision} onChangement={rafraichir} />
        </SectionAdmin>

        <SectionAdmin
          titre="Types de demande"
          description="Gérez le catalogue des types de demandes proposés au promoteur (création, ouverture, transfert, etc.)."
          actionLabel="Ajouter un type"
          onAjouter={() => setModale({ section: 'type-demande' })}
        >
          <ListeTypesDemande revision={revision} />
        </SectionAdmin>

        <SectionAdmin
          titre="Domaines de recherche"
          description="Référentiel utilisé pour qualifier les établissements et filtrer le répertoire public."
          actionLabel="Ajouter un domaine"
          onAjouter={() => setModale({ section: 'domaine' })}
        >
          <ListeDomaines revision={revision} />
        </SectionAdmin>

        <SectionAdmin
          titre="Commissaires experts"
          description="Gérez les membres de la commission d’évaluation, leurs spécialités et leur statut d’activation."
          actionLabel="Ajouter un commissaire"
          onAjouter={() => setModale({ section: 'commissaire' })}
        >
          <ListeCommissaires revision={revision} onChangement={rafraichir} />
        </SectionAdmin>

        <Carte className="p-6 lg:col-span-2">
          <div className="flex items-start justify-between gap-4 mb-2">
            <div>
              <h2 className="font-semibold text-encre text-lg">Programme des sessions</h2>
              <p className="text-sm text-encre-claire mt-2 leading-relaxed">
                Programmez les sessions (normale ou spéciale), les types de demande qu'elles
                couvrent (indicatif) et leurs dates. Ouvrez ou fermez une session pour contrôler
                si de nouveaux dossiers peuvent y être déposés — un dépôt exige au moins une
                session ouverte.
              </p>
            </div>
            <Bouton
              variante="primary"
              taille="sm"
              className="shrink-0"
              icone={<IconePlus className="w-4 h-4" />}
              onClick={() => setModale({ section: 'session' })}
            >
              Programmer une session
            </Bouton>
          </div>
          <ListeSessions revision={revision} onChangement={rafraichir} />
        </Carte>
      </div>

      <Carte className="p-5 bg-sable-100 border-sable-200">
        <div className="flex items-start gap-3">
          <IconeAdmin className="w-6 h-6 text-burkina-vert mt-0.5 shrink-0" />
          <div className="text-sm text-encre-claire">
            <span className="font-semibold text-encre">Astuce :</span> toutes les actions
            d'administration sont tracées dans le journal d'audit immuable (cahier §6.3.2).
          </div>
        </div>
      </Carte>

      {modale && (
        <ModaleFormulaire
          section={modale.section}
          onFermer={() => setModale(null)}
          onSuccess={() => {
            setModale(null);
            rafraichir();
          }}
        />
      )}
    </div>
  );
}

// -----------------------------------------------------------------------------
// Squelette commun à chaque section : titre, description, bouton, contenu.
// -----------------------------------------------------------------------------
function SectionAdmin({
  titre,
  description,
  actionLabel,
  onAjouter,
  children,
}: {
  titre: string;
  description: string;
  actionLabel: string;
  onAjouter: () => void;
  children: React.ReactNode;
}) {
  return (
    <Carte className="p-6">
      <h2 className="font-semibold text-encre text-lg">{titre}</h2>
      <p className="text-sm text-encre-claire mt-2 mb-4 leading-relaxed">{description}</p>
      <div className="mb-4">{children}</div>
      <Bouton
        variante="secondary"
        taille="sm"
        icone={<IconePlus className="w-4 h-4" />}
        onClick={onAjouter}
      >
        {actionLabel}
      </Bouton>
    </Carte>
  );
}

// -----------------------------------------------------------------------------
// Listes par section (chacune fait son propre GET au montage / à chaque
// changement de "revision").
// -----------------------------------------------------------------------------
function ListeCriteres({
  revision,
  onChangement,
}: {
  revision: number;
  onChangement: () => void;
}) {
  const [items, setItems] = useState<any[]>([]);
  useEffect(() => {
    apiClient.get(ENDPOINTS.criteres).then((r) => setItems(r.data)).catch(() => setItems([]));
  }, [revision]);

  async function supprimer(id: number) {
    if (!confirm('Supprimer ce critère ?')) return;
    await apiClient.delete(ENDPOINTS.critereParId(id));
    onChangement();
  }

  if (items.length === 0) {
    return <p className="text-xs text-encre-claire italic">Aucun critère enregistré.</p>;
  }
  return (
    <ul className="text-sm divide-y divide-sable-100 border border-sable-100 rounded-md">
      {items.map((c) => (
        <li key={c.idCritereEligibilite} className="px-3 py-2 flex items-center justify-between gap-2">
          <div className="min-w-0">
            <div className="font-medium text-encre truncate">{c.libelle}</div>
            <div className="text-xs text-encre-claire">
              {c.niveau} · {c.libelleTypeDemande ?? '—'}
            </div>
          </div>
          <button
            onClick={() => supprimer(c.idCritereEligibilite)}
            className="text-burkina-rouge hover:bg-red-50 p-1 rounded"
            aria-label="Supprimer"
            title="Supprimer"
          >
            <IconePoubelle className="w-4 h-4" />
          </button>
        </li>
      ))}
    </ul>
  );
}

function ListeTarifs({
  revision,
  onChangement,
}: {
  revision: number;
  onChangement: () => void;
}) {
  const [items, setItems] = useState<any[]>([]);
  useEffect(() => {
    apiClient.get(ENDPOINTS.fraisAnalyse).then((r) => setItems(r.data)).catch(() => setItems([]));
  }, [revision]);

  async function supprimer(id: number) {
    if (!confirm('Supprimer ce tarif ?')) return;
    await apiClient.delete(ENDPOINTS.fraisAnalyseParId(id));
    onChangement();
  }

  if (items.length === 0) {
    return <p className="text-xs text-encre-claire italic">Aucun tarif enregistré.</p>;
  }
  return (
    <ul className="text-sm divide-y divide-sable-100 border border-sable-100 rounded-md">
      {items.map((f) => (
        <li key={f.idFraisAnalyse} className="px-3 py-2 flex items-center justify-between gap-2">
          <div className="min-w-0">
            <div className="font-medium text-encre truncate">
              {Number(f.montant).toLocaleString('fr-FR')} FCFA — {f.libelleTypeDemande ?? '—'}
            </div>
            <div className="text-xs text-encre-claire">
              Depuis le {f.dateEntreeVigueur}
            </div>
          </div>
          <button
            onClick={() => supprimer(f.idFraisAnalyse)}
            className="text-burkina-rouge hover:bg-red-50 p-1 rounded"
            aria-label="Supprimer"
            title="Supprimer"
          >
            <IconePoubelle className="w-4 h-4" />
          </button>
        </li>
      ))}
    </ul>
  );
}

function ListeTypesDemande({ revision }: { revision: number }) {
  const [items, setItems] = useState<any[]>([]);
  useEffect(() => {
    apiClient.get(ENDPOINTS.typesDemande).then((r) => setItems(r.data)).catch(() => setItems([]));
  }, [revision]);
  if (items.length === 0) {
    return <p className="text-xs text-encre-claire italic">Aucun type enregistré.</p>;
  }
  return (
    <ul className="text-sm divide-y divide-sable-100 border border-sable-100 rounded-md">
      {items.map((t) => (
        <li key={t.idTypeDemande} className="px-3 py-2 text-encre">
          {t.libelleTypeDemande}
        </li>
      ))}
    </ul>
  );
}

function ListeDomaines({ revision }: { revision: number }) {
  const [items, setItems] = useState<any[]>([]);
  useEffect(() => {
    apiClient.get(ENDPOINTS.typesRecherche).then((r) => setItems(r.data)).catch(() => setItems([]));
  }, [revision]);
  if (items.length === 0) {
    return <p className="text-xs text-encre-claire italic">Aucun domaine enregistré.</p>;
  }
  return (
    <ul className="text-sm divide-y divide-sable-100 border border-sable-100 rounded-md">
      {items.map((d) => (
        <li key={d.idTypeRecherche} className="px-3 py-2 text-encre">
          {d.libelleTypeRecherche}
        </li>
      ))}
    </ul>
  );
}

function ListeCommissaires({
  revision,
  onChangement,
}: {
  revision: number;
  onChangement: () => void;
}) {
  const [items, setItems] = useState<any[]>([]);
  useEffect(() => {
    apiClient
      .get(ENDPOINTS.commissairesExperts)
      .then((r) => setItems(r.data?.data ?? r.data))
      .catch(() => setItems([]));
  }, [revision]);

  async function basculerStatut(item: any) {
    if (!confirm(item.actif ? 'Désactiver ce commissaire ?' : 'Activer ce commissaire ?')) return;
    await apiClient.patch(item.actif ? ENDPOINTS.commissaireExpertDesactiver(item.id) : ENDPOINTS.commissaireExpertActiver(item.id));
    onChangement();
  }

  async function supprimer(id: number) {
    if (!confirm('Supprimer ce commissaire ?')) return;
    await apiClient.delete(ENDPOINTS.commissaireExpertParId(id));
    onChangement();
  }

  if (items.length === 0) {
    return <p className="text-xs text-encre-claire italic">Aucun commissaire enregistré.</p>;
  }

  return (
    <ul className="text-sm divide-y divide-sable-100 border border-sable-100 rounded-md">
      {items.map((c) => (
        <li key={c.id} className="px-3 py-3 flex flex-col gap-2">
          <div className="flex items-start justify-between gap-3">
            <div className="min-w-0">
              <div className="font-medium text-encre">Commissaire #{c.id}</div>
              <div className="text-xs text-encre-claire mt-1">
                {c.specialite ?? '—'} · {c.diplomes ?? 'Aucun diplôme renseigné'}
              </div>
              <div className="text-xs text-encre-claire mt-1">
                Expérience: {c.experienceAnnees ?? 0} an(s) ·{' '}
                <span className={c.actif ? 'text-emerald-700' : 'text-burkina-rouge'}>
                  {c.actif ? 'Actif' : 'Inactif'}
                </span>
              </div>
            </div>
            <button
              onClick={() => supprimer(c.id)}
              className="text-burkina-rouge hover:bg-red-50 p-1 rounded"
              aria-label="Supprimer"
              title="Supprimer"
            >
              <IconePoubelle className="w-4 h-4" />
            </button>
          </div>
          <div className="flex gap-2">
            <Bouton variante="secondary" taille="sm" onClick={() => basculerStatut(c)}>
              {c.actif ? 'Désactiver' : 'Activer'}
            </Bouton>
          </div>
        </li>
      ))}
    </ul>
  );
}

function ListeSessions({
  revision,
  onChangement,
}: {
  revision: number;
  onChangement: () => void;
}) {
  const [items, setItems] = useState<any[]>([]);
  const [enCours, setEnCours] = useState<number | null>(null);

  useEffect(() => {
    apiClient.get(ENDPOINTS.sessions).then((r) => setItems(r.data)).catch(() => setItems([]));
  }, [revision]);

  async function basculerEtat(session: any) {
    const nouvelEtat = session.etatSession === 'OUVERT' ? 'FERME' : 'OUVERT';
    if (!confirm(
      nouvelEtat === 'FERME'
        ? `Fermer la session « ${session.libelleSession} » ? Plus aucun dossier ne pourra y être déposé.`
        : `Ouvrir la session « ${session.libelleSession} » pour de nouveaux dépôts ?`,
    )) return;
    setEnCours(session.idSession);
    try {
      // On renvoie l'objet complet (juste l'état modifié) : le backend
      // remplace intégralement l'entité à la mise à jour.
      await apiClient.put(ENDPOINTS.sessionParId(session.idSession), {
        ...session,
        etatSession: nouvelEtat,
      });
      onChangement();
    } finally {
      setEnCours(null);
    }
  }

  if (items.length === 0) {
    return <p className="text-xs text-encre-claire italic">Aucune session enregistrée.</p>;
  }
  return (
    <ul className="text-sm divide-y divide-sable-100 border border-sable-100 rounded-md">
      {items.map((s) => (
        <li key={s.idSession} className="px-3 py-2 flex items-center justify-between gap-2">
          <div className="min-w-0">
            <div className="font-medium text-encre truncate">
              {s.libelleSession}
              {s.typeSession?.libelleTypeSession && (
                <span className="ml-2 text-xs font-normal text-encre-claire">
                  ({s.typeSession.libelleTypeSession})
                </span>
              )}
            </div>
            <div className="text-xs text-encre-claire">
              {s.dateOuvertureString ?? s.dateOuverture} → {s.dateFermetureString ?? s.dateFermeture}
            </div>
            {s.typesDemandeCouverts && s.typesDemandeCouverts.length > 0 && (
              <div className="flex flex-wrap gap-1 mt-1">
                {s.typesDemandeCouverts.map((t: any) => (
                  <span
                    key={t.idTypeDemande}
                    className="px-1.5 py-0.5 rounded text-[10px] font-medium bg-sable-100 text-encre-claire border border-sable-200"
                  >
                    {t.libelleTypeDemande}
                  </span>
                ))}
              </div>
            )}
          </div>
          <div className="flex items-center gap-2 shrink-0">
            <span
              className={[
                'px-2 py-0.5 rounded text-xs font-medium border',
                s.etatSession === 'OUVERT'
                  ? 'bg-emerald-50 text-emerald-700 border-emerald-200'
                  : 'bg-sable-100 text-sable-500 border-sable-200',
              ].join(' ')}
            >
              {s.etatSession === 'OUVERT' ? 'Ouverte' : 'Fermée'}
            </span>
            <Bouton
              variante="secondary"
              taille="sm"
              disabled={enCours === s.idSession}
              onClick={() => basculerEtat(s)}
            >
              {s.etatSession === 'OUVERT' ? 'Fermer' : 'Ouvrir'}
            </Bouton>
          </div>
        </li>
      ))}
    </ul>
  );
}

// -----------------------------------------------------------------------------
// Modale formulaire générique : sélectionne le formulaire selon la section.
// -----------------------------------------------------------------------------
function ModaleFormulaire({
  section,
  onFermer,
  onSuccess,
}: {
  section: SectionId;
  onFermer: () => void;
  onSuccess: () => void;
}) {
  return (
    <div
      role="dialog"
      aria-modal="true"
      className="fixed inset-0 z-50 flex items-center justify-center bg-encre/60 p-4 animate-fade-in"
    >
      <Carte className="max-w-lg w-full p-6 bg-white">
        {section === 'critere' && (
          <FormulaireCritere onSuccess={onSuccess} onFermer={onFermer} />
        )}
        {section === 'tarif' && (
          <FormulaireTarif onSuccess={onSuccess} onFermer={onFermer} />
        )}
        {section === 'type-demande' && (
          <FormulaireTypeDemande onSuccess={onSuccess} onFermer={onFermer} />
        )}
        {section === 'domaine' && (
          <FormulaireDomaine onSuccess={onSuccess} onFermer={onFermer} />
        )}
        {section === 'commissaire' && (
          <FormulaireCommissaire onSuccess={onSuccess} onFermer={onFermer} />
        )}
        {section === 'session' && (
          <FormulaireSession onSuccess={onSuccess} onFermer={onFermer} />
        )}
      </Carte>
    </div>
  );
}

// -----------------------------------------------------------------------------
// Formulaires par section. Chacun :
//   - charge les options dépendantes (types de demande pour critère / tarif)
//   - construit le body
//   - POST l'endpoint approprié
//   - appelle onSuccess en cas de 2xx
// -----------------------------------------------------------------------------
function FormulaireCritere({ onSuccess, onFermer }: { onSuccess: () => void; onFermer: () => void }) {
  const [types, setTypes] = useState<any[]>([]);
  const [libelle, setLibelle] = useState('');
  const [categorie, setCategorie] = useState('');
  const [niveau, setNiveau] = useState<'OBLIGATOIRE' | 'RECOMMANDE' | 'INFORMATIF'>('OBLIGATOIRE');
  const [idTypeDemande, setIdTypeDemande] = useState<number | ''>('');
  const [dateEntreeVigueur, setDate] = useState(new Date().toISOString().slice(0, 10));
  const [erreur, setErreur] = useState<string | null>(null);
  const [encours, setEnCours] = useState(false);

  useEffect(() => {
    apiClient.get(ENDPOINTS.typesDemande).then((r) => setTypes(r.data));
  }, []);

  async function soumettre() {
    setErreur(null);
    if (!libelle.trim() || !idTypeDemande) {
      setErreur('Libellé et type de demande obligatoires.');
      return;
    }
    setEnCours(true);
    try {
      await apiClient.post(ENDPOINTS.criteres, {
        libelle: libelle.trim(),
        categorie: categorie.trim() || null,
        niveau,
        idTypeDemande,
        dateEntreeVigueur,
        actif: true,
      });
      onSuccess();
    } catch (e: any) {
      setErreur(e.response?.data?.message ?? e.message);
    } finally {
      setEnCours(false);
    }
  }

  return (
    <>
      <h2 className="text-xl font-bold text-encre mb-4">Ajouter un critère d'éligibilité</h2>
      <div className="space-y-3">
        <Champ label="Libellé *" value={libelle} onChange={setLibelle} placeholder="Ex. : Diplôme du responsable requis" />
        <Champ label="Catégorie" value={categorie} onChange={setCategorie} placeholder="PIECE, QUALIFICATION…" />
        <ChampSelect
          label="Niveau *"
          value={niveau}
          onChange={(v) => setNiveau(v as any)}
          options={[
            { value: 'OBLIGATOIRE', label: 'OBLIGATOIRE (bloque la soumission)' },
            { value: 'RECOMMANDE', label: 'RECOMMANDE (avertissement)' },
            { value: 'INFORMATIF', label: 'INFORMATIF (note)' },
          ]}
        />
        <ChampSelect
          label="Type de demande *"
          value={idTypeDemande === '' ? '' : String(idTypeDemande)}
          onChange={(v) => setIdTypeDemande(v ? Number(v) : '')}
          options={[
            { value: '', label: '— Choisir —' },
            ...types.map((t) => ({ value: String(t.idTypeDemande), label: t.libelleTypeDemande })),
          ]}
        />
        <Champ label="Date d'entrée en vigueur" value={dateEntreeVigueur} onChange={setDate} type="date" />
      </div>
      <Pied erreur={erreur} encours={encours} onFermer={onFermer} onSoumettre={soumettre} />
    </>
  );
}

function FormulaireTarif({ onSuccess, onFermer }: { onSuccess: () => void; onFermer: () => void }) {
  const [types, setTypes] = useState<any[]>([]);
  const [montant, setMontant] = useState('50000');
  const [idTypeDemande, setIdTypeDemande] = useState<number | ''>('');
  const [dateEntreeVigueur, setDate] = useState(new Date().toISOString().slice(0, 10));
  const [erreur, setErreur] = useState<string | null>(null);
  const [encours, setEnCours] = useState(false);

  useEffect(() => {
    apiClient.get(ENDPOINTS.typesDemande).then((r) => setTypes(r.data));
  }, []);

  async function soumettre() {
    setErreur(null);
    if (!montant || !idTypeDemande) {
      setErreur('Montant et type de demande obligatoires.');
      return;
    }
    setEnCours(true);
    try {
      await apiClient.post(ENDPOINTS.fraisAnalyse, {
        montant: Number(montant),
        idTypeDemande,
        dateEntreeVigueur,
      });
      onSuccess();
    } catch (e: any) {
      setErreur(e.response?.data?.message ?? e.message);
    } finally {
      setEnCours(false);
    }
  }

  return (
    <>
      <h2 className="text-xl font-bold text-encre mb-4">Ajouter un tarif</h2>
      <div className="space-y-3">
        <Champ label="Montant (FCFA) *" value={montant} onChange={setMontant} type="number" />
        <ChampSelect
          label="Type de demande *"
          value={idTypeDemande === '' ? '' : String(idTypeDemande)}
          onChange={(v) => setIdTypeDemande(v ? Number(v) : '')}
          options={[
            { value: '', label: '— Choisir —' },
            ...types.map((t) => ({ value: String(t.idTypeDemande), label: t.libelleTypeDemande })),
          ]}
        />
        <Champ label="Date d'entrée en vigueur" value={dateEntreeVigueur} onChange={setDate} type="date" />
      </div>
      <Pied erreur={erreur} encours={encours} onFermer={onFermer} onSoumettre={soumettre} />
    </>
  );
}

function FormulaireTypeDemande({ onSuccess, onFermer }: { onSuccess: () => void; onFermer: () => void }) {
  const [libelle, setLibelle] = useState('');
  const [erreur, setErreur] = useState<string | null>(null);
  const [encours, setEnCours] = useState(false);

  async function soumettre() {
    setErreur(null);
    if (!libelle.trim()) {
      setErreur('Libellé obligatoire.');
      return;
    }
    setEnCours(true);
    try {
      await apiClient.post(ENDPOINTS.typesDemande, { libelleTypeDemande: libelle.trim() });
      onSuccess();
    } catch (e: any) {
      setErreur(e.response?.data?.message ?? e.message);
    } finally {
      setEnCours(false);
    }
  }

  return (
    <>
      <h2 className="text-xl font-bold text-encre mb-4">Ajouter un type de demande</h2>
      <Champ label="Libellé *" value={libelle} onChange={setLibelle} placeholder="Ex. : Renouvellement d'accréditation" />
      <Pied erreur={erreur} encours={encours} onFermer={onFermer} onSoumettre={soumettre} />
    </>
  );
}

function FormulaireDomaine({ onSuccess, onFermer }: { onSuccess: () => void; onFermer: () => void }) {
  const [libelle, setLibelle] = useState('');
  const [erreur, setErreur] = useState<string | null>(null);
  const [encours, setEnCours] = useState(false);

  async function soumettre() {
    setErreur(null);
    if (!libelle.trim()) {
      setErreur('Libellé obligatoire.');
      return;
    }
    setEnCours(true);
    try {
      await apiClient.post(ENDPOINTS.typesRecherche, { libelleTypeRecherche: libelle.trim() });
      onSuccess();
    } catch (e: any) {
      setErreur(e.response?.data?.message ?? e.message);
    } finally {
      setEnCours(false);
    }
  }

  return (
    <>
      <h2 className="text-xl font-bold text-encre mb-4">Ajouter un domaine de recherche</h2>
      <Champ label="Libellé *" value={libelle} onChange={setLibelle} placeholder="Ex. : Sciences environnementales" />
      <Pied erreur={erreur} encours={encours} onFermer={onFermer} onSoumettre={soumettre} />
    </>
  );
}

function FormulaireCommissaire({ onSuccess, onFermer }: { onSuccess: () => void; onFermer: () => void }) {
  const [idUtilisateur, setIdUtilisateur] = useState('');
  const [specialite, setSpecialite] = useState('');
  const [diplomes, setDiplomes] = useState('');
  const [experienceAnnees, setExperienceAnnees] = useState('');
  const [actif, setActif] = useState(true);
  const [erreur, setErreur] = useState<string | null>(null);
  const [encours, setEnCours] = useState(false);

  async function soumettre() {
    setErreur(null);
    if (!idUtilisateur.trim() || !specialite.trim()) {
      setErreur('L’identifiant utilisateur et la spécialité sont obligatoires.');
      return;
    }
    setEnCours(true);
    try {
      await apiClient.post(ENDPOINTS.commissairesExperts, {
        id: Number(idUtilisateur),
        specialite: specialite.trim(),
        diplomes: diplomes.trim() || null,
        experienceAnnees: experienceAnnees ? Number(experienceAnnees) : null,
        actif,
      });
      onSuccess();
    } catch (e: any) {
      setErreur(e.response?.data?.message ?? e.message);
    } finally {
      setEnCours(false);
    }
  }

  return (
    <>
      <h2 className="text-xl font-bold text-encre mb-4">Ajouter un commissaire expert</h2>
      <p className="text-sm text-encre-claire mb-4">
        L’identifiant doit correspondre à un utilisateur existant dans la plateforme.
      </p>
      <div className="space-y-3">
        <Champ label="ID utilisateur *" value={idUtilisateur} onChange={setIdUtilisateur} type="number" placeholder="Ex. : 100000001" />
        <Champ label="Spécialité *" value={specialite} onChange={setSpecialite} placeholder="Ex. : Informatique" />
        <Champ label="Diplômes" value={diplomes} onChange={setDiplomes} placeholder="Ex. : Doctorat, Ingénieur" />
        <Champ label="Expérience (années)" value={experienceAnnees} onChange={setExperienceAnnees} type="number" placeholder="Ex. : 8" />
        <label className="flex items-center gap-2 text-sm text-encre">
          <input type="checkbox" checked={actif} onChange={(e) => setActif(e.target.checked)} />
          Actif dès création
        </label>
      </div>
      <Pied erreur={erreur} encours={encours} onFermer={onFermer} onSoumettre={soumettre} />
    </>
  );
}

function FormulaireSession({ onSuccess, onFermer }: { onSuccess: () => void; onFermer: () => void }) {
  const [typesSession, setTypesSession] = useState<any[]>([]);
  const [typesDemande, setTypesDemande] = useState<any[]>([]);
  const [annees, setAnnees] = useState<any[]>([]);
  const [libelle, setLibelle] = useState('');
  const [idTypeSession, setIdTypeSession] = useState<number | ''>('');
  const [idsTypeDemande, setIdsTypeDemande] = useState<number[]>([]);
  const [dateOuverture, setDateOuverture] = useState(new Date().toISOString().slice(0, 10));
  const [dateFermeture, setDateFermeture] = useState('');
  const [erreur, setErreur] = useState<string | null>(null);
  const [encours, setEnCours] = useState(false);

  useEffect(() => {
    apiClient.get(ENDPOINTS.typeSessions).then((r) => setTypesSession(r.data)).catch(() => setTypesSession([]));
    apiClient.get(ENDPOINTS.typesDemande).then((r) => setTypesDemande(r.data)).catch(() => setTypesDemande([]));
    apiClient.get(ENDPOINTS.annees).then((r) => setAnnees(r.data)).catch(() => setAnnees([]));
  }, []);

  function basculerTypeDemande(id: number) {
    setIdsTypeDemande((prev) =>
      prev.includes(id) ? prev.filter((x) => x !== id) : [...prev, id],
    );
  }

  async function soumettre() {
    setErreur(null);
    if (!libelle.trim() || !dateFermeture) {
      setErreur('Libellé et date de fin obligatoires.');
      return;
    }
    const annee = annees.find((a) => a.libelleAnnee === String(new Date(dateOuverture).getFullYear())) ?? annees[0];
    if (!annee) {
      setErreur("Aucune année administrative n'est configurée.");
      return;
    }
    setEnCours(true);
    try {
      await apiClient.post(ENDPOINTS.sessions, {
        libelleSession: libelle.trim(),
        descriptionSession: null,
        dateOuverture,
        dateFermeture,
        annee: { idAnnee: annee.idAnnee },
        etatSession: 'OUVERT',
        typeSession: idTypeSession ? { idTypeSession } : null,
        typesDemandeCouverts: idsTypeDemande.map((id) => ({ idTypeDemande: id })),
      });
      onSuccess();
    } catch (e: any) {
      setErreur(e.response?.data?.message ?? e.message);
    } finally {
      setEnCours(false);
    }
  }

  return (
    <>
      <h2 className="text-xl font-bold text-encre mb-4">Programmer une session</h2>
      <div className="space-y-3">
        <Champ label="Libellé *" value={libelle} onChange={setLibelle} placeholder="Ex. : Session normale 2027" />
        <ChampSelect
          label="Type de session"
          value={idTypeSession === '' ? '' : String(idTypeSession)}
          onChange={(v) => setIdTypeSession(v ? Number(v) : '')}
          options={[
            { value: '', label: '— Non précisé —' },
            ...typesSession.map((t) => ({ value: String(t.idTypeSession), label: t.libelleTypeSession })),
          ]}
        />
        <div>
          <span className="block text-sm font-medium text-encre mb-1">
            Types de demande couverts (indicatif)
          </span>
          <div className="flex flex-wrap gap-2">
            {typesDemande.map((t) => (
              <label
                key={t.idTypeDemande}
                className="flex items-center gap-1.5 text-xs px-2 py-1 rounded border border-sable-200 cursor-pointer"
              >
                <input
                  type="checkbox"
                  checked={idsTypeDemande.includes(t.idTypeDemande)}
                  onChange={() => basculerTypeDemande(t.idTypeDemande)}
                />
                {t.libelleTypeDemande}
              </label>
            ))}
          </div>
        </div>
        <div className="grid grid-cols-2 gap-3">
          <Champ label="Date d'ouverture *" value={dateOuverture} onChange={setDateOuverture} type="date" />
          <Champ label="Date de fermeture *" value={dateFermeture} onChange={setDateFermeture} type="date" />
        </div>
      </div>
      <Pied erreur={erreur} encours={encours} onFermer={onFermer} onSoumettre={soumettre} />
    </>
  );
}

// -----------------------------------------------------------------------------
// Champs UI réutilisables, locaux à PageAdmin pour rester groupé.
// -----------------------------------------------------------------------------
function Champ({
  label,
  value,
  onChange,
  placeholder,
  type = 'text',
}: {
  label: string;
  value: string;
  onChange: (v: string) => void;
  placeholder?: string;
  type?: string;
}) {
  return (
    <label className="block">
      <span className="block text-sm font-medium text-encre mb-1">{label}</span>
      <input
        type={type}
        value={value}
        onChange={(e) => onChange(e.target.value)}
        placeholder={placeholder}
        className="w-full px-3 py-2 rounded-lg border border-sable-300 focus:border-burkina-vert focus:ring-2 focus:ring-burkina-vert/20"
      />
    </label>
  );
}

function ChampSelect({
  label,
  value,
  onChange,
  options,
}: {
  label: string;
  value: string;
  onChange: (v: string) => void;
  options: { value: string; label: string }[];
}) {
  return (
    <label className="block">
      <span className="block text-sm font-medium text-encre mb-1">{label}</span>
      <select
        value={value}
        onChange={(e) => onChange(e.target.value)}
        className="w-full px-3 py-2 rounded-lg border border-sable-300 focus:border-burkina-vert focus:ring-2 focus:ring-burkina-vert/20 bg-white"
      >
        {options.map((o) => (
          <option key={o.value} value={o.value}>{o.label}</option>
        ))}
      </select>
    </label>
  );
}

function Pied({
  erreur,
  encours,
  onFermer,
  onSoumettre,
}: {
  erreur: string | null;
  encours: boolean;
  onFermer: () => void;
  onSoumettre: () => void;
}) {
  return (
    <>
      {erreur && (
        <div className="mt-3 text-sm text-burkina-rouge bg-red-50 border border-red-200 rounded p-2">
          ❌ {erreur}
        </div>
      )}
      <div className="flex justify-end gap-2 mt-5">
        <Bouton variante="ghost" onClick={onFermer}>Annuler</Bouton>
        <Bouton variante="primary" onClick={onSoumettre} disabled={encours}>
          {encours ? 'Enregistrement…' : 'Enregistrer'}
        </Bouton>
      </div>
    </>
  );
}
