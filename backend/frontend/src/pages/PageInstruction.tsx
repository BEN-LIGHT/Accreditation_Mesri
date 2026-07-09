import { useEffect, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { apiClient } from '../api/client';
import { ENDPOINTS } from '../api/endpoints';
import type { DemandeAccreditation, StatutDemande } from '../types/api';
import Carte from '../components/Carte';
import Bouton from '../components/Bouton';
import { BadgeStatut } from '../components/Badge';
import { IconeRecherche, IconeCheck } from '../components/Icone';

// Espace agent instructeur : file des dossiers + actions de workflow.
// Côté agent, on n'affiche JAMAIS les BROUILLON (ils appartiennent au promoteur
// tant qu'il ne les a pas soumis).
export default function PageInstruction() {
  const navigate = useNavigate();
  const [toutes, setToutes] = useState<DemandeAccreditation[]>([]);
  const [filtreStatut, setFiltreStatut] = useState<StatutDemande | ''>('');

  function recharger() {
    apiClient
      .get<DemandeAccreditation[]>(ENDPOINTS.demandes)
      .then((r) => setToutes(r.data));
  }

  useEffect(recharger, []);

  // Source de vérité côté agent : on exclut systématiquement les brouillons.
  // Le tableau "toutes" garde la liste brute pour les compteurs, mais
  // l'affichage et les filtres opèrent uniquement sur "demandes".
  const demandes = toutes.filter((d) => d.statutDemande !== 'BROUILLON');

  const filtrees = filtreStatut
    ? demandes.filter((d) => d.statutDemande === filtreStatut)
    : demandes;

  // Statistiques rapides pour le bandeau de tête.
  const compteurs: Record<string, number> = {
    soumises:      demandes.filter((d) => d.statutDemande === 'SOUMISE').length,
    instruction:   demandes.filter((d) => d.statutDemande === 'EN_INSTRUCTION').length,
    complements:   demandes.filter((d) => d.statutDemande === 'COMPLEMENTS_REQUIS').length,
    evaluation:    demandes.filter((d) => d.statutDemande === 'EN_EVALUATION').length,
    resultats:     demandes.filter((d) => d.statutDemande === 'RESULTATS_UPLOADES').length,
  };

  return (
    <div className="space-y-6">
      <div>
        <h1 className="text-3xl font-bold text-encre">Instruction des dossiers</h1>
        <p className="text-encre-claire mt-1">
          Espace réservé aux agents de la DGRI pour traiter les demandes d'accréditation.
        </p>
      </div>

      {/* Tuiles de comptage */}
      <div className="grid grid-cols-2 sm:grid-cols-5 gap-3">
        <Tuile titre="Soumises"          valeur={compteurs.soumises}    couleur="text-blue-700" />
        <Tuile titre="En instruction"    valeur={compteurs.instruction} couleur="text-indigo-700" />
        <Tuile titre="Compléments requis" valeur={compteurs.complements} couleur="text-amber-700" />
        <Tuile titre="En évaluation"     valeur={compteurs.evaluation}  couleur="text-purple-700" />
        <Tuile titre="Résultats à finaliser" valeur={compteurs.resultats} couleur="text-teal-700" />
      </div>

      {/* Filtre */}
      <Carte className="p-4">
        <label className="block text-sm font-medium text-encre mb-2">Filtrer par statut</label>
        <div className="relative">
          <IconeRecherche className="w-5 h-5 absolute left-3 top-1/2 -translate-y-1/2 text-encre-claire" />
          <select
            value={filtreStatut}
            onChange={(e) => setFiltreStatut(e.target.value as StatutDemande | '')}
            className="w-full sm:w-80 pl-10 pr-3 py-2.5 rounded-lg border border-sable-200 bg-sable-50 focus:bg-white focus:border-burkina-vert transition-colors"
          >
            <option value="">Tous statuts</option>
            <option value="SOUMISE">Soumises</option>
            <option value="EN_INSTRUCTION">En instruction</option>
            <option value="COMPLEMENTS_REQUIS">Compléments requis</option>
            <option value="EN_EVALUATION">En évaluation (hors plateforme)</option>
            <option value="RESULTATS_UPLOADES">Résultats à finaliser</option>
            <option value="ACCREDITEE">Accréditée</option>
            <option value="REJETEE">Rejetée</option>
          </select>
        </div>
      </Carte>

      {/* Liste des dossiers */}
      <div className="space-y-3">
        {filtrees.map((d) => (
          <DossierCarte
            key={d.idDemandeAccreditation}
            demande={d}
            onOuvrir={(id) => navigate(`/instruction/${id}`)}
          />
        ))}
        {filtrees.length === 0 && (
          <Carte className="p-10 text-center text-encre-claire">
            Aucun dossier ne correspond au filtre courant.
          </Carte>
        )}
      </div>
    </div>
  );
}

function Tuile({ titre, valeur, couleur }: { titre: string; valeur: number; couleur: string }) {
  return (
    <Carte className="p-4">
      <div className={`text-3xl font-bold ${couleur}`}>{valeur}</div>
      <div className="text-xs text-encre-claire mt-1">{titre}</div>
    </Carte>
  );
}

// Carte d'un dossier dans la file de l'agent.
// Action principale : "Démarrer l'instruction" → ouvre la page détail
// /instruction/:idDemande où l'agent voit toutes les infos + documents et
// peut valider ou rejeter avec popups dédiés.
function DossierCarte({
  demande,
  onOuvrir,
}: {
  demande: DemandeAccreditation;
  onOuvrir: (id: number) => void;
}) {
  const id = demande.idDemandeAccreditation;
  const statut = demande.statutDemande;

  // Libellé du bouton selon le statut : sémantique métier explicite pour
  // l'agent (ce qu'il va trouver derrière le clic).
  const libelleBouton =
    statut === 'SOUMISE'
      ? 'Démarrer l\'instruction'
      : statut === 'EN_INSTRUCTION'
      ? '📋 Reprendre l\'instruction'
      : '👁 Voir le dossier';

  return (
    <Carte className="p-5">
      <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-4">
        <div className="flex-1 min-w-0">
          <div className="flex items-center gap-3 mb-1">
            <span className="text-xs font-mono text-encre-claire">#{id}</span>
            <BadgeStatut statut={statut} />
            {demande.sessionAccreditation?.libelleSession && (
              <span className="text-xs text-encre-claire">
                Session : {demande.sessionAccreditation.libelleSession}
              </span>
            )}
          </div>
          <div className="font-semibold text-encre truncate">
            {demande.libelleDemande ?? 'Demande sans libellé'}
          </div>
          {demande.numeroAccreditation && (
            <div className="text-sm text-burkina-vert mt-1">
              Arrêté : {demande.numeroAccreditation}
            </div>
          )}
        </div>
        <div className="flex flex-wrap gap-2 shrink-0">
          <Bouton
            taille="sm"
            variante={statut === 'SOUMISE' ? 'primary' : 'secondary'}
            onClick={() => onOuvrir(id)}
          >
            {libelleBouton}
          </Bouton>
        </div>
      </div>
    </Carte>
  );
}
