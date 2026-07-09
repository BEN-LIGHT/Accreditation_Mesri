import { useEffect, useState } from 'react';
import { apiClient } from '../../../api/client';
import { ENDPOINTS } from '../../../api/endpoints';
import { DemandeMeta } from '../types';
import { Champ, ChampZone, Selecteur } from './Champs';

type Lookup = { id: number; libelle: string };

// Étape 2 : type de demande, type d'établissement, domaine.
// Les catalogues sont chargés depuis le backend (seedés en V3).
export default function Etape2Demande({
  valeur,
  onChange,
}: {
  valeur: DemandeMeta;
  onChange: (v: DemandeMeta) => void;
}) {
  const [typesDemande, setTypesDemande] = useState<Lookup[]>([]);
  const [typesEtab, setTypesEtab] = useState<Lookup[]>([]);
  const [domaines, setDomaines] = useState<Lookup[]>([]);

  useEffect(() => {
    Promise.all([
      apiClient.get<any[]>(ENDPOINTS.typesDemande),
      apiClient.get<any[]>(ENDPOINTS.typesEtablissement),
      apiClient.get<any[]>(ENDPOINTS.typesRecherche),
    ]).then(([td, te, tr]) => {
      setTypesDemande(td.data.map((x) => ({ id: x.idTypeDemande, libelle: x.libelleTypeDemande })));
      setTypesEtab(te.data.map((x) => ({ id: x.idTypeEtablissement, libelle: x.libelleTypeEtablissement })));
      setDomaines(tr.data.map((x) => ({ id: x.idTypeRecherche, libelle: x.libelleTypeRecherche })));
    }).catch(() => {/* en cas d'erreur, les listes restent vides */});
  }, []);

  function set<K extends keyof DemandeMeta>(cle: K, v: DemandeMeta[K]) {
    onChange({ ...valeur, [cle]: v });
  }

  return (
    <div className="space-y-6">
      <div>
        <h2 className="font-semibold text-encre text-lg">Type de demande & projet</h2>
        <p className="text-sm text-encre-claire">
          Précisez la nature de la demande et le domaine d'activité de l'établissement.
        </p>
      </div>

      <div className="grid sm:grid-cols-2 gap-4">
        <Selecteur
          label="Type de demande *"
          valeur={valeur.idTypeDemande === '' ? '' : valeur.idTypeDemande}
          onChange={(v) => set('idTypeDemande', v ? Number(v) : '')}
          options={typesDemande.map((t) => ({ value: t.id, label: t.libelle }))}
        />
        <Selecteur
          label="Type d'établissement *"
          valeur={valeur.idTypeEtablissement === '' ? '' : valeur.idTypeEtablissement}
          onChange={(v) => set('idTypeEtablissement', v ? Number(v) : '')}
          options={typesEtab.map((t) => ({ value: t.id, label: t.libelle }))}
        />
        <Selecteur
          label="Domaine de recherche *"
          valeur={valeur.idTypeRecherche === '' ? '' : valeur.idTypeRecherche}
          onChange={(v) => set('idTypeRecherche', v ? Number(v) : '')}
          options={domaines.map((t) => ({ value: t.id, label: t.libelle }))}
        />
      </div>

      <ChampZone
        label="Intitulé / résumé du projet d'établissement *"
        valeur={valeur.intituleProjet}
        onChange={(v) => set('intituleProjet', v)}
        placeholder="Décrivez en quelques lignes la mission et le projet scientifique de l'établissement."
        lignes={4}
      />
    </div>
  );
}
