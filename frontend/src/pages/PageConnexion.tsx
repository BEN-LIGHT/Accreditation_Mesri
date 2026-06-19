import { Link } from 'react-router-dom';
import { login } from '../features/auth/keycloak';
import DrapeauBurkina from '../components/DrapeauBurkina';
import { IconeAgent, IconeAdmin } from '../components/Icone';
import type { ReactNode } from 'react';

// Page de sélection du profil avant redirection vers Keycloak.
// L'utilisateur choisit qui il est → login() le redirige vers Keycloak,
// qui gère l'authentification réelle (username + mot de passe).
export default function PageConnexion() {
  return (
    <div className="min-h-[80vh] flex flex-col items-center justify-center py-12 px-4">

      {/* En-tête institutionnel */}
      <div className="flex flex-col items-center gap-3 mb-10 text-center animate-slide-up">
        <DrapeauBurkina size={48} className="rounded shadow-md" />
        <div>
          <p className="text-xs uppercase tracking-widest font-semibold text-encre-claire">
            MESRI · DGRI · Burkina Faso
          </p>
          <h1 className="mt-1 font-display text-3xl sm:text-4xl font-extrabold text-encre leading-tight">
            Bienvenue sur la plateforme
          </h1>
          <p className="mt-2 text-encre-claire text-base max-w-lg mx-auto leading-relaxed">
            Pour continuer, sélectionnez votre profil. Vous serez redirigé vers
            l'authentification sécurisée du MESRI.
          </p>
        </div>
      </div>

      {/* 3 cartes profil */}
      <div className="grid sm:grid-cols-3 gap-5 w-full max-w-4xl animate-fade-in">

        <CarteConnexion
          gradient="from-emerald-600 to-teal-700"
          icone={<IconeAgent className="w-10 h-10 text-white" />}
          titre="Promoteur"
          sousTitre="Établissement privé de recherche"
          description="Déposez et suivez vos demandes d'accréditation, téléchargez vos arrêtés officiels."
          actions={[
            { label: 'Se connecter', principale: true },
          ]}
        />

        <CarteConnexion
          gradient="from-blue-600 to-blue-800"
          icone={<IconeInstructeur className="w-10 h-10 text-white" />}
          titre="Agent DGRI"
          sousTitre="Direction Générale de la Recherche"
          description="Instruisez les dossiers, demandez des compléments et formulez les décisions."
          actions={[
            { label: 'Se connecter', principale: true },
          ]}
        />

        <CarteConnexion
          gradient="from-violet-600 to-indigo-700"
          icone={<IconeAdmin className="w-10 h-10 text-white" />}
          titre="Administrateur"
          sousTitre="Gestion de la plateforme"
          description="Paramétrez les critères, les tarifs et supervisez l'ensemble des activités."
          actions={[
            { label: 'Se connecter', principale: true },
          ]}
        />

      </div>

      {/* Note de sécurité */}
      <div className="mt-10 text-center text-xs text-encre-claire max-w-sm animate-fade-in">
        <span className="inline-flex items-center gap-1.5">
          <IconeVerrou className="w-3.5 h-3.5" />
          Connexion sécurisée via Keycloak · OAuth2 / OIDC
        </span>
        <br />
        Le rôle vous est attribué par l'administrateur de la plateforme.
      </div>

      {/* Retour accueil */}
      <Link
        to="/"
        className="mt-6 text-sm text-burkina-vert hover:underline font-medium"
      >
        ← Retour à l'accueil
      </Link>
    </div>
  );
}

// ---------------------------------------------------------------------------

interface Action {
  label: string;
  principale: boolean;
}

function CarteConnexion({
  gradient,
  icone,
  titre,
  sousTitre,
  description,
  actions,
}: {
  gradient: string;
  icone: ReactNode;
  titre: string;
  sousTitre: string;
  description: string;
  actions: Action[];
}) {
  return (
    <div
      className={`
        relative overflow-hidden rounded-2xl
        bg-gradient-to-br ${gradient}
        p-6 flex flex-col gap-4
        shadow-lg hover:shadow-xl
        hover:-translate-y-1
        transition-all duration-200
        group
      `}
    >
      {/* Cercle décoratif en fond */}
      <div className="pointer-events-none absolute -right-8 -top-8 w-36 h-36 rounded-full bg-white/10" />
      <div className="pointer-events-none absolute -left-4 -bottom-6 w-24 h-24 rounded-full bg-black/10" />

      {/* Icône */}
      <div className="relative w-16 h-16 rounded-2xl bg-white/20 flex items-center justify-center shadow-inner">
        {icone}
      </div>

      {/* Texte */}
      <div className="relative flex-1 space-y-1">
        <h2 className="font-bold text-white text-xl">{titre}</h2>
        <p className="text-white/70 text-xs font-medium uppercase tracking-wide">{sousTitre}</p>
        <p className="text-white/85 text-sm leading-relaxed pt-1">{description}</p>
      </div>

      {/* Bouton */}
      {actions.map((a) => (
        <button
          key={a.label}
          onClick={() => login()}
          className="
            relative w-full py-2.5 rounded-xl font-semibold text-sm
            bg-white/20 text-white border border-white/30
            hover:bg-white hover:text-gray-800
            active:scale-95
            transition-all duration-150
            focus:outline-none focus:ring-2 focus:ring-white/50
          "
        >
          {a.label} →
        </button>
      ))}
    </div>
  );
}

// ---------------------------------------------------------------------------
// Icônes locales complémentaires

function IconeInstructeur({ className }: { className?: string }) {
  return (
    <svg xmlns="http://www.w3.org/2000/svg" fill="none" viewBox="0 0 24 24"
      strokeWidth={1.8} stroke="currentColor" className={className ?? 'w-5 h-5'} aria-hidden="true">
      <path strokeLinecap="round" strokeLinejoin="round"
        d="M9 12h3.75M9 15h3.75M9 18h3.75m3 .75H18a2.25 2.25 0 0 0 2.25-2.25V6.108c0-1.135-.845-2.098-1.976-2.192a48.424 48.424 0 0 0-1.123-.08m-5.801 0c-.065.21-.1.433-.1.664 0 .414.336.75.75.75h4.5a.75.75 0 0 0 .75-.75 2.25 2.25 0 0 0-.1-.664m-5.8 0A2.251 2.251 0 0 1 13.5 2.25H15c1.012 0 1.867.668 2.15 1.586m-5.8 0c-.376.023-.75.05-1.124.08C9.095 4.01 8.25 4.973 8.25 6.108V8.25m0 0H4.875c-.621 0-1.125.504-1.125 1.125v11.25c0 .621.504 1.125 1.125 1.125h9.75c.621 0 1.125-.504 1.125-1.125V9.375c0-.621-.504-1.125-1.125-1.125H8.25ZM6.75 12h.008v.008H6.75V12Zm0 3h.008v.008H6.75V15Zm0 3h.008v.008H6.75V18Z" />
    </svg>
  );
}

function IconeVerrou({ className }: { className?: string }) {
  return (
    <svg xmlns="http://www.w3.org/2000/svg" fill="none" viewBox="0 0 24 24"
      strokeWidth={1.8} stroke="currentColor" className={className ?? 'w-5 h-5'} aria-hidden="true">
      <path strokeLinecap="round" strokeLinejoin="round"
        d="M16.5 10.5V6.75a4.5 4.5 0 1 0-9 0v3.75m-.75 11.25h10.5a2.25 2.25 0 0 0 2.25-2.25v-6.75a2.25 2.25 0 0 0-2.25-2.25H6.75a2.25 2.25 0 0 0-2.25 2.25v6.75a2.25 2.25 0 0 0 2.25 2.25Z" />
    </svg>
  );
}
