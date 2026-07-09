import { useState } from 'react';
import type { ReactNode } from 'react';
import { ProfilPromoteur, EntreeCv } from '../types';
import { Champ, Selecteur, ChampZone } from './Champs';
import Bouton from '../../../components/Bouton';
import {
  IconeAgent,
  IconeEmail,
  IconeTelephone,
  IconeCalendrier,
  IconeGlobe,
  IconeEtoile,
  IconeDiplome,
  IconeBadge,
  IconeCartable,
  IconeCrayon,
  IconePoubelle,
} from '../../../components/Icone';

export default function Etape4Promoteur({
  valeur,
  onChange,
}: {
  valeur: ProfilPromoteur;
  onChange: (v: ProfilPromoteur) => void;
}) {
  function set<K extends keyof ProfilPromoteur>(cle: K, v: ProfilPromoteur[K]) {
    onChange({ ...valeur, [cle]: v });
  }

  return (
    <div className="space-y-8">

      {/* Bandeau d'accueil motivant */}
      <div className="rounded-xl bg-gradient-to-r from-emerald-700 to-burkina-vert p-5 text-white">
        <div className="flex items-start gap-4">
          <div className="w-12 h-12 rounded-lg bg-white/20 flex items-center justify-center shrink-0">
            <IconeAgent className="w-7 h-7 text-white" />
          </div>
          <div>
            <h2 className="font-bold text-lg">Parlez-nous de vous</h2>
            <p className="text-emerald-100 text-sm mt-0.5 leading-relaxed">
              Ces informations permettent à la DGRI d'identifier le porteur du projet
              et d'évaluer son profil. Complétez chaque section avec soin.
            </p>
          </div>
        </div>
      </div>

      <div>
        <h2 className="font-semibold text-encre text-lg">Informations personnelles</h2>
        <p className="text-sm text-encre-claire mt-0.5">
          Renseignez les coordonnées du porteur du projet.
        </p>
      </div>

      <div className="grid sm:grid-cols-2 gap-4">
        <Champ
          label="Nom"
          obligatoire
          icone={<IconeAgent className="w-4 h-4" />}
          valeur={valeur.nom}
          onChange={(v) => set('nom', v)}
        />
        <Champ
          label="Prénom"
          obligatoire
          icone={<IconeAgent className="w-4 h-4" />}
          valeur={valeur.prenom}
          onChange={(v) => set('prenom', v)}
        />
        <div>
          <Champ
            label="Email Gmail personnel"
            type="email"
            obligatoire
            icone={<IconeEmail className="w-4 h-4" />}
            valeur={valeur.email}
            onChange={(v) => set('email', v)}
          />
          {valeur.email && !valeur.email.toLowerCase().endsWith('@gmail.com') && (
            <p className="text-xs text-amber-600 mt-1">
              ⚠️ Adresse Gmail requise (ex : votrenom@gmail.com). Les notifications et
              l'arrêté d'accréditation seront envoyés à cette adresse.
            </p>
          )}
        </div>
        <Champ
          label="Téléphone"
          obligatoire
          icone={<IconeTelephone className="w-4 h-4" />}
          valeur={valeur.telephone}
          onChange={(v) => set('telephone', v)}
        />
        <Champ
          label="Grade / titre"
          icone={<IconeEtoile className="w-4 h-4" />}
          valeur={valeur.grade}
          onChange={(v) => set('grade', v)}
          placeholder="Pr / Dr / Mr / Mme"
        />
        <Champ
          label="Nationalité"
          obligatoire
          icone={<IconeGlobe className="w-4 h-4" />}
          valeur={valeur.nationalite}
          onChange={(v) => set('nationalite', v)}
        />
        <Champ
          label="Date de naissance"
          type="date"
          obligatoire
          icone={<IconeCalendrier className="w-4 h-4" />}
          valeur={valeur.dateNaissance}
          onChange={(v) => set('dateNaissance', v)}
        />
        <Selecteur
          label="Type de promoteur"
          obligatoire
          valeur={valeur.typePromoteur}
          onChange={(v) => set('typePromoteur', v as any)}
          options={[
            { value: 'PHYSIQUE', label: 'Personne physique' },
            { value: 'MORALE', label: 'Personne morale' },
          ]}
        />
      </div>

      <SectionCv
        titre="Formations / Diplômes"
        icone={<IconeDiplome className="w-5 h-5 text-burkina-vert" />}
        entrees={valeur.formations}
        onChange={(v) => set('formations', v)}
        labelIntitule="Intitulé de la formation"
        labelOrganisme="Établissement d'enseignement"
      />
      <SectionCv
        titre="Certifications / Attestations"
        icone={<IconeBadge className="w-5 h-5 text-burkina-vert" />}
        entrees={valeur.certifications}
        onChange={(v) => set('certifications', v)}
        labelIntitule="Nom du certificat"
        labelOrganisme="Organisme de certification"
      />
      <SectionCv
        titre="Expérience professionnelle"
        icone={<IconeCartable className="w-5 h-5 text-burkina-vert" />}
        entrees={valeur.experiences}
        onChange={(v) => set('experiences', v)}
        labelIntitule="Intitulé du poste"
        labelOrganisme="Entreprise / organisation"
      />
    </div>
  );
}

function SectionCv({
  titre,
  icone,
  entrees,
  onChange,
  labelIntitule,
  labelOrganisme,
}: {
  titre: string;
  icone: ReactNode;
  entrees: EntreeCv[];
  onChange: (v: EntreeCv[]) => void;
  labelIntitule: string;
  labelOrganisme: string;
}) {
  const [editIdx, setEditIdx] = useState<number | null>(null);
  const [brouillon, setBrouillon] = useState<EntreeCv>({
    intitule: '', etablissement: '', dateDebut: '', dateFin: '', lieu: '', description: '',
  });

  function ouvrirAjout() {
    setEditIdx(-1);
    setBrouillon({ intitule: '', etablissement: '', dateDebut: '', dateFin: '', lieu: '', description: '' });
  }

  function ouvrirEdition(idx: number) {
    setEditIdx(idx);
    setBrouillon(entrees[idx]);
  }

  function enregistrer() {
    if (editIdx === -1) {
      onChange([...entrees, brouillon]);
    } else if (editIdx !== null) {
      onChange(entrees.map((e, i) => (i === editIdx ? brouillon : e)));
    }
    setEditIdx(null);
  }

  function supprimer(idx: number) {
    onChange(entrees.filter((_, i) => i !== idx));
  }

  return (
    <div className="border border-sable-200 rounded-xl overflow-hidden">
      <div className="flex items-center justify-between p-4 border-b border-sable-200 bg-sable-50/60">
        <div className="flex items-center gap-2">
          {icone}
          <span className="font-semibold text-encre text-sm uppercase tracking-wide">{titre}</span>
        </div>
        <Bouton taille="sm" icone={<IconeDiplome className="w-4 h-4" />} onClick={ouvrirAjout}>
          Ajouter
        </Bouton>
      </div>

      {entrees.length === 0 ? (
        <div className="p-5 text-sm text-encre-claire italic text-center">
          Aucune entrée — cliquez sur « Ajouter » pour en créer une.
        </div>
      ) : (
        <div className="overflow-x-auto">
          <table className="w-full text-sm">
            <thead className="text-xs text-encre-claire bg-sable-50/40">
              <tr>
                <th className="text-left p-3 font-medium">{labelIntitule}</th>
                <th className="text-left p-3 font-medium">{labelOrganisme}</th>
                <th className="text-left p-3 font-medium">Période</th>
                <th className="p-3 pr-4 text-right font-medium">Actions</th>
              </tr>
            </thead>
            <tbody>
              {entrees.map((e, i) => (
                <tr key={i} className="border-t border-sable-100 hover:bg-sable-50/30 transition-colors">
                  <td className="p-3 text-encre font-medium">{e.intitule}</td>
                  <td className="p-3 text-encre-claire">{e.etablissement}</td>
                  <td className="p-3 text-encre-claire text-xs">
                    {e.dateDebut} → {e.dateFin || 'Actuel'}
                  </td>
                  <td className="p-3 pr-4 text-right">
                    <div className="flex items-center justify-end gap-2">
                      <button
                        onClick={() => ouvrirEdition(i)}
                        className="text-blue-600 hover:text-blue-800 transition-colors"
                        aria-label="Modifier"
                      >
                        <IconeCrayon className="w-4 h-4" />
                      </button>
                      <button
                        onClick={() => supprimer(i)}
                        className="text-burkina-rouge hover:text-red-700 transition-colors"
                        aria-label="Supprimer"
                      >
                        <IconePoubelle className="w-4 h-4" />
                      </button>
                    </div>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}

      {editIdx !== null && (
        <div className="border-t border-sable-200 p-5 bg-white space-y-3">
          <Champ
            label={labelIntitule}
            obligatoire
            valeur={brouillon.intitule}
            onChange={(v) => setBrouillon({ ...brouillon, intitule: v })}
          />
          <Champ
            label={labelOrganisme}
            obligatoire
            valeur={brouillon.etablissement}
            onChange={(v) => setBrouillon({ ...brouillon, etablissement: v })}
          />
          <div className="grid sm:grid-cols-2 gap-3">
            <Champ
              label="Date de début"
              type="date"
              icone={<IconeCalendrier className="w-4 h-4" />}
              valeur={brouillon.dateDebut}
              onChange={(v) => setBrouillon({ ...brouillon, dateDebut: v })}
            />
            <Champ
              label="Date de fin (vide si actuel)"
              type="date"
              icone={<IconeCalendrier className="w-4 h-4" />}
              valeur={brouillon.dateFin}
              onChange={(v) => setBrouillon({ ...brouillon, dateFin: v })}
            />
          </div>
          <Champ
            label="Lieu"
            icone={<IconeGlobe className="w-4 h-4" />}
            valeur={brouillon.lieu}
            onChange={(v) => setBrouillon({ ...brouillon, lieu: v })}
            placeholder="ex : Ouagadougou"
          />
          <ChampZone
            label="Description / détails"
            valeur={brouillon.description}
            onChange={(v) => setBrouillon({ ...brouillon, description: v })}
          />
          <div className="flex gap-2 justify-end pt-1">
            <Bouton variante="ghost" taille="sm" onClick={() => setEditIdx(null)}>Annuler</Bouton>
            <Bouton taille="sm" onClick={enregistrer}>Enregistrer</Bouton>
          </div>
        </div>
      )}
    </div>
  );
}
