import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { apiClient } from '../api/client';
import { ENDPOINTS } from '../api/endpoints';
import type {
  TableauDeBord,
  StatutDemande,
  SessionAccreditation,
} from '../types/api';
import { hasRole, ROLES, getUsername } from '../features/auth/keycloak';
import Carte from '../components/Carte';
import Bouton from '../components/Bouton';
import Badge, { BadgeStatut } from '../components/Badge';
import {
  IconePlus,
  IconeDocument,
  IconeAgent,
  IconeAdmin,
  IconeRepertoire,
  IconeFleche,
  IconeRecherche,
  IconeCheck,
  IconeAlerte,
} from '../components/Icone';

// Ordre d'affichage des statuts = cycle de vie d'une demande
// (cf. enum EStatutDemande côté backend).
const ORDRE_STATUTS: StatutDemande[] = [
  'BROUILLON',
  'SOUMISE',
  'EN_INSTRUCTION',
  'COMPLEMENTS_REQUIS',
  'EN_EVALUATION',
  'ACCREDITEE',
  'REJETEE',
];

const LIBELLE_STATUT: Partial<Record<StatutDemande, string>> = {
  BROUILLON: 'Brouillon',
  SOUMISE: 'Soumise',
  EN_INSTRUCTION: 'En instruction',
  COMPLEMENTS_REQUIS: 'Compléments requis',
  EN_EVALUATION: 'En évaluation',
  ACCREDITEE: 'Accréditée',
  REJETEE: 'Rejetée',
};

// Couleur du badge de notification selon le type renvoyé par le backend.
function tonNotif(type?: string): 'info' | 'avert' | 'succes' {
  if (type === 'Action requise') return 'avert';
  if (type === 'Décision finale') return 'succes';
  return 'info';
}

// Tableau de bord promoteur / agent — structuré comme la maquette de
// référence : bandeau d'en-tête, cartes de synthèse, bandeau de session
// ouverte, puis deux colonnes (demandes récentes + répartition / sessions).
export default function PageTableauDeBord() {
  const [data, setData] = useState<TableauDeBord | null>(null);
  const [sessions, setSessions] = useState<SessionAccreditation[]>([]);
  const [erreur, setErreur] = useState<string | undefined>(undefined);
  const [chargement, setChargement] = useState(true);

  useEffect(() => {
    apiClient
      .get<TableauDeBord>(ENDPOINTS.tableauDeBord)
      .then((r) => setData(r.data))
      .catch((e) => setErreur(e.response?.data?.message ?? e.message))
      .finally(() => setChargement(false));
    // Sessions : best-effort (le dashboard reste utile même si l'appel échoue).
    apiClient
      .get<SessionAccreditation[]>(ENDPOINTS.sessions)
      .then((r) => setSessions(r.data))
      .catch(() => setSessions([]));
  }, []);

  const estAgent = hasRole(ROLES.AGENT) || hasRole(ROLES.ADMIN);
  const estPromoteur = data?.portee === 'MES_DEMANDES';

  // Une session est "ouverte" si sa date limite n'est pas dépassée.
  const aujourdhui = new Date();
  aujourdhui.setHours(0, 0, 0, 0);
  const sessionsOuvertes = sessions.filter(
    (s) => s.dateFermeture && new Date(s.dateFermeture) >= aujourdhui,
  );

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
  if (!data) return null;

  const r = data.repartitionParStatut;
  const enInstruction =
    (r.EN_INSTRUCTION ?? 0) +
    (r.COMPLEMENTS_REQUIS ?? 0) +
    (r.EN_EVALUATION ?? 0) +
    (r.RESULTATS_UPLOADES ?? 0);

  return (
    <div className="space-y-6">
      {/* --- Bandeau d'en-tête --- */}
      <Carte className="p-6 bg-emerald-50 border-emerald-100">
        <div className="flex flex-col sm:flex-row sm:items-end sm:justify-between gap-4">
          <div>
            <div className="text-xs uppercase tracking-widest text-burkina-vert/80">
              DGRI · Espace {estPromoteur ? 'promoteur' : 'agent'}
            </div>
            <h1 className="text-3xl font-bold text-encre mt-1">Tableau de bord</h1>
            <p className="text-encre-claire mt-1">
              Bienvenue <span className="font-semibold text-encre">{getUsername()}</span> !{' '}
              {estPromoteur
                ? 'Retrouvez ici un résumé de vos demandes.'
                : "Voici un résumé de la file d'instruction."}
            </p>
          </div>
          {/* Raccourcis (fonctionnalité conservée) */}
          <div className="flex flex-wrap gap-2">
            {!estAgent && (
              <>
                <Link to="/depot">
                  <Bouton taille="sm" icone={<IconePlus className="w-4 h-4" />}>
                    Nouvelle demande
                  </Bouton>
                </Link>
                <Link to="/demandes">
                  <Bouton variante="secondary" taille="sm" icone={<IconeDocument className="w-4 h-4" />}>
                    Mes demandes
                  </Bouton>
                </Link>
              </>
            )}
            {estAgent && (
              <Link to="/instruction">
                <Bouton taille="sm" icone={<IconeAgent className="w-4 h-4" />}>
                  File d'instruction
                </Bouton>
              </Link>
            )}
            {hasRole(ROLES.ADMIN) && (
              <Link to="/admin">
                <Bouton variante="secondary" taille="sm" icone={<IconeAdmin className="w-4 h-4" />}>
                  Administration
                </Bouton>
              </Link>
            )}
            <Link to="/repertoire">
              <Bouton variante="ghost" taille="sm" icone={<IconeRepertoire className="w-4 h-4" />}>
                Répertoire
              </Bouton>
            </Link>
          </div>
        </div>
      </Carte>

      {/* --- Cartes de synthèse --- */}
      <div className="grid grid-cols-2 sm:grid-cols-3 lg:grid-cols-5 gap-4">
        <StatCard titre={estPromoteur ? 'Total demandes' : 'Total dossiers'} valeur={data.total}
                  icone={<IconeDocument className="w-6 h-6" />} couleur="text-encre" fond="bg-sable-100" />
        <StatCard titre="Soumises" valeur={r.SOUMISE ?? 0}
                  icone={<IconeFleche className="w-6 h-6" />} couleur="text-blue-700" fond="bg-blue-50" />
        <StatCard titre="En instruction" valeur={enInstruction}
                  icone={<IconeRecherche className="w-6 h-6" />} couleur="text-amber-700" fond="bg-amber-50" />
        <StatCard titre="Accréditées" valeur={r.ACCREDITEE ?? 0}
                  icone={<IconeCheck className="w-6 h-6" />} couleur="text-emerald-700" fond="bg-emerald-50" />
        <StatCard titre="Rejetées" valeur={r.REJETEE ?? 0}
                  icone={<IconeAlerte className="w-6 h-6" />} couleur="text-burkina-rouge" fond="bg-red-50" />
      </div>

      {/* --- Bandeau session ouverte --- */}
      {sessionsOuvertes.length > 0 && (
        <div className="rounded-lg bg-blue-50 border border-blue-200 px-4 py-3 text-sm text-blue-800 flex items-start gap-2">
          <span className="shrink-0">ℹ️</span>
          <span>
            La session «&nbsp;<strong>{sessionsOuvertes[0].libelleSession}</strong>&nbsp;» est
            actuellement ouverte
            {sessionsOuvertes[0].dateFermetureString
              ? `. Date limite : ${sessionsOuvertes[0].dateFermetureString}`
              : ''}
            .
          </span>
        </div>
      )}

      {/* --- Deux colonnes --- */}
      <div className="grid lg:grid-cols-3 gap-6">
        {/* Colonne principale : demandes récentes + notifications */}
        <div className="lg:col-span-2 space-y-6">
          <Carte className="p-5">
            <h2 className="font-semibold text-encre mb-4 flex items-center gap-2">
              <IconeDocument className="w-5 h-5 text-burkina-vert" />
              {estPromoteur ? 'Mes demandes récentes' : 'Demandes récentes'}
            </h2>
            <div className="overflow-x-auto">
              <table className="w-full text-sm">
                <thead>
                  <tr className="text-left text-xs uppercase tracking-wider text-encre-claire border-b border-sable-200">
                    <th className="py-2 pr-3 font-medium">Dossier</th>
                    <th className="py-2 pr-3 font-medium">Type</th>
                    <th className="py-2 pr-3 font-medium">Date dépôt</th>
                    <th className="py-2 font-medium">Statut</th>
                  </tr>
                </thead>
                <tbody>
                  {data.demandesRecentes.length === 0 ? (
                    <tr>
                      <td colSpan={4} className="py-8 text-center text-encre-claire">
                        {estPromoteur
                          ? "Vous n'avez pas encore de demande."
                          : 'Aucun dossier à afficher.'}
                      </td>
                    </tr>
                  ) : (
                    data.demandesRecentes.map((d) => (
                      <tr key={d.idDemande} className="border-b border-sable-100 last:border-0">
                        <td className="py-3 pr-3 font-medium text-encre">
                          {d.libelle ?? `Dossier #${d.idDemande}`}
                        </td>
                        <td className="py-3 pr-3 text-encre-claire">{d.type ?? '—'}</td>
                        <td className="py-3 pr-3 text-encre-claire">{d.dateDepot ?? '—'}</td>
                        <td className="py-3">
                          <BadgeStatut statut={d.statut} />
                        </td>
                      </tr>
                    ))
                  )}
                </tbody>
              </table>
            </div>
          </Carte>

          {/* Notifications récentes — uniquement côté promoteur. */}
          {estPromoteur && (
            <Carte className="p-0">
              <h2 className="font-semibold text-encre px-5 pt-5 pb-3">Notifications récentes</h2>
              <div className="divide-y divide-sable-100 border-t border-sable-100">
                {data.notificationsRecentes.length === 0 ? (
                  <div className="p-6 text-center text-encre-claire text-sm">
                    Aucune notification pour le moment.
                  </div>
                ) : (
                  data.notificationsRecentes.map((n) => (
                    <div key={n.idNotification} className="p-4 flex items-start gap-3">
                      <Badge ton={tonNotif(n.type)}>{n.type ?? 'Information'}</Badge>
                      <div className="min-w-0 flex-1">
                        <div className="text-encre">{n.message}</div>
                        <div className="text-xs text-encre-claire mt-0.5">
                          {n.libelleDemande
                            ? `Dossier : ${n.libelleDemande}`
                            : `Dossier #${n.idDemande ?? '—'}`}
                          {n.dateEnvoiString ? ` · ${n.dateEnvoiString}` : ''}
                        </div>
                      </div>
                    </div>
                  ))
                )}
              </div>
            </Carte>
          )}
        </div>

        {/* Colonne latérale : répartition + sessions ouvertes */}
        <div className="space-y-6">
          <Carte className="p-5">
            <h2 className="font-semibold text-encre mb-4">Répartition des statuts</h2>
            <div className="space-y-3">
              {ORDRE_STATUTS.map((statut) => {
                const valeur = r[statut] ?? 0;
                const pourcent = data.total > 0 ? Math.round((valeur / data.total) * 100) : 0;
                return (
                  <div key={statut}>
                    <div className="flex items-center justify-between text-sm">
                      <span className="text-encre-claire">{LIBELLE_STATUT[statut]}</span>
                      <span className="font-semibold text-encre">{valeur}</span>
                    </div>
                    <div className="mt-1 h-1.5 rounded-full bg-sable-100 overflow-hidden">
                      <div
                        className="h-full bg-burkina-vert/70 rounded-full transition-all"
                        style={{ width: `${pourcent}%` }}
                      />
                    </div>
                  </div>
                );
              })}
            </div>
          </Carte>

          <Carte className="p-5">
            <h2 className="font-semibold text-encre mb-4">Sessions ouvertes</h2>
            {sessionsOuvertes.length === 0 ? (
              <div className="text-sm text-encre-claire">Aucune session ouverte actuellement.</div>
            ) : (
              <ul className="space-y-3">
                {sessionsOuvertes.map((s) => (
                  <li
                    key={s.idSession}
                    className="border-l-2 border-burkina-vert pl-3 py-1"
                  >
                    <div className="font-medium text-encre text-sm">{s.libelleSession}</div>
                    {s.dateFermetureString && (
                      <div className="text-xs text-encre-claire">
                        Date limite : {s.dateFermetureString}
                      </div>
                    )}
                  </li>
                ))}
              </ul>
            )}
          </Carte>
        </div>
      </div>
    </div>
  );
}

// Carte de synthèse (chiffre + libellé + icône colorée).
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
