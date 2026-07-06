// Utilitaire de téléchargement / ouverture de fichiers AUTHENTIFIÉS.
//
// Problème résolu : un simple <a href="/api/..."> déclenche une navigation
// native du navigateur qui NE PASSE PAS par axios. Or c'est l'intercepteur
// axios (voir client.ts) qui ajoute l'en-tête `Authorization: Bearer <token>`
// Keycloak. Résultat : les liens <a href> arrivaient sans token côté backend
// → 401/403 sur les endpoints protégés (@PreAuthorize).
//
// Ici on récupère donc le fichier en `blob` VIA apiClient (le token est ajouté,
// le refresh-on-401 est géré), puis on déclenche le téléchargement / l'ouverture
// à partir d'une URL objet locale (blob:) — qui, elle, n'a pas besoin de token.

import { apiClient } from './client';

// Extrait le nom de fichier de l'en-tête `Content-Disposition` renvoyé par le
// backend (ex. : `attachment; filename="arrete-BUR-RES-2026-0001.pdf"`).
// Renvoie undefined si l'en-tête est absent ou non parsable.
function nomDepuisHeaders(headers: any): string | undefined {
  const disposition: string | undefined =
    headers?.['content-disposition'] ?? headers?.['Content-Disposition'];
  if (!disposition) return undefined;

  // Gère la forme RFC 5987 (filename*=UTF-8''...) en priorité, puis la forme
  // simple filename="...".
  const etoile = /filename\*=(?:UTF-8'')?([^;]+)/i.exec(disposition);
  if (etoile?.[1]) {
    try {
      return decodeURIComponent(etoile[1].replace(/"/g, '').trim());
    } catch {
      /* on retombe sur la forme simple ci-dessous */
    }
  }
  const simple = /filename="?([^";]+)"?/i.exec(disposition);
  return simple?.[1]?.trim();
}

/**
 * Télécharge un fichier protégé et déclenche son enregistrement par le
 * navigateur (clic programmatique sur un <a download>).
 *
 * @param url        URL relative à la baseURL axios ('/api'), ex. ENDPOINTS.arretePdf(num)
 * @param nomFichier Nom de repli si le backend ne fournit pas de Content-Disposition.
 */
export async function telechargerFichier(url: string, nomFichier: string): Promise<void> {
  const reponse = await apiClient.get(url, { responseType: 'blob' });
  const nom = nomDepuisHeaders(reponse.headers) ?? nomFichier;

  const blobUrl = URL.createObjectURL(reponse.data);
  const lien = document.createElement('a');
  lien.href = blobUrl;
  lien.download = nom;
  document.body.appendChild(lien);
  lien.click();
  lien.remove();
  // Libère la mémoire associée à l'URL objet une fois le téléchargement lancé.
  URL.revokeObjectURL(blobUrl);
}

/**
 * Ouvre un fichier protégé dans un nouvel onglet (visualisation inline, ex.
 * PDF ou image). Comme pour le téléchargement, le fichier est d'abord récupéré
 * avec le token, puis affiché via une URL objet locale.
 */
export async function ouvrirFichier(url: string): Promise<void> {
  const reponse = await apiClient.get(url, { responseType: 'blob' });
  const blobUrl = URL.createObjectURL(reponse.data);
  window.open(blobUrl, '_blank', 'noopener,noreferrer');
  // On ne peut pas révoquer immédiatement (l'onglet a besoin de l'URL le temps
  // de charger). On laisse 60 s, largement suffisant.
  setTimeout(() => URL.revokeObjectURL(blobUrl), 60_000);
}
