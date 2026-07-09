import { ReactNode } from 'react';

// Carte de contenu standardisée.
// - 'survol' active une légère élévation au passage de la souris (utile pour les cartes cliquables).
export default function Carte({
  children,
  survol = false,
  className = '',
}: {
  children: ReactNode;
  survol?: boolean;
  className?: string;
}) {
  return (
    <div
      className={[
        'bg-white border border-sable-200 rounded-xl shadow-carte',
        survol ? 'transition-all hover:shadow-eleve hover:-translate-y-0.5' : '',
        className,
      ].join(' ')}
    >
      {children}
    </div>
  );
}
