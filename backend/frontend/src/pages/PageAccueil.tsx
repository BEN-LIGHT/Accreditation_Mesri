import { Link } from 'react-router-dom';
import Carte from '../components/Carte';
import {
  IconeDocument,
  IconeRepertoire,
  IconeAgent,
  IconeFleche,
  IconeAdmin,
} from '../components/Icone';
import { login, hasRole, ROLES, getNomComplet } from '../features/auth/keycloak';
import type { ReactNode } from 'react';

export default function PageAccueil({ authentifie }: { authentifie: boolean }) {
  return (
    <div className="space-y-16">
      <HeroSection authentifie={authentifie} />
      <CartesEspaces authentifie={authentifie} />
      <CycleDeVieSection />
      <SectionPartenariat />
    </div>
  );
}

// --- Hero -----------------------------------------------------------------------
function HeroSection({ authentifie }: { authentifie: boolean }) {
  return (
    <section className="relative overflow-hidden rounded-2xl bg-gradient-hero border border-sable-200 px-8 py-16 sm:px-14 sm:py-24">
      {/* Blobs décoratifs */}
      <div className="pointer-events-none absolute inset-0 overflow-hidden">
        <div className="absolute -right-32 -top-32 h-[28rem] w-[28rem] rounded-full bg-emerald-500/10 blur-3xl" />
        <div className="absolute -bottom-20 right-1/3 h-72 w-72 rounded-full bg-teal-400/15 blur-2xl" />
        <div className="absolute -left-20 top-1/2 h-72 w-72 rounded-full bg-burkina-vert/8 blur-3xl" />
        <div className="absolute left-1/2 bottom-0 h-40 w-80 -translate-x-1/2 rounded-full bg-emerald-300/8 blur-2xl" />
      </div>

      <div className="relative z-10 grid lg:grid-cols-5 items-center gap-12">
        {/* Colonne principale */}
        <div className="lg:col-span-3 space-y-8 animate-slide-up">
          {/* Pill badge */}
          <div className="inline-flex items-center gap-2 px-4 py-1.5 rounded-full bg-white border border-sable-200 text-xs font-semibold text-burkina-vert shadow-sm">
            <span className="h-2 w-2 rounded-full bg-emerald-500 animate-pulse" />
            Service public en ligne · DGRI · MESRI
          </div>

          <div className="space-y-3">
            <p className="text-sm font-bold uppercase tracking-widest text-burkina-vert/70">
              Plateforme officielle d'accréditation
            </p>
            <h1 className="font-display text-4xl sm:text-5xl lg:text-6xl font-extrabold text-encre leading-[1.1]">
              Votre parcours vers la{' '}
              <span className="relative inline-block">
                <span className="text-burkina-vert">reconnaissance</span>
                <span className="absolute -bottom-1 left-0 right-0 h-[3px] rounded-full bg-gradient-to-r from-burkina-vert via-emerald-400 to-transparent opacity-60" />
              </span>
              {' '}commence ici
            </h1>
          </div>

          <p className="text-lg text-encre-claire leading-relaxed max-w-xl">
            Déposez votre dossier d'accréditation, suivez son instruction en temps réel
            et téléchargez votre arrêté officiel — sans déplacement, en toute traçabilité.
          </p>

          {authentifie && (
            <p className="text-sm text-encre-claire">
              Connecté en tant que{' '}
              <strong className="text-encre">{getNomComplet() ?? 'utilisateur'}</strong>.
            </p>
          )}

          <div className="flex flex-wrap items-center gap-4 pt-1">
            {authentifie ? (
              <BoutonRetourDashboard />
            ) : (
              <BoutonConnexion />
            )}
          </div>

          {/* Stats rapides */}
          {!authentifie && (
            <div className="flex flex-wrap gap-6 pt-2 text-sm text-encre-claire">
              <div>
                <span className="font-bold text-encre text-lg">100%</span> en ligne
              </div>
              <div className="border-l border-sable-200 pl-6">
                <span className="font-bold text-encre text-lg">3</span> types de profils
              </div>
              <div className="border-l border-sable-200 pl-6">
                <span className="font-bold text-encre text-lg">PDF</span> + QR Code officiel
              </div>
            </div>
          )}
        </div>

        {/* Stepper — visible lg+ uniquement */}
        <div className="hidden lg:block lg:col-span-2">
          <ParcoursStepper />
        </div>
      </div>
    </section>
  );
}

function BoutonConnexion() {
  return (
    <button
      onClick={() => login()}
      className="group inline-flex items-center gap-3 px-8 py-4 rounded-xl font-bold text-base text-white transition-all duration-200 active:scale-[0.98]"
      style={{
        background: 'linear-gradient(135deg, #10b981 0%, #047857 55%, #064e3b 100%)',
        boxShadow: '0 8px 28px -6px rgba(4, 120, 87, 0.55)',
      }}
      onMouseEnter={e => {
        (e.currentTarget as HTMLButtonElement).style.boxShadow = '0 12px 36px -6px rgba(4, 120, 87, 0.72)';
        (e.currentTarget as HTMLButtonElement).style.transform = 'translateY(-2px)';
      }}
      onMouseLeave={e => {
        (e.currentTarget as HTMLButtonElement).style.boxShadow = '0 8px 28px -6px rgba(4, 120, 87, 0.55)';
        (e.currentTarget as HTMLButtonElement).style.transform = 'translateY(0)';
      }}
    >
      <svg className="w-5 h-5" fill="none" viewBox="0 0 24 24" stroke="currentColor" strokeWidth={2.2}>
        <path strokeLinecap="round" strokeLinejoin="round" d="M15 3h4a2 2 0 012 2v14a2 2 0 01-2 2h-4M10 17l5-5-5-5M14 12H3" />
      </svg>
      Se connecter
      <svg className="w-4 h-4 transition-transform group-hover:translate-x-1" fill="none" viewBox="0 0 24 24" stroke="currentColor" strokeWidth={2.5}>
        <path strokeLinecap="round" strokeLinejoin="round" d="M13 7l5 5m0 0l-5 5m5-5H6" />
      </svg>
    </button>
  );
}

function BoutonRetourDashboard() {
  let cible = '/';
  let libelle = 'Accéder à mon espace';
  if (hasRole(ROLES.ADMIN)) {
    cible = '/admin';
    libelle = 'Tableau de bord Administrateur';
  } else if (hasRole(ROLES.AGENT)) {
    cible = '/instruction';
    libelle = 'Tableau de bord Agent DGRI';
  } else if (hasRole(ROLES.PROMOTEUR)) {
    cible = '/demandes';
    libelle = 'Tableau de bord Promoteur';
  }
  return (
    <Link
      to={cible}
      className="group inline-flex items-center gap-3 px-8 py-4 rounded-xl font-bold text-base text-white transition-all duration-200 active:scale-[0.98]"
      style={{
        background: 'linear-gradient(135deg, #10b981 0%, #047857 55%, #064e3b 100%)',
        boxShadow: '0 8px 28px -6px rgba(4, 120, 87, 0.55)',
      }}
    >
      <IconeFleche className="w-5 h-5" />
      {libelle}
    </Link>
  );
}

function ParcoursStepper() {
  const etapes = [
    { n: 1, titre: 'Dépôt en ligne',      desc: 'Formulaire complet + pièces jointes' },
    { n: 2, titre: 'Instruction DGRI',     desc: 'Vérification administrative' },
    { n: 3, titre: "Commission d'experts", desc: 'Évaluation indépendante' },
    { n: 4, titre: 'Arrêté officiel',      desc: 'PDF + QR code téléchargeables' },
  ];
  return (
    <div className="rounded-2xl bg-white/80 border border-sable-200 p-6 shadow-sm backdrop-blur-sm">
      <div className="mb-5 text-xs font-bold uppercase tracking-wider text-encre-claire">
        Votre parcours en 4 étapes
      </div>
      {etapes.map((e, i) => (
        <div key={e.n} className="flex gap-4">
          <div className="flex shrink-0 flex-col items-center">
            <div className="flex h-9 w-9 items-center justify-center rounded-full bg-burkina-vert text-sm font-bold text-white shadow-sm">
              {e.n}
            </div>
            {i < etapes.length - 1 && (
              <div className="mx-auto my-1 w-px flex-1 bg-burkina-vert/20" style={{ minHeight: '1.5rem' }} />
            )}
          </div>
          <div className="pb-5">
            <div className="text-sm font-semibold leading-tight text-encre">{e.titre}</div>
            <div className="mt-0.5 text-xs text-encre-claire">{e.desc}</div>
          </div>
        </div>
      ))}
    </div>
  );
}

// --- Trois espaces -----------------------------------------------------------
function CartesEspaces({ authentifie }: { authentifie: boolean }) {
  return (
    <section className="space-y-4">
      <h2 className="text-2xl font-bold text-encre">Accéder à votre espace</h2>
      <div className="grid sm:grid-cols-3 gap-5">
        <CarteEspace
          icone={<IconeRepertoire className="w-6 h-6 text-teal-600" />}
          couleur="from-teal-50 to-emerald-50 border-teal-200"
          couleurIcone="bg-teal-100"
          titre="Répertoire public"
          description="Liste consultable et exportable des établissements accrédités."
          action={<Link to="/repertoire" className="text-teal-700 font-semibold text-sm hover:underline">Consulter →</Link>}
        />
        <CarteEspace
          icone={<IconeDocument className="w-6 h-6 text-emerald-700" />}
          couleur="from-emerald-50 to-green-50 border-emerald-200"
          couleurIcone="bg-emerald-100"
          titre="Espace Promoteur"
          description="Déposez une nouvelle demande ou suivez vos dossiers en cours."
          action={
            authentifie && hasRole(ROLES.PROMOTEUR)
              ? <Link to="/demandes" className="text-emerald-700 font-semibold text-sm hover:underline">Mes demandes →</Link>
              : <button onClick={() => login()} className="text-emerald-700 font-semibold text-sm hover:underline">Se connecter →</button>
          }
        />
        <CarteEspace
          icone={<IconeAgent className="w-6 h-6 text-blue-700" />}
          couleur="from-blue-50 to-indigo-50 border-blue-200"
          couleurIcone="bg-blue-100"
          titre="Espace Agent DGRI"
          description="Instruction des dossiers, demandes de compléments, décisions."
          action={
            authentifie && hasRole(ROLES.AGENT)
              ? <Link to="/instruction" className="text-blue-700 font-semibold text-sm hover:underline">Instruction →</Link>
              : <button onClick={() => login()} className="text-blue-700 font-semibold text-sm hover:underline">Se connecter →</button>
          }
        />
        {authentifie && hasRole(ROLES.ADMIN) && (
          <CarteEspace
            icone={<IconeAdmin className="w-6 h-6 text-violet-700" />}
            couleur="from-violet-50 to-purple-50 border-violet-200"
            couleurIcone="bg-violet-100"
            titre="Administration"
            description="Paramétrage des critères, tarifs et supervision globale."
            action={<Link to="/admin" className="text-violet-700 font-semibold text-sm hover:underline">Paramétrage →</Link>}
          />
        )}
      </div>
    </section>
  );
}

function CarteEspace({
  icone,
  couleur,
  couleurIcone,
  titre,
  description,
  action,
}: {
  icone: ReactNode;
  couleur: string;
  couleurIcone: string;
  titre: string;
  description: string;
  action: ReactNode;
}) {
  return (
    <div className={`group rounded-xl border bg-gradient-to-br ${couleur} p-6 hover:shadow-md transition-all duration-200 hover:-translate-y-0.5`}>
      <div className={`w-11 h-11 rounded-xl ${couleurIcone} flex items-center justify-center mb-4 group-hover:scale-105 transition-transform`}>
        {icone}
      </div>
      <h3 className="font-semibold text-encre mb-1.5">{titre}</h3>
      <p className="text-sm text-encre-claire leading-relaxed mb-4">{description}</p>
      {action}
    </div>
  );
}

// --- Cycle de vie ------------------------------------------------------------
function CycleDeVieSection() {
  return (
    <section className="space-y-4">
      <h2 className="text-2xl font-bold text-encre">Le cycle d'une demande</h2>
      <Carte className="p-6">
        <ol className="grid sm:grid-cols-4 gap-4">
          {[
            { n: 1, t: 'Dépôt en ligne',        d: 'Renseignements + pièces jointes.' },
            { n: 2, t: 'Instruction DGRI',       d: 'Vérification administrative, demande de compléments si besoin.' },
            { n: 3, t: "Commission d'experts",   d: 'Évaluation hors plateforme (réunion physique).' },
            { n: 4, t: 'Arrêté + notification',  d: 'Génération automatique du PDF avec QR Code de vérification.' },
          ].map((etape) => (
            <li
              key={etape.n}
              className="flex flex-col gap-2 p-4 rounded-xl bg-sable-50 border border-sable-100 hover:border-burkina-vert/30 hover:bg-emerald-50/40 transition-colors"
            >
              <div className="w-9 h-9 rounded-full bg-burkina-vert text-white flex items-center justify-center font-bold text-sm shadow-sm">
                {etape.n}
              </div>
              <div className="font-semibold text-encre">{etape.t}</div>
              <div className="text-sm text-encre-claire">{etape.d}</div>
            </li>
          ))}
        </ol>
      </Carte>
    </section>
  );
}

// --- Partenariat MESRI -------------------------------------------------------
function SectionPartenariat() {
  return (
    <section>
      <Carte className="p-6 bg-emerald-50/40 border-emerald-200">
        <div className="text-sm text-encre-claire leading-relaxed">
          Cette plateforme est éditée par la Direction Générale de la Recherche
          et de l'Innovation (DGRI) du Ministère de l'Enseignement Supérieur,
          de la Recherche et de l'Innovation. Connectez-vous avec vos identifiants
          uniques pour accéder à l'ensemble des services en ligne du MESRI.
        </div>
      </Carte>
    </section>
  );
}
