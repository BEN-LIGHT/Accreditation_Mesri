import { useEffect, useState } from 'react';
import { apiClient } from '../api/client';
import { ENDPOINTS } from '../api/endpoints';
import { telechargerFichier } from '../api/telechargement';
import type { Etablissement } from '../types/api';
import Carte from '../components/Carte';
import Bouton from '../components/Bouton';
import { IconeRecherche, IconeTelecharger } from '../components/Icone';

// Répertoire public des établissements accrédités.
// Recherche par région avec debounce léger (250 ms) pour ne pas spammer l'API.
export default function PageRepertoire() {
  const [etablissements, setEtablissements] = useState<Etablissement[]>([]);
  const [region, setRegion] = useState('');
  const [erreur, setErreur] = useState<string | undefined>(undefined);
  const [chargement, setChargement] = useState(false);
  const [exportEnCours, setExportEnCours] = useState(false);

  // Télécharge l'export via apiClient (avec token) plutôt qu'un <a href> nu.
  async function exporter(url: string, nomFichier: string) {
    setExportEnCours(true);
    setErreur(undefined);
    try {
      await telechargerFichier(url, nomFichier);
    } catch {
      setErreur('Erreur lors du téléchargement de l\'export. Veuillez réessayer.');
    } finally {
      setExportEnCours(false);
    }
  }

  useEffect(() => {
    const timer = setTimeout(() => {
      setChargement(true);
      setErreur(undefined);
      apiClient
        .get<Etablissement[]>(ENDPOINTS.repertoire, { params: region ? { region } : {} })
        .then((r) => setEtablissements(r.data))
        .catch((e) => setErreur(e.message))
        .finally(() => setChargement(false));
    }, 250);
    return () => clearTimeout(timer);
  }, [region]);

  return (
    <div className="space-y-6">
      <div>
        <h1 className="text-3xl font-bold text-encre">Répertoire des établissements accrédités</h1>
        <p className="text-encre-claire mt-1">
          Liste publique consultable et exportable des établissements privés de recherche en règle avec la DGRI.
        </p>
      </div>

      {/* Barre de recherche + exports */}
      <Carte className="p-4 flex flex-col sm:flex-row gap-3">
        <div className="relative flex-grow">
          <IconeRecherche className="w-5 h-5 absolute left-3 top-1/2 -translate-y-1/2 text-encre-claire" />
          <input
            className="w-full pl-10 pr-3 py-2.5 rounded-lg border border-sable-200 bg-sable-50 focus:bg-white focus:border-burkina-vert transition-colors"
            placeholder="Rechercher par région (ex : Centre, Hauts-Bassins...)"
            value={region}
            onChange={(e) => setRegion(e.target.value)}
          />
        </div>
        <div className="flex gap-2">
          <Bouton
            variante="secondary"
            icone={<IconeTelecharger className="w-4 h-4" />}
            disabled={exportEnCours}
            onClick={() => exporter(ENDPOINTS.repertoireExportCsv, 'repertoire-accreditations.csv')}
          >
            CSV
          </Bouton>
          <Bouton
            variante="secondary"
            icone={<IconeTelecharger className="w-4 h-4" />}
            disabled={exportEnCours}
            onClick={() => exporter(ENDPOINTS.repertoireExportExcel, 'repertoire-accreditations.xlsx')}
          >
            Excel
          </Bouton>
        </div>
      </Carte>

      {erreur && (
        <Carte className="p-4 border-burkina-rouge/30 bg-red-50 text-burkina-rouge text-sm">
          Erreur : {erreur}
        </Carte>
      )}

      {/* Tableau des établissements */}
      <Carte className="overflow-hidden">
        <table className="w-full text-sm">
          <thead className="bg-sable-100 text-encre uppercase text-xs tracking-wider">
            <tr>
              <th className="text-left px-4 py-3 font-semibold">Établissement</th>
              <th className="text-left px-4 py-3 font-semibold">Sigle</th>
              <th className="text-left px-4 py-3 font-semibold">Région</th>
              <th className="text-left px-4 py-3 font-semibold">Commune</th>
              <th className="text-left px-4 py-3 font-semibold">Contact</th>
            </tr>
          </thead>
          <tbody className="divide-y divide-sable-100">
            {etablissements.map((e) => (
              <tr key={e.idEtablissement} className="hover:bg-sable-50 transition-colors">
                <td className="px-4 py-3 font-medium text-encre">{e.nomEtablissement}</td>
                <td className="px-4 py-3 text-encre-claire">{e.sigle ?? '—'}</td>
                <td className="px-4 py-3 text-encre-claire">{e.region}</td>
                <td className="px-4 py-3 text-encre-claire">{e.commune}</td>
                <td className="px-4 py-3 text-encre-claire">
                  <a href={`mailto:${e.emailEtablissement}`} className="text-burkina-vert hover:underline">
                    {e.emailEtablissement}
                  </a>
                </td>
              </tr>
            ))}
            {!chargement && etablissements.length === 0 && !erreur && (
              <tr>
                <td colSpan={5} className="px-4 py-10 text-center text-encre-claire">
                  Aucun établissement ne correspond à la recherche.
                </td>
              </tr>
            )}
            {chargement && (
              <tr>
                <td colSpan={5} className="px-4 py-10 text-center text-encre-claire">
                  Chargement…
                </td>
              </tr>
            )}
          </tbody>
        </table>
      </Carte>
    </div>
  );
}
