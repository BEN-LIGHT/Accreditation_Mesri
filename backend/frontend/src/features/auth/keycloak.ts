import Keycloak from 'keycloak-js';

// Configuration du client Keycloak. Les valeurs proviennent normalement
// de variables d'environnement Vite (préfixe VITE_). À défaut, on utilise
// les valeurs locales de développement (voir docker-compose.yml).
const KEYCLOAK_URL = import.meta.env.VITE_KEYCLOAK_URL ?? 'http://localhost:8080';
const KEYCLOAK_REALM = import.meta.env.VITE_KEYCLOAK_REALM ?? 'mesri';
export const KEYCLOAK_CLIENT_ID = import.meta.env.VITE_KEYCLOAK_CLIENT_ID ?? 'accreditation-frontend';

const keycloak = new Keycloak({
  url: KEYCLOAK_URL,
  realm: KEYCLOAK_REALM,
  clientId: KEYCLOAK_CLIENT_ID,
});

// Noms exacts des rôles définis dans le realm Keycloak (voir
// docker/keycloak/realm-mesri.json).
export const ROLES = {
  ADMIN: 'ADMIN',
  AGENT: 'AGENT_INSTRUCTEUR',
  PROMOTEUR: 'PROMOTEUR',
  COMMISSAIRE: 'COMMISSAIRE_EXPERT',
} as const;

// Garde-fou contre le double appel d'init() : React StrictMode en mode
// développement monte et démonte chaque composant deux fois, ce qui
// déclenche deux appels à initKeycloak(). Or keycloak-js ne supporte
// pas la double initialisation et lève une erreur.
let promesseInit: Promise<boolean> | null = null;

// Initialise Keycloak en mode silencieux (check-sso) : redirige vers la
// page de login uniquement si une route protégée le demande.
// Active aussi un refresh automatique du token toutes les minutes
// (Keycloak refresh si la durée restante < 70 s).
export function initKeycloak(): Promise<boolean> {
  if (promesseInit) return promesseInit; // Déjà en cours ou terminé : on renvoie le même résultat.

  promesseInit = (async () => {
    try {
      const authentifie = await keycloak.init({
        onLoad: 'check-sso',
        silentCheckSsoRedirectUri: window.location.origin + '/silent-check-sso.html',
        pkceMethod: 'S256',
      });

      if (authentifie) {
        // Refresh proactif toutes les 60 s.
        setInterval(() => {
          keycloak.updateToken(70).catch(() => {
            console.warn('Refresh token impossible, déconnexion forcée');
            keycloak.logout();
          });
        }, 60_000);
      }
      return authentifie;
    } catch (e) {
      console.error('Échec init Keycloak', e);
      promesseInit = null; // Permet une nouvelle tentative en cas d'erreur.
      return false;
    }
  })();

  return promesseInit;
}

/**
 * Force le rafraîchissement du token. Utile depuis un intercepteur axios
 * sur réponse 401.
 */
export async function rafraichirToken(): Promise<boolean> {
  try {
    return await keycloak.updateToken(0);
  } catch {
    return false;
  }
}

// Déclenche le login Keycloak. `redirectUri` permet de revenir sur une
// page spécifique après authentification (par défaut : l'origine).
export function login(redirectUri?: string) {
  keycloak.login({ redirectUri: redirectUri ?? window.location.origin });
}

export function logout() {
  keycloak.logout({ redirectUri: window.location.origin });
}

export function getToken(): string | undefined {
  return keycloak.token;
}

function extraireRoles(): string[] {
  const realmRoles = keycloak.tokenParsed?.realm_access?.roles ?? [];
  const resourceRoles = Object.values(keycloak.tokenParsed?.resource_access ?? {})
    .flatMap((access) => (access as any)?.roles ?? []);
  return Array.from(new Set([...realmRoles, ...resourceRoles]));
}

export function getRoles(): string[] {
  return extraireRoles();
}

export function hasRole(role: string): boolean {
  return getRoles().includes(role);
}

export function getUsername(): string | undefined {
  return keycloak.tokenParsed?.preferred_username;
}

export function getEmail(): string | undefined {
  return keycloak.tokenParsed?.email;
}

export function getNomComplet(): string | undefined {
  return keycloak.tokenParsed?.name;
}

/**
 * Détermine la page de destination après login en fonction du rôle.
 * Priorité : ADMIN > AGENT > PROMOTEUR. Cohérent avec la hiérarchie
 * d'accès côté backend.
 */
export function pageAccueilSelonRole(): string {
  if (hasRole(ROLES.ADMIN)) return '/admin/dashboard';
  // Promoteur et agent atterrissent sur leur tableau de bord (synthèse),
  // d'où ils accèdent à leurs listes respectives.
  if (hasRole(ROLES.AGENT)) return '/tableau-de-bord';
  if (hasRole(ROLES.PROMOTEUR)) return '/tableau-de-bord';
  if (hasRole(ROLES.COMMISSAIRE)) return '/commissaire';
  return '/';
}
