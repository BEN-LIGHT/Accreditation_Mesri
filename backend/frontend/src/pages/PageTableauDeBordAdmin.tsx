import { useCallback, useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import {
  PieChart,
  Pie,
  Cell,
  Tooltip,
  BarChart,
  Bar,
  XAxis,
  YAxis,
  CartesianGrid,
  ResponsiveContainer,
  Legend,
} from 'recharts';
import { apiClient } from '../api/client';
import { ENDPOINTS } from '../api/endpoints';
import type { TableauDeBord } from '../types/api';
import { BadgeStatut } from '../components/Badge';
import Carte from '../components/Carte';
import {
  IconeDocument,
  IconeCheck,
  IconeAlerte,
  IconeRecherche,
  IconeAdmin,
} from '../components/Icone';
import { useNotifications } from '../hooks/useNotifications';

// Intervalle de rafraîchissement des KPI (30 secondes).
const REFRESH_MS = 30_000;

// Mapping statut → couleur (cohérent avec le design du projet).
const COULEUR_STATUT: Record<string, string> = {
  BROUILLON:          '#94a3b8',
  SOUMISE:            '#3b82f6',
  EN_INSTRUCTION:     '#f59e0b',
  COMPLEMENTS_REQUIS: '#f97316',
  EN_EVALUATION:      '#8b5cf6',
  RESULTATS_UPLOADES: '#06b6d4',
  ACCREDITEE:         '#10b981',
  REJETEE:            '#ef4444',
};

const LIBELLE_STATUT: Record<string, string> = {
  BROUILLON:          'Brouillon',
  SOUMISE:            'Soumise',
  EN_INSTRUCTION:     'En instruction',
  COMPLEMENTS_REQUIS: 'Compléments requis',
  EN_EVALUATION:      'En évaluation',
  RESULTATS_UPLOADES: 'Résultats uploadés',
  ACCREDITEE:         'Accréditée',
  REJETEE:            'Rejetée',
};

// Formate "2025-11" → "Nov. 25"
function formatPeriode(p: string): string {
  const [annee, mois] = p.split('-');
  const date = new Date(Number(annee), Number(mois) - 1, 1);
  return date.toLocaleDateString('fr-FR', { month: 'short', year: '2-digit' });
}

export default function PageTableauDeBordAdmin() {
  const [data, setData] = useState<TableauDeBord | null>(null);
  const [erreur, setErreur] = useState<string | undefined>(undefined);
  const [chargement, setChargement] = useState(true);
  const { items: notifs, marquerLue } = useNotifications();

  const charger = useCallback(async () => {
    try {
      const rep = await apiClient.get<TableauDeBord>(ENDPOINTS.tableauDeBord);
      setData(rep.data);
      setErreur(undefined);
    } catch (e: any) {
      setErreur(e.response?.data?.message ?? e.message);
    } finally {
      setChargement(false);
    }
  }, []);

  useEffect(() => {
    charger();
    const timer = setInterval(charger, REFRESH_MS);
    return () => clearInterval(timer);
  }, [charger]);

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

  // KPIs principaux
  const enCours =
    (r.EN_INSTRUCTION ?? 0) +
    (r.COMPLEMENTS_REQUIS ?? 0) +
    (r.EN_EVALUATION ?? 0) +
    (r.RESULTATS_UPLOADES ?? 0);

  // Données pour le pie chart : on exclut BROUILLON (pas encore soumis)
  const dataPie = Object.entries(r)
    .filter(([statut]) => statut !== 'BROUILLON')
    .map(([statut, total]) => ({
      name: LIBELLE_STATUT[statut] ?? statut,
      value: total,
      couleur: COULEUR_STATUT[statut] ?? '#94a3b8',
    }))
    .filter((d) => d.value > 0);

  // Données pour le bar chart
  const dataBar = (data.evolutionMensuelle ?? []).map((e) => ({
    periode: formatPeriode(e.periode),
    total: e.total,
  }));

  // Notifications admin récentes (20 max, de la cloche)
  const notifsAdmin = notifs.slice(0, 10);
  const nonLues = notifs.filter((n) => !n.lu).length;

  return (
    <div className="space-y-6">
      {/* --- En-tête --- */}
      <Carte className="p-6 bg-emerald-50 border-emerald-100">
        <div className="flex flex-col sm:flex-row sm:items-end sm:justify-between gap-4">
          <div>
            <div className="text-xs uppercase tracking-widest text-burkina-vert/80">
              DGRI · Espace Administrateur
            </div>
            <h1 className="text-3xl font-bold text-encre mt-1">Tableau de bord</h1>
            <p className="text-encre-claire mt-1">
              Supervision globale de la plateforme · données actualisées toutes les 30 s.
            </p>
          </div>
          <Link to="/admin">
            <button className="flex items-center gap-2 px-4 py-2 rounded-lg border border-sable-300 text-sm text-encre hover:bg-sable-100 transition-colors">
              <IconeAdmin className="w-4 h-4" />
              Paramétrage
            </button>
          </Link>
        </div>
      </Carte>

      {/* --- 4 KPI cards --- */}
      <div className="grid grid-cols-2 lg:grid-cols-4 gap-4">
        <KpiCard
          titre="Total dossiers"
          valeur={data.total}
          icone={<IconeDocument className="w-6 h-6" />}
          couleur="text-encre"
          fond="bg-sable-100"
        />
        <KpiCard
          titre="Accréditées"
          valeur={r.ACCREDITEE ?? 0}
          icone={<IconeCheck className="w-6 h-6" />}
          couleur="text-emerald-700"
          fond="bg-emerald-50"
        />
        <KpiCard
          titre="Rejetées"
          valeur={r.REJETEE ?? 0}
          icone={<IconeAlerte className="w-6 h-6" />}
          couleur="text-burkina-rouge"
          fond="bg-red-50"
        />
        <KpiCard
          titre="En cours d'évaluation"
          valeur={enCours}
          icone={<IconeRecherche className="w-6 h-6" />}
          couleur="text-amber-700"
          fond="bg-amber-50"
        />
      </div>

      {/* --- Graphiques --- */}
      <div className="grid lg:grid-cols-2 gap-6">
        {/* Diagramme circulaire */}
        <Carte className="p-5">
          <h2 className="font-semibold text-encre mb-4">Répartition par statut</h2>
          {dataPie.length === 0 ? (
            <div className="text-sm text-encre-claire text-center py-8">
              Aucune donnée disponible.
            </div>
          ) : (
            <ResponsiveContainer width="100%" height={280}>
              <PieChart>
                <Pie
                  data={dataPie}
                  cx="50%"
                  cy="50%"
                  innerRadius={60}
                  outerRadius={100}
                  paddingAngle={3}
                  dataKey="value"
                  label={({ name, percent }: { name?: string; percent?: number }) =>
                    `${name ?? ''} (${((percent ?? 0) * 100).toFixed(0)} %)`
                  }
                  labelLine={false}
                >
                  {dataPie.map((entry, i) => (
                    <Cell key={i} fill={entry.couleur} />
                  ))}
                </Pie>
                <Tooltip
                  formatter={(value) => [`${value} dossier(s)`, '']}
                />
                <Legend
                  formatter={(value) => (
                    <span className="text-xs text-encre">{value}</span>
                  )}
                />
              </PieChart>
            </ResponsiveContainer>
          )}
        </Carte>

        {/* Histogramme évolution mensuelle */}
        <Carte className="p-5">
          <h2 className="font-semibold text-encre mb-4">
            Évolution mensuelle (12 derniers mois)
          </h2>
          {dataBar.length === 0 ? (
            <div className="text-sm text-encre-claire text-center py-8">
              Aucune donnée disponible.
            </div>
          ) : (
            <ResponsiveContainer width="100%" height={280}>
              <BarChart data={dataBar} margin={{ top: 4, right: 8, left: -10, bottom: 0 }}>
                <CartesianGrid strokeDasharray="3 3" stroke="#e2e8f0" />
                <XAxis
                  dataKey="periode"
                  tick={{ fontSize: 11, fill: '#64748b' }}
                  tickLine={false}
                />
                <YAxis
                  allowDecimals={false}
                  tick={{ fontSize: 11, fill: '#64748b' }}
                  tickLine={false}
                  axisLine={false}
                />
                <Tooltip
                  formatter={(value) => [`${value} dossier(s)`, 'Dossiers créés']}
                />
                <Bar dataKey="total" fill="#10b981" radius={[4, 4, 0, 0]} />
              </BarChart>
            </ResponsiveContainer>
          )}
        </Carte>
      </div>

      {/* --- KPI par commissaire expert (analyse approfondie des dossiers) --- */}
      {data.kpiCommissaires && data.kpiCommissaires.length > 0 && (
        <Carte className="p-5">
          <h2 className="font-semibold text-encre mb-4 flex items-center gap-2">
            <IconeRecherche className="w-5 h-5 text-burkina-vert" />
            Activité des commissaires experts
          </h2>
          <div className="overflow-x-auto">
            <table className="w-full text-sm">
              <thead>
                <tr className="text-left text-xs uppercase tracking-wider text-encre-claire border-b border-sable-200">
                  <th className="py-2 pr-3 font-medium">Commissaire</th>
                  <th className="py-2 pr-3 font-medium">Spécialité</th>
                  <th className="py-2 pr-3 font-medium">Affectés</th>
                  <th className="py-2 pr-3 font-medium">Analysés</th>
                  <th className="py-2 font-medium">Taux d'analyse</th>
                </tr>
              </thead>
              <tbody>
                {data.kpiCommissaires.map((k) => (
                  <tr key={k.idCommissaire} className="border-b border-sable-100 last:border-0">
                    <td className="py-3 pr-3 font-medium text-encre">Commissaire #{k.idCommissaire}</td>
                    <td className="py-3 pr-3 text-encre-claire">{k.specialite ?? '—'}</td>
                    <td className="py-3 pr-3 text-encre-claire">{k.nbAffectations}</td>
                    <td className="py-3 pr-3 text-encre-claire">{k.nbEvaluees}</td>
                    <td className="py-3">
                      <div className="flex items-center gap-2">
                        <div className="w-24 h-1.5 rounded-full bg-sable-100 overflow-hidden">
                          <div
                            className="h-full bg-burkina-vert/70 rounded-full"
                            style={{ width: `${Math.round(k.tauxEvaluation)}%` }}
                          />
                        </div>
                        <span className="text-xs text-encre-claire">
                          {Math.round(k.tauxEvaluation)} %
                        </span>
                      </div>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </Carte>
      )}

      {/* --- Dossiers récents + Notifications admin --- */}
      <div className="grid lg:grid-cols-3 gap-6">
        {/* Dossiers récents */}
        <Carte className="lg:col-span-2 p-5">
          <h2 className="font-semibold text-encre mb-4 flex items-center gap-2">
            <IconeDocument className="w-5 h-5 text-burkina-vert" />
            Dossiers récents
          </h2>
          <div className="overflow-x-auto">
            <table className="w-full text-sm">
              <thead>
                <tr className="text-left text-xs uppercase tracking-wider text-encre-claire border-b border-sable-200">
                  <th className="py-2 pr-3 font-medium">Dossier</th>
                  <th className="py-2 pr-3 font-medium">Type</th>
                  <th className="py-2 pr-3 font-medium">Dépôt</th>
                  <th className="py-2 font-medium">Statut</th>
                </tr>
              </thead>
              <tbody>
                {data.demandesRecentes.length === 0 ? (
                  <tr>
                    <td colSpan={4} className="py-8 text-center text-encre-claire">
                      Aucun dossier.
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

        {/* Notifications admin */}
        <Carte className="p-0">
          <div className="px-5 pt-5 pb-3 flex items-center justify-between">
            <h2 className="font-semibold text-encre flex items-center gap-2">
              <IconeAdmin className="w-5 h-5 text-burkina-vert" />
              Notifications
              {nonLues > 0 && (
                <span className="ml-1 inline-flex items-center justify-center w-5 h-5 rounded-full bg-burkina-rouge text-white text-xs font-bold">
                  {nonLues}
                </span>
              )}
            </h2>
          </div>
          <div className="divide-y divide-sable-100 border-t border-sable-100">
            {notifsAdmin.length === 0 ? (
              <div className="p-6 text-center text-encre-claire text-sm">
                Aucune notification.
              </div>
            ) : (
              notifsAdmin.map((n) => (
                <div
                  key={n.id}
                  className={`p-4 flex items-start gap-3 cursor-pointer hover:bg-sable-50 transition-colors ${
                    !n.lu ? 'bg-emerald-50/40' : ''
                  }`}
                  onClick={() => !n.lu && marquerLue(n.id)}
                >
                  <div
                    className={`w-2 h-2 rounded-full mt-1.5 shrink-0 ${
                      !n.lu ? 'bg-burkina-vert' : 'bg-sable-200'
                    }`}
                  />
                  <div className="min-w-0 flex-1">
                    <div className="text-sm text-encre leading-snug">{n.message}</div>
                    <div className="text-xs text-encre-claire mt-0.5 flex items-center gap-2">
                      {n.typeLibelle && (
                        <span className="font-medium">{n.typeLibelle}</span>
                      )}
                      {n.idDemande && (
                        <Link
                          to={`/instruction/${n.idDemande}`}
                          className="text-burkina-vert hover:underline"
                          onClick={(e) => e.stopPropagation()}
                        >
                          Voir le dossier
                        </Link>
                      )}
                    </div>
                  </div>
                </div>
              ))
            )}
          </div>
        </Carte>
      </div>
    </div>
  );
}

// Carte KPI (compteur + libellé + icône).
function KpiCard({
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
        <div
          className={`w-12 h-12 rounded-xl flex items-center justify-center shrink-0 ${fond} ${couleur}`}
        >
          {icone}
        </div>
        <div>
          <div className={`text-3xl font-bold ${couleur}`}>{valeur}</div>
          <div className="text-xs text-encre-claire mt-0.5 leading-tight">{titre}</div>
        </div>
      </div>
    </Carte>
  );
}
