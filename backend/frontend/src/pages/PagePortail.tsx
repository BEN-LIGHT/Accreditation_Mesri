import { useNavigate } from 'react-router-dom';
import { getNomComplet, getUsername, logout, pageAccueilSelonRole } from '../features/auth/keycloak';
import logoCampusFasoHeader from '../assets/campus/CampusFaso_Logo.png';
import logoCampusFasoWb from '../assets/campus/campusfaso_logo_wb.png';
import fondBandeau from '../assets/campus/bg.jpg';
import iconeAccreditation from '../assets/campus/accreditation.svg';

// -----------------------------------------------------------------------------
// Portail « Plateforme intégrée - Campus DBAC ».
//
// Écran d'accueil (hub « Mes services ») affiché après connexion, reproduit
// fidèlement l'habillage Campus Faso (cf. campus-dbac/src/components/MenuHome.js
// et css/menuHome.css) mais réimplémenté dans la stack du projet (Tailwind,
// composant fonctionnel, Keycloak existant).
//
// L'application d'accréditation est branchée ici comme UN service : cliquer sur
// la carte « Accréditation » entre dans l'app (redirection selon le rôle).
// -----------------------------------------------------------------------------
export default function PagePortail() {
  const navigate = useNavigate();
  const nom = getNomComplet() ?? getUsername() ?? 'utilisateur';

  // Entrer dans le service Accréditation : on route vers l'espace correspondant
  // au rôle de l'utilisateur (promoteur, agent, commissaire, admin).
  function ouvrirAccreditation() {
    navigate(pageAccueilSelonRole());
  }

  return (
    <div
      className="min-h-screen flex flex-col text-[14px]"
      style={{ fontFamily: '"IBM Plex Sans", Arial, sans-serif' }}
    >
      {/* ---------- Header ---------- */}
      <header
        className="relative flex items-center justify-between px-5 py-2.5 shadow-[0_2px_4px_rgba(0,0,0,0.1)] z-10"
        style={{ backgroundColor: '#c3e7d1' }}
      >
        <div className="flex items-center gap-4">
          <button
            type="button"
            onClick={() => navigate('/')}
            className="flex items-center cursor-pointer"
            aria-label="Accueil Campus DBAC"
          >
            <img src={logoCampusFasoHeader} alt="CampusFaso" className="h-[45px] w-auto" />
          </button>
        </div>

        <span className="hidden md:block absolute left-1/2 -translate-x-1/2 text-[16px] font-bold text-[#222]">
          Plateforme intégrée - Campus DBAC
        </span>

        <div className="flex items-center gap-3 text-[13px]">
          <span className="text-[#222] hidden sm:inline">
            Bienvenue <span className="text-[#266c41] font-semibold">{nom}</span>
          </span>
          <button
            type="button"
            onClick={() => navigate('/')}
            className="cursor-pointer px-3.5 py-1.5 rounded font-medium text-[#222] transition-colors hover:bg-black/10"
          >
            <span className="mr-1.5">⧉</span>
            Services
          </button>
          <button
            type="button"
            onClick={() => logout()}
            className="cursor-pointer px-3.5 py-1.5 rounded font-semibold text-[#ea1d27] transition-colors hover:bg-[#ea1d27]/10"
          >
            Déconnexion
          </button>
        </div>
      </header>

      {/* ---------- Bandeau (sidenav Campus Faso, en bande horizontale) ---------- */}
      <div
        className="flex items-center justify-center px-5 py-6 min-h-[150px] bg-cover bg-left-top"
        style={{ backgroundImage: `url(${fondBandeau})` }}
      >
        <div className="text-center">
          <img src={logoCampusFasoWb} alt="CampusFaso" className="h-[70px] mx-auto mb-2.5" />
          <div className="text-white text-[13px] leading-[1.5] [text-shadow:0_1px_3px_rgba(0,0,0,0.5)]">
            Plateforme intégrée de <br />
            l'enseignement supérieur <br />
            et de la recherche
          </div>
        </div>
      </div>

      {/* ---------- Main : Mes services ---------- */}
      <main className="flex-1 p-5" style={{ backgroundColor: '#eaedf1' }}>
        <div className="text-[1.6rem] font-light text-[#333] m-5 mb-6">
          Mes <span className="font-bold text-[#266c41]">services</span>
        </div>

        <div className="grid gap-5 m-5 justify-start [grid-template-columns:repeat(auto-fill,minmax(280px,360px))]">
          <button
            type="button"
            onClick={ouvrirAccreditation}
            className="group flex items-center gap-4 p-5 bg-white text-left shadow-[0_1px_2px_rgba(0,0,0,0.06)] transition-all duration-300 hover:-translate-y-[3px] hover:shadow-[0_5px_5px_rgba(0,0,0,0.1)]"
          >
            <span className="flex items-center justify-center min-w-[50px]">
              <img
                src={iconeAccreditation}
                alt="Accréditation"
                className="w-10 h-10 transition-[filter] group-hover:[filter:invert(0.5)_sepia(1)_hue-rotate(100deg)_saturate(4)_brightness(1)]"
              />
            </span>
            <span className="flex-1 min-w-0">
              <h3 className="m-0 mb-1 text-[14px] font-semibold text-[#333]">Accréditation</h3>
              <p className="m-0 text-[12px] leading-snug text-[#888]">
                Dépôt, instruction et délivrance des arrêtés d'accréditation des
                établissements privés de recherche
              </p>
            </span>
          </button>

          {/* D'autres services (ex. Gestion des Accords) pourront être ajoutés ici. */}
        </div>
      </main>

      {/* ---------- Footer ---------- */}
      <footer
        className="px-5 py-4 text-center border-t border-[#ddd]"
        style={{ backgroundColor: '#eaedf1' }}
      >
        <ul className="list-none flex justify-center gap-5 m-0 mb-2.5 p-0">
          <li><a href="/" className="text-[#266c41] no-underline text-[13px] font-medium hover:text-[#ea1d27]">CGU</a></li>
          <li><a href="/" className="text-[#266c41] no-underline text-[13px] font-medium hover:text-[#ea1d27]">Politique de confidentialité</a></li>
          <li><a href="/" className="text-[#266c41] no-underline text-[13px] font-medium hover:text-[#ea1d27]">FAQ</a></li>
        </ul>
        <p className="m-0 text-[12px] text-[#707070]">&copy; 2026 · MESRI · Tous droits réservés</p>
      </footer>
    </div>
  );
}
