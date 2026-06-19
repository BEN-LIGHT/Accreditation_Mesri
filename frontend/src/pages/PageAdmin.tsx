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
type SectionId = 'critere' | 'tarif' | 'type-demande' | 'domaine';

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
