import { useEffect, useRef, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { useNotifications, NotifItem } from '../hooks/useNotifications';
import { hasRole, ROLES } from '../features/auth/keycloak';

/**
 * Icône cloche de notifications dans l'en-tête.
 * - Badge rouge avec le nombre de non-lues.
 * - Dropdown au clic : liste les 20 dernières notifications.
 * - Clic sur une notif : marque comme lue + navigue vers le dossier.
 */
export default function NotificationBell() {
  const { items, nonLues, marquerLue, toutMarquerLu } = useNotifications();
  const [ouvert, setOuvert] = useState(false);
  const ref = useRef<HTMLDivElement>(null);
  const navigate = useNavigate();

  // Fermer le dropdown si on clique en dehors
  useEffect(() => {
    function fermerSiDehors(e: MouseEvent) {
      if (ref.current && !ref.current.contains(e.target as Node)) {
        setOuvert(false);
      }
    }
    if (ouvert) document.addEventListener('mousedown', fermerSiDehors);
    return () => document.removeEventListener('mousedown', fermerSiDehors);
  }, [ouvert]);

  async function clicNotif(n: NotifItem) {
    if (!n.lu) await marquerLue(n.id);
    setOuvert(false);
    if (n.idDemande != null) {
      const chemin = hasRole(ROLES.AGENT)
        ? `/instruction/${n.idDemande}`
        : hasRole(ROLES.COMMISSAIRE)
        ? `/commissaire`
        : `/demandes`;
      navigate(chemin);
    }
  }

  return (
    <div ref={ref} className="relative">
      {/* Bouton cloche */}
      <button
        onClick={() => setOuvert((o) => !o)}
        className="relative p-2 rounded-full hover:bg-white/15 transition-colors"
        aria-label={`Notifications${nonLues > 0 ? ` (${nonLues} non lues)` : ''}`}
      >
        <BellIcon className="w-5 h-5 text-white" />
        {nonLues > 0 && (
          <span className="absolute -top-0.5 -right-0.5 min-w-[18px] h-[18px] px-1
                           bg-red-500 text-white text-[10px] font-bold rounded-full
                           flex items-center justify-center leading-none">
            {nonLues > 99 ? '99+' : nonLues}
          </span>
        )}
      </button>

      {/* Dropdown */}
      {ouvert && (
        <div className="absolute right-0 top-full mt-2 w-80 bg-white rounded-xl shadow-xl
                        border border-sable-200 z-50 overflow-hidden animate-fade-in">
          {/* En-tête */}
          <div className="flex items-center justify-between px-4 py-3 border-b border-sable-100 bg-sable-50">
            <span className="font-semibold text-encre text-sm">Notifications</span>
            {nonLues > 0 && (
              <button
                onClick={toutMarquerLu}
                className="text-xs text-burkina-vert hover:underline"
              >
                Tout marquer comme lu
              </button>
            )}
          </div>

          {/* Liste */}
          <div className="max-h-80 overflow-y-auto divide-y divide-sable-50">
            {items.length === 0 ? (
              <div className="px-4 py-8 text-center text-sm text-encre-claire">
                Aucune notification
              </div>
            ) : (
              items.map((n) => (
                <button
                  key={n.id}
                  onClick={() => clicNotif(n)}
                  className={[
                    'w-full text-left px-4 py-3 hover:bg-sable-50 transition-colors block',
                    !n.lu ? 'bg-emerald-50/60' : '',
                  ].join(' ')}
                >
                  <div className="flex items-start gap-2">
                    <span className={[
                      'mt-1.5 w-2 h-2 rounded-full shrink-0',
                      !n.lu ? 'bg-burkina-vert' : 'bg-transparent',
                    ].join(' ')} />
                    <div className="min-w-0 flex-1">
                      {n.typeLibelle && (
                        <span className={[
                          'inline-block text-[10px] font-semibold px-1.5 py-0.5 rounded-full mb-1',
                          badgeType(n.typeLibelle),
                        ].join(' ')}>
                          {n.typeLibelle}
                        </span>
                      )}
                      <div className="text-sm text-encre leading-snug line-clamp-2">
                        {n.message}
                      </div>
                      <div className="text-xs text-encre-claire mt-0.5">
                        {n.idDemande ? `Dossier #${n.idDemande} · ` : ''}
                        {formatDate(n.dateEnvoi)}
                      </div>
                    </div>
                  </div>
                </button>
              ))
            )}
          </div>
        </div>
      )}
    </div>
  );
}

function badgeType(type: string): string {
  switch (type) {
    case 'Décision finale': return 'bg-burkina-vert/10 text-burkina-vert';
    case 'Action requise':  return 'bg-amber-100 text-amber-700';
    case 'En instruction':  return 'bg-blue-100 text-blue-700';
    case 'Information':     return 'bg-sable-100 text-encre-claire';
    default:                return 'bg-sable-100 text-encre-claire';
  }
}

function formatDate(iso: string): string {
  try {
    return new Intl.DateTimeFormat('fr-FR', {
      day: '2-digit', month: 'short', hour: '2-digit', minute: '2-digit',
    }).format(new Date(iso));
  } catch {
    return '';
  }
}

function BellIcon({ className }: { className?: string }) {
  return (
    <svg className={className} viewBox="0 0 24 24" fill="none"
         stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round">
      <path d="M18 8A6 6 0 0 0 6 8c0 7-3 9-3 9h18s-3-2-3-9" />
      <path d="M13.73 21a2 2 0 0 1-3.46 0" />
    </svg>
  );
}
