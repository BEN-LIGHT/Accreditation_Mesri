import { useEffect, useState } from 'react';
import {
  BrowserRouter,
  Routes,
  Route,
  NavLink,
  Navigate,
  Link,
  useLocation,
  useNavigate,
} from 'react-router-dom';
import {
  initKeycloak,
  hasRole,
  logout,
  getUsername,
  login,
  pageAccueilSelonRole,
  ROLES,
} from './features/auth/keycloak';
import DrapeauBurkina from './components/DrapeauBurkina';
import Bouton from './components/Bouton';
import GuideUtilisateur from './components/GuideUtilisateur';
import NotificationBell from './components/NotificationBell';
import { IconeDeconnexion } from './components/Icone';
import PageDemandes from './pages/PageDemandes';
import PageInstruction from './pages/PageInstruction';
import PageInstructionDetail from './pages/PageInstructionDetail';
import PageRepertoire from './pages/PageRepertoire';
import PageAdmin from './pages/PageAdmin';
import PageTableauDeBordAdmin from './pages/PageTableauDeBordAdmin';
import PageAccueil from './pages/PageAccueil';
import PageTableauDeBord from './pages/PageTableauDeBord';
import PageAccesRefuse from './pages/PageAccesRefuse';
import PageFormulaireDepot from './features/depot/PageFormulaireDepot';
import PagePaiement from './pages/PagePaiement';
import PagePaiementRetour from './pages/PagePaiementRetour';
import PageRenouvellerAccreditation from './pages/PageRenouvellerAccreditation';
;

// Composant racine. Initialise Keycloak puis monte le router.
export default function App() {
  const [pret, setPret] = useState(false);
  const [authentifie, setAuthentifie] = useState(false);

  useEffect(() => {
    initKeycloak().then((ok) => {
      setAuthentifie(ok);
      setPret(true);
    });
  }, []);

  if (!pret) {
    return (
      <div className="min-h-screen flex flex-col items-center justify-center bg-sable-50 gap-4">
        <DrapeauBurkina size={64} className="rounded shadow animate-pulse" />
        <div className="text-encre-claire animate-fade-in">Chargement de la plateforme…</div>
      </div>
    );
  }

  return (
    <BrowserRouter>
      <div className="min-h-screen flex flex-col">
        <EnTete authentifie={authentifie} />
        <main className="flex-grow max-w-7xl w-full mx-auto px-6 py-10 animate-fade-in">
          {/* Lance la redirection automatique post-login si demandé. */}
          {authentifie && <RedirectionPostLogin />}

          <Routes>
            {/* Routes publiques */}
            <Route path="/" element={<PageAccueil authentifie={authentifie} />} />
            <Route path="/repertoire" element={<PageRepertoire />} />

            {/* Tableau de bord : partagé promoteur / agent (admin inclus). */}
            <Route
              path="/tableau-de-bord"
              element={
                <RouteProtegee
                  role={[ROLES.PROMOTEUR, ROLES.AGENT]}
                  authentifie={authentifie}
                >
                  <PageTableauDeBord />
                </RouteProtegee>
              }
            />

            {/* Routes protégées par rôle */}
            <Route
              path="/demandes"
              element={
                <RouteProtegee role={ROLES.PROMOTEUR} authentifie={authentifie}>
                  <PageDemandes />
                </RouteProtegee>
              }
            />
            <Route
              path="/depot"
              element={
                <RouteProtegee role={ROLES.PROMOTEUR} authentifie={authentifie}>
                  <PageFormulaireDepot />
                </RouteProtegee>
              }
            />
            <Route
              path="/paiement/retour"
              element={
                <RouteProtegee role={ROLES.PROMOTEUR} authentifie={authentifie}>
                  <PagePaiementRetour />
                </RouteProtegee>
              }
            />
            <Route
              path="/paiement/:idDemande"
              element={
                <RouteProtegee role={ROLES.PROMOTEUR} authentifie={authentifie}>
                  <PagePaiement />
                </RouteProtegee>
              }
            />
            <Route
              path="/renouveler/:numero?"
              element={
                <RouteProtegee role={ROLES.PROMOTEUR} authentifie={authentifie}>
                  <PageRenouvellerAccreditation />
                </RouteProtegee>
              }
            />
            <Route
              path="/instruction"
              element={
                <RouteProtegee role={ROLES.AGENT} authentifie={authentifie}>
                  <PageInstruction />
                </RouteProtegee>
              }
            />
            <Route
              path="/instruction/:idDemande"
              element={
                <RouteProtegee role={ROLES.AGENT} authentifie={authentifie}>
                  <PageInstructionDetail />
                </RouteProtegee>
              }
            />
            <Route
              path="/admin"
              element={
                <RouteProtegee role={ROLES.ADMIN} authentifie={authentifie}>
                  <PageAdmin />
                </RouteProtegee>
              }
            />
            <Route
              path="/admin/dashboard"
              element={
                <RouteProtegee role={ROLES.ADMIN} authentifie={authentifie}>
                  <PageTableauDeBordAdmin />
                </RouteProtegee>
              }
            />
          </Routes>
        </main>
        <PiedDePage />
      </div>
    </BrowserRouter>
  );
}

// -----------------------------------------------------------------------------
// Garde de route : redirige vers l'accueil si non connecté, affiche la page
// "Accès refusé" si connecté mais sans le bon rôle.
// -----------------------------------------------------------------------------
function RouteProtegee({
  role,
  authentifie,
  children,
}: {
  // Un rôle unique, ou une liste (l'accès est accordé si l'un d'eux suffit).
  role: string | string[];
  authentifie: boolean;
  children: React.ReactNode;
}) {
  if (!authentifie) {
    return <Navigate to="/" replace />;
  }
  const rolesRequis = Array.isArray(role) ? role : [role];
  // L'ADMIN voit tout (accès supérieur).
  const autorise = rolesRequis.some((r) => hasRole(r)) || hasRole(ROLES.ADMIN);
  if (!autorise) {
    return <PageAccesRefuse roleAttendu={rolesRequis[0]} />;
  }
  return <>{children}</>;
}

// -----------------------------------------------------------------------------
// Redirection post-login : si l'utilisateur arrive sur l'accueil "/" alors
// qu'il est authentifié, on l'envoie automatiquement sur son tableau de bord.
// -----------------------------------------------------------------------------
function RedirectionPostLogin() {
  const location = useLocation();
  const navigate = useNavigate();

  useEffect(() => {
    if (location.pathname === '/') {
      const cible = pageAccueilSelonRole();
      if (cible !== '/') {
        navigate(cible, { replace: true });
      }
    }
    // On ne dépend que de pathname : on ne veut pas spammer la navigation
    // si le composant re-render pour d'autres raisons.
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [location.pathname]);

  return null;
}

// -----------------------------------------------------------------------------
// En-tête : deux rangs.
//   1. Barre supérieure légère avec slogan + actions utilisateur
//   2. Bandeau institutionnel vert avec navigation + drapeau
// -----------------------------------------------------------------------------
function EnTete({ authentifie }: { authentifie: boolean }) {
  return (
    <header className="shadow-sm">
      {/* --- Rang 1 : barre supérieure claire --- */}
      <div className="bg-emerald-50/80 border-b border-emerald-100">
        <div className="max-w-7xl mx-auto px-6 py-3 flex flex-col sm:flex-row sm:items-center justify-between gap-3">
          <Link to="/" className="leading-tight italic text-encre-claire text-sm">
            Plateforme nationale d'accréditation des établissements privés de recherche
          </Link>
          <div className="flex items-center gap-3 text-sm">
            {authentifie ? (
              <>
                <span className="text-encre-claire">
                  Bienvenue <span className="font-semibold text-encre">{getUsername()}</span>
                </span>
                <button
                  onClick={logout}
                  className="text-burkina-rouge font-semibold hover:underline flex items-center gap-1"
                >
                  <IconeDeconnexion className="w-4 h-4" /> Déconnexion
                </button>
              </>
            ) : (
              <button
                onClick={() => login()}
                className="text-burkina-vert font-semibold hover:underline"
              >
                Connexion
              </button>
            )}
          </div>
        </div>
      </div>

      {/* --- Rang 2 : bandeau institutionnel vert --- */}
      <div className="bg-gradient-burkina text-white">
        <div className="max-w-7xl mx-auto px-6 py-4 flex flex-col gap-4 sm:flex-row sm:items-center sm:justify-between">
          <Link to="/" className="flex items-center gap-3 group">
            <DrapeauBurkina
              size={36}
              className="rounded-sm shadow-sm group-hover:scale-105 transition-transform"
            />
            <div className="leading-tight">
              <div className="text-[10px] uppercase tracking-widest text-white/80">
                MESRI · DGRI · Burkina Faso
              </div>
              <div className="font-display font-bold text-base">
                Accréditation des établissements privés de recherche
              </div>
            </div>
          </Link>

          <nav className="flex items-center gap-1 text-sm">
          {/* Accueil et Répertoire masqués pour promoteur et agent (espaces dédiés). */}
          {!authentifie || (!hasRole(ROLES.PROMOTEUR) && !hasRole(ROLES.AGENT)) ? (
            <>
              <LienNav to="/">Accueil</LienNav>
              <div className="flex items-center gap-1">
                <LienNav to="/repertoire">Répertoire</LienNav>
                <GuideUtilisateur />
              </div>
            </>
          ) : (
            <GuideUtilisateur />
          )}
          {authentifie && (hasRole(ROLES.PROMOTEUR) || hasRole(ROLES.AGENT)) && (
            <LienNav to="/tableau-de-bord">Tableau de bord</LienNav>
          )}
          {authentifie && hasRole(ROLES.PROMOTEUR) && (
            <LienNav to="/demandes">Mes demandes</LienNav>
          )}
          {authentifie && hasRole(ROLES.AGENT) && (
            <LienNav to="/instruction">Instruction</LienNav>
          )}
          {authentifie && hasRole(ROLES.ADMIN) && (
            <>
              <LienNav to="/admin/dashboard">Tableau de bord</LienNav>
              <LienNav to="/admin">Paramétrage</LienNav>
            </>
          )}
          {/* Cloche de notifications SSE (promoteur + agent) */}
          {authentifie && (hasRole(ROLES.PROMOTEUR) || hasRole(ROLES.AGENT)) && (
            <NotificationBell />
          )}
          </nav>
        </div>
      </div>
      <div className="liseree-tricolore" />
    </header>
  );
}

function LienNav({ to, children }: { to: string; children: React.ReactNode }) {
  return (
    <NavLink
      to={to}
      end={to === '/'}
      className={({ isActive }) =>
        [
          'px-3 py-2 rounded-md transition-colors',
          isActive
            ? 'bg-white/15 text-white font-semibold'
            : 'text-white/85 hover:text-white hover:bg-white/10',
        ].join(' ')
      }
    >
      {children}
    </NavLink>
  );
}

// -----------------------------------------------------------------------------
// Pied de page institutionnel.
// -----------------------------------------------------------------------------
function PiedDePage() {
  return (
    <footer className="bg-encre text-sable-100 mt-12">
      <div className="liseree-tricolore" />
      <div className="max-w-7xl mx-auto px-6 py-8 flex flex-col gap-3 sm:flex-row sm:items-center sm:justify-between text-sm">
        <div className="flex items-center gap-3">
          <DrapeauBurkina size={28} />
          <div>
            <div className="font-semibold text-white">MESRI · DGRI</div>
            <div className="text-sable-300 text-xs">
              Direction Générale de la Recherche et de l'Innovation — Burkina Faso
            </div>
          </div>
        </div>
        <div className="flex items-center gap-2 text-xs text-sable-300">
          <span>v0.1.0</span>
        </div>
      </div>
    </footer>
  );
}
