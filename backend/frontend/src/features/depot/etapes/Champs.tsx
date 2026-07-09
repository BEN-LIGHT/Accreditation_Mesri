import type { ReactNode } from 'react';

// Composants de champs de formulaire réutilisables.

// Style commun à tous les contrôles (input / textarea / select).
// Centralisé ici : un seul endroit à modifier pour harmoniser le formulaire.
const STYLE_CONTROLE =
  'w-full px-3.5 py-2.5 rounded-xl border border-sable-200 bg-sable-50/40 text-encre ' +
  'placeholder:text-encre-claire/60 ' +
  'hover:border-sable-300 ' +
  'focus:bg-white focus:border-burkina-vert focus:ring-4 focus:ring-burkina-vert/15 ' +
  'focus:outline-none transition-all duration-150';

// Libellé du champ + astérisque rouge si obligatoire.
function Libelle({ texte, obligatoire }: { texte: string; obligatoire?: boolean }) {
  return (
    <span className="block text-sm font-semibold text-encre mb-1.5">
      {texte}
      {obligatoire && <span className="text-burkina-rouge ml-0.5">*</span>}
    </span>
  );
}

interface ChampProps {
  label: string;
  valeur: string;
  onChange: (v: string) => void;
  type?: string;
  placeholder?: string;
  obligatoire?: boolean;
  aide?: string;
  icone?: ReactNode;
}

export function Champ({
  label,
  valeur,
  onChange,
  type = 'text',
  placeholder,
  obligatoire,
  aide,
  icone,
}: ChampProps) {
  return (
    <label className="block">
      <Libelle texte={label} obligatoire={obligatoire} />
      <div className={icone ? 'relative' : undefined}>
        {icone && (
          <span className="pointer-events-none absolute inset-y-0 left-3 flex items-center text-encre-claire/70">
            {icone}
          </span>
        )}
        <input
          type={type}
          value={valeur}
          onChange={(e) => onChange(e.target.value)}
          placeholder={placeholder}
          className={STYLE_CONTROLE + (icone ? ' pl-10' : '')}
        />
      </div>
      {aide && <span className="block text-xs text-encre-claire mt-1">{aide}</span>}
    </label>
  );
}

interface ChampZoneProps extends Omit<ChampProps, 'type'> {
  lignes?: number;
}

export function ChampZone({
  label,
  valeur,
  onChange,
  placeholder,
  lignes = 3,
  obligatoire,
  aide,
}: ChampZoneProps) {
  return (
    <label className="block">
      <Libelle texte={label} obligatoire={obligatoire} />
      <textarea
        rows={lignes}
        value={valeur}
        onChange={(e) => onChange(e.target.value)}
        placeholder={placeholder}
        className={STYLE_CONTROLE + ' resize-y'}
      />
      {aide && <span className="block text-xs text-encre-claire mt-1">{aide}</span>}
    </label>
  );
}

interface SelecteurProps {
  label: string;
  valeur: string | number;
  options: { value: string | number; label: string }[];
  onChange: (v: string) => void;
  obligatoire?: boolean;
  aide?: string;
}

export function Selecteur({ label, valeur, options, onChange, obligatoire, aide }: SelecteurProps) {
  return (
    <label className="block">
      <Libelle texte={label} obligatoire={obligatoire} />
      <select
        value={valeur}
        onChange={(e) => onChange(e.target.value)}
        className={STYLE_CONTROLE + ' cursor-pointer'}
      >
        <option value="">Sélectionner…</option>
        {options.map((o) => (
          <option key={o.value} value={o.value}>
            {o.label}
          </option>
        ))}
      </select>
      {aide && <span className="block text-xs text-encre-claire mt-1">{aide}</span>}
    </label>
  );
}

export function Case({
  label,
  coche,
  onChange,
}: {
  label: string;
  coche: boolean;
  onChange: (v: boolean) => void;
}) {
  return (
    <label
      className="flex items-start gap-3 cursor-pointer rounded-xl border border-sable-200
                 bg-sable-50/40 p-3 hover:border-burkina-vert/40 hover:bg-emerald-50/40
                 transition-colors"
    >
      <input
        type="checkbox"
        checked={coche}
        onChange={(e) => onChange(e.target.checked)}
        className="mt-0.5 w-5 h-5 accent-burkina-vert shrink-0"
      />
      <span className="text-sm text-encre">{label}</span>
    </label>
  );
}
