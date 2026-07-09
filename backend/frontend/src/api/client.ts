import axios, { AxiosInstance } from 'axios';
import { getToken, rafraichirToken, login } from '../features/auth/keycloak';

// Client HTTP centralisé.
// - Intercepteur de requête : ajoute le Bearer token Keycloak.
// - Intercepteur de réponse : sur 401, tente un refresh token + rejoue
//   la requête une seule fois. Si le refresh échoue, redirige vers login.
export const apiClient: AxiosInstance = axios.create({
  baseURL: '/api',
  headers: { 'Content-Type': 'application/json' },
});

// --- Requête : injection du Bearer ---
apiClient.interceptors.request.use((config) => {
  const token = getToken();
  if (token) {
    config.headers = config.headers ?? {};
    config.headers.Authorization = `Bearer ${token}`;
  }
  return config;
});

// --- Réponse : refresh-on-401 ---
apiClient.interceptors.response.use(
  (reponse) => reponse,
  async (erreur) => {
    const config = erreur.config;
    if (
      erreur.response?.status === 401 &&
      !config._retry // n'essaie qu'une fois
    ) {
      config._retry = true;
      const ok = await rafraichirToken();
      if (ok) {
        const nouveau = getToken();
        if (nouveau) config.headers.Authorization = `Bearer ${nouveau}`;
        return apiClient(config);
      }
      // Refresh impossible → on relance le login.
      login(window.location.href);
    }
    return Promise.reject(erreur);
  },
);
