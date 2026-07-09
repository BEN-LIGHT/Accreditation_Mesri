import { PieceJointe } from '../types';

// Étape 3 : pièces justificatives.
// Les fichiers ne sont pas encore envoyés au backend dans cette étape (la
// vraie pipeline d'upload utilise /demande-accreditations/depot avec
// multipart). Ici on enregistre uniquement la sélection côté navigateur.
export default function Etape3PiecesJointes({
  valeur,
  onChange,
}: {
  valeur: PieceJointe[];
  onChange: (v: PieceJointe[]) => void;
}) {
  function setFichier(code: string, fichier: File | null) {
    onChange(valeur.map((p) => (p.code === code ? { ...p, fichier } : p)));
  }

  return (
    <div className="space-y-6">
      <div>
        <h2 className="font-semibold text-encre text-lg">Pièces justificatives</h2>
        <p className="text-sm text-encre-claire">
          Téléversez les pièces requises (PDF, max 5 Mo par fichier).
        </p>
      </div>

      <div className="grid sm:grid-cols-2 gap-4">
        {valeur.map((p) => (
          <ZoneFichier
            key={p.code}
            libelle={p.libelle}
            fichier={p.fichier}
            onChange={(f) => setFichier(p.code, f)}
          />
        ))}
      </div>
    </div>
  );
}

function ZoneFichier({
  libelle,
  fichier,
  onChange,
}: {
  libelle: string;
  fichier: File | null;
  onChange: (f: File | null) => void;
}) {
  return (
    <div className="border border-sable-200 rounded-lg p-3 bg-sable-50/50">
      <div className="text-sm font-medium text-encre mb-2 flex items-center gap-1.5">
        📎 {libelle} *
      </div>
      <input
        type="file"
        accept="application/pdf"
        onChange={(e) => onChange(e.target.files?.[0] ?? null)}
        className="block w-full text-sm
                   file:mr-3 file:py-1.5 file:px-3
                   file:rounded-md file:border-0
                   file:bg-burkina-vert file:text-white
                   file:font-semibold file:cursor-pointer
                   hover:file:bg-emerald-700"
      />
      {fichier && (
        <div className="text-xs text-emerald-700 mt-1">
          ✓ {fichier.name} ({Math.round(fichier.size / 1024)} Ko)
        </div>
      )}
      <div className="text-[10px] text-encre-claire mt-1">PDF uniquement, Max 5 Mo</div>
    </div>
  );
}
