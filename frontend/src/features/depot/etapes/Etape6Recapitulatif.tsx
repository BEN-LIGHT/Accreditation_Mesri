import { DossierAccreditation, Declarations } from '../types';
import { Case } from './Champs';

// Étape 6 : récapitulatif des informations + déclarations obligatoires.
export default function Etape6Recapitulatif({
  dossier,
  onChangeDeclarations,
}: {
  dossier: DossierAccreditation;
  onChangeDeclarations: (v: Declarations) => void;
}) {
  function set<K extends keyof Declarations>(cle: K, v: Declarations[K]) {
    onChangeDeclarations({ ...dossier.declarations, [cle]: v });
  }

  const nbPiecesFournies = dossier.pieces.filter((p) => p.fichier !== null).length;
  const nbPiecesTotal = dossier.pieces.length;

  return (
    <div className="space-y-6">
      <div>
        <h2 className="font-semibold text-encre text-lg">Vérification des informations</h2>
        <p className="text-sm text-encre-claire">
          Relisez votre dossier avant de le soumettre. Vous pouvez revenir aux étapes précédentes
          pour corriger.
        </p>
      </div>

      <Tableau>
        <Ligne titre="Établissement" valeur={dossier.etablissement.nomEtablissement || '—'} />
        <Ligne titre="Sigle"         valeur={dossier.etablissement.sigle || '—'} />
        <Ligne titre="Statut juridique" valeur={dossier.etablissement.statutJuridique || '—'} />
        <Ligne titre="Localisation"  valeur={[
          dossier.etablissement.region,
          dossier.etablissement.province,
          dossier.etablissement.commune,
        ].filter(Boolean).join(' · ') || '—'} />
        <Ligne titre="Email établissement" valeur={dossier.etablissement.emailEtablissement || '—'} />
        <Ligne titre="Téléphone"      valeur={dossier.etablissement.telephoneEtablissement || '—'} />
        <Ligne titre="Intitulé du projet" valeur={dossier.meta.intituleProjet || '—'} />
        <Ligne titre="Promoteur" valeur={
          dossier.promoteur.nom || dossier.promoteur.prenom
            ? `${dossier.promoteur.prenom} ${dossier.promoteur.nom}`.trim() +
              (dossier.promoteur.grade ? ` (${dossier.promoteur.grade})` : '')
            : '—'
        } />
        <Ligne titre="Email promoteur" valeur={dossier.promoteur.email || '—'} />
        <Ligne titre="Pièces jointes"  valeur={`${nbPiecesFournies} / ${nbPiecesTotal} fournies`} />
      </Tableau>

      {/* Déclarations obligatoires */}
      <div className="border border-emerald-200 rounded-lg p-4 bg-emerald-50/40 space-y-2">
        <div className="font-semibold text-encre">✅ Déclarations obligatoires</div>
        <Case
          label="Je certifie que toutes les informations fournies sont exactes et complètes."
          coche={dossier.declarations.informationsExactes}
          onChange={(v) => set('informationsExactes', v)}
        />
        <Case
          label="Ce dossier n'a pas déjà été déposé pour une autre demande d'accréditation en cours."
          coche={dossier.declarations.pasDejaDeposee}
          onChange={(v) => set('pasDejaDeposee', v)}
        />
        <Case
          label="Je reconnais avoir lu et accepté les conditions d'accréditation et les frais d'analyse."
          coche={dossier.declarations.conditionsAcceptees}
          onChange={(v) => set('conditionsAcceptees', v)}
        />
        {!(dossier.declarations.informationsExactes &&
          dossier.declarations.pasDejaDeposee &&
          dossier.declarations.conditionsAcceptees) && (
          <div className="text-sm text-burkina-rouge mt-2">
            ⚠️ Cochez toutes les cases pour pouvoir soumettre votre dossier.
          </div>
        )}
      </div>
    </div>
  );
}

function Tableau({ children }: { children: React.ReactNode }) {
  return (
    <div className="border border-sable-200 rounded-lg overflow-hidden">
      <table className="w-full text-sm">
        <tbody className="divide-y divide-sable-100">{children}</tbody>
      </table>
    </div>
  );
}

function Ligne({ titre, valeur }: { titre: string; valeur: string }) {
  return (
    <tr>
      <td className="bg-sable-50 px-3 py-2 font-medium text-encre w-1/3">{titre}</td>
      <td className="px-3 py-2 text-encre-claire">{valeur}</td>
    </tr>
  );
}
