import { InfosEtablissement } from '../types';
import { Champ, Selecteur } from './Champs';

// Étape 1 : informations d'identité de l'établissement.
export default function Etape1Etablissement({
  valeur,
  onChange,
}: {
  valeur: InfosEtablissement;
  onChange: (v: InfosEtablissement) => void;
}) {
  function set<K extends keyof InfosEtablissement>(cle: K, v: InfosEtablissement[K]) {
    onChange({ ...valeur, [cle]: v });
  }

  return (
    <div className="space-y-6">
      <div>
        <h2 className="font-semibold text-encre text-lg">Identité de l'établissement</h2>
        <p className="text-sm text-encre-claire">
          Renseignez les informations administratives de l'établissement privé de recherche.
        </p>
      </div>

      <div className="grid sm:grid-cols-2 gap-4">
        <Champ label="Nom de l'établissement *" valeur={valeur.nomEtablissement}
               onChange={(v) => set('nomEtablissement', v)} />
        <Champ label="Sigle" valeur={valeur.sigle} onChange={(v) => set('sigle', v)} />

        <Selecteur
          label="Statut juridique *"
          valeur={valeur.statutJuridique}
          options={[
            { value: 'SARL', label: 'SARL — Société à responsabilité limitée' },
            { value: 'SA', label: 'SA — Société anonyme' },
            { value: 'EURL', label: 'EURL — Entreprise unipersonnelle' },
          ]}
          onChange={(v) => set('statutJuridique', v as any)}
        />
        <Champ label="Date de création *" type="date" valeur={valeur.dateCreation}
               onChange={(v) => set('dateCreation', v)} />

        <Champ label="Région *" valeur={valeur.region} onChange={(v) => set('region', v)}
               placeholder="ex : Centre, Hauts-Bassins…" />
        <Champ label="Province *" valeur={valeur.province} onChange={(v) => set('province', v)} />
        <Champ label="Commune *" valeur={valeur.commune} onChange={(v) => set('commune', v)} />
        <Champ label="Adresse" valeur={valeur.adresseEtablissement}
               onChange={(v) => set('adresseEtablissement', v)} />

        <Champ label="Téléphone *" valeur={valeur.telephoneEtablissement}
               onChange={(v) => set('telephoneEtablissement', v)} placeholder="+226 …" />
        <Champ label="Email *" type="email" valeur={valeur.emailEtablissement}
               onChange={(v) => set('emailEtablissement', v)} />
        <Champ label="Site web" valeur={valeur.siteWeb} onChange={(v) => set('siteWeb', v)}
               placeholder="https://…" />
      </div>
    </div>
  );
}
