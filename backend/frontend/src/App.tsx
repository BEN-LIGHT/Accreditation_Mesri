import { useEffect, useState, lazy, Suspense } from 'react';
import {
  BrowserRouter,
  Routes,
  Route,
  NavLink,
  Navigate,
  Link,
  useLocation,
} from 'react-router-dom';
import {
  initKeycloak,
  hasRole,
  logout,
  getUsername,
  login,
  ROLES,
} from './features/auth/keycloak';
import DrapeauBurkina from './components/DrapeauBurkina';
import Bouton from './components/Bouton';
import GuideUtilisateur from './components/GuideUtilisateur';
import NotificationBell from './components/NotificationBell';
import { IconeDeconnexion } from './components/Icone';
// Portail « Campus DBAC » : page d'accueil (hub de services) pour l'utilisateur
// connecté. Importé statiquement car c'est le premier écran post-login.
import PagePortail from './pages/PagePortail';

// Chargement paresseux (code-splitting) : chaque page devient un chunk JS
// séparé, téléchargé uniquement quand l'utilisateur visite sa route. Cela
// évite d'embarquer tout l'applicatif — dont les libs lourdes comme recharts
// (tableaux de bord) — dans le bundle initial. Voir <Suspense> plus bas.
const PageDemandes = lazy(() => import('./pages/PageDemandes'));
const PageInstruction = lazy(() => import('./pages/PageInstruction'));
const PageInstructionDetail = lazy(() => import('./pages/PageInstructionDetail'));
const PageRepertoire = lazy(() => import('./pages/PageRepertoire'));
const PageAdmin = lazy(() => import('./pages/PageAdmin'));
const PageTableauDeBordAdmin = lazy(() => import('./pages/PageTableauDeBordAdmin'));
const PageAccueil = lazy(() => import('./pages/PageAccueil'));
const PageTableauDeBord = lazy(() => import('./pages/PageTableauDeBord'));
const PageAccesRefuse = lazy(() => import('./pages/PageAccesRefuse'));
const PageFormulaireDepot = lazy(() => import('./features/depot/PageFormulaireDepot'));
const PagePaiement = lazy(() => import('./pages/PagePaiement'));
const PagePaiementRetour = lazy(() => import('./pages/PagePaiementRetour'));
const PageRenouvellerAccreditation = lazy(() => import('./pages/PageRenouvellerAccreditation'));
const PageCommissaire = lazy(() => import('./pages/PageCommissaire'));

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
      <Contenu authentifie={authentifie} />
    </BrowserRouter>
  );
}

// Contenu rendu À L'INTÉRIEUR du Router (nécessaire pour useLocation).
// - Utilisateur connecté sur « / » → portail « Campus DBAC » plein écran
//   (sans l'en-tête applicatif : c'est un hub de services).
// - Sinon → coquille applicative habituelle (en-tête + routes + pied de page).
function Contenu({ authentifie }: { authentifie: boolean }) {
  const location = useLocation();
  if (authentifie && location.pathname === '/') {
    return <PagePortail />;
  }
  return (
      <div className="min-h-screen flex flex-col">
        <EnTete authentifie={authentifie} />
        <main className="flex-grow max-w-7xl w-full mx-auto px-6 py-10 animate-fade-in">
          {/* Suspense : écran d'attente le temps que le chunk de la page
              demandée soit téléchargé (code-splitting via lazy() ci-dessus). */}
          <Suspense fallback={<ChargementPage />}>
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
              path="/commissaire"
              element={
                <RouteProtegee role={ROLES.COMMISSAIRE} authentifie={authentifie}>
                  <PageCommissaire />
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
          </Suspense>
        </main>
        <PiedDePage />
      </div>
  );
}

// Écran d'attente affiché pendant le chargement d'un chunk de page (Suspense).
function ChargementPage() {
  return (
    <div className="flex flex-col items-center justify-center py-24 gap-4">
      <DrapeauBurkina size={48} className="rounded shadow animate-pulse" />
      <div className="text-encre-claire animate-fade-in">Chargement…</div>
    </div>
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
          {/* Retour au portail « Campus DBAC » (hub de services), pour tout
              utilisateur connecté — équivalent du bouton « Services ». */}
          {authentifie && <LienNav to="/">⧉ Services</LienNav>}
          {/* Accueil et Répertoire masqués pour promoteur, agent et commissaire (espaces dédiés). */}
          {!authentifie || (!hasRole(ROLES.PROMOTEUR) && !hasRole(ROLES.AGENT) && !hasRole(ROLES.COMMISSAIRE)) ? (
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
          {authentifie && hasRole(ROLES.COMMISSAIRE) && (
            <LienNav to="/commissaire">Mes dossiers assignés</LienNav>
          )}
          {authentifie && hasRole(ROLES.ADMIN) && (
            <>
              <LienNav to="/admin/dashboard">Tableau de bord</LienNav>
              <LienNav to="/admin">Paramétrage</LienNav>
            </>
          )}
          {/* Cloche de notifications (promoteur + agent + commissaire) */}
          {authentifie && (hasRole(ROLES.PROMOTEUR) || hasRole(ROLES.AGENT) || hasRole(ROLES.COMMISSAIRE)) && (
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
