import { ButtonHTMLAttributes, ReactNode } from 'react';

// Variantes visuelles du bouton :
// - primary  : action principale (vert burkina, fond plein)
// - secondary: action secondaire (contour vert)
// - danger   : action destructive (rouge burkina)
// - info     : action neutre d'édition (bleu) — ex. "Modifier"
// - warning  : action d'attention/reprise (ambre) — ex. "Recommencer"
// - ghost    : transparent, pour les barres d'action discrètes
type Variante = 'primary' | 'secondary' | 'danger' | 'info' | 'warning' | 'ghost';

type Taille = 'sm' | 'md' | 'lg';

interface Props extends ButtonHTMLAttributes<HTMLButtonElement> {
  variante?: Variante;
  taille?: Taille;
  icone?: ReactNode;
}

const variantes: Record<Variante, string> = {
  primary:
    'bg-burkina-vert text-white hover:bg-emerald-700 shadow-sm hover:shadow-eleve',
  secondary:
    'border border-burkina-vert text-burkina-vert hover:bg-burkina-vert hover:text-white',
  danger:
    'bg-burkina-rouge text-white hover:bg-red-800 shadow-sm',
  info:
    'bg-blue-600 text-white hover:bg-blue-700 shadow-sm',
  warning:
    'bg-amber-500 text-white hover:bg-amber-600 shadow-sm',
  ghost:
    'text-encre hover:bg-sable-100',
};

const tailles: Record<Taille, string> = {
  sm: 'text-xs px-3 py-1.5 rounded-md gap-1.5',
  md: 'text-sm px-4 py-2 rounded-lg gap-2',
  lg: 'text-base px-5 py-2.5 rounded-lg gap-2',
};

export default function Bouton({
  variante = 'primary',
  taille = 'md',
  icone,
  children,
  className = '',
  ...rest
}: Props) {
  return (
    <button
      {...rest}
      className={[
        'inline-flex items-center justify-center font-medium',
        'transition-all duration-150 ease-out',
        'active:scale-[0.98] disabled:opacity-50 disabled:cursor-not-allowed',
        variantes[variante],
        tailles[taille],
        className,
      ].join(' ')}
    >
      {icone}
      {children}
    </button>
  );
}
