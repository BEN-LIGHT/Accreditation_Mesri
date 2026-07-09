import { useEffect, useState, useCallback } from 'react';
import { apiClient } from '../api/client';
import { ENDPOINTS } from '../api/endpoints';
import { getEmail, hasRole, ROLES } from '../features/auth/keycloak';

export interface NotifItem {
  id: number;
  message: string;
  lu: boolean;
  dateEnvoi: string;
  idDemande: number | null;
  typeLibelle: string | null;
}

// Intervalle de rafraîchissement de la cloche (polling REST).
// 20 s : compromis entre fraîcheur perçue et charge réseau.
//
// Pourquoi du polling et plus de SSE (EventSource) ?
// EventSource ne peut PAS envoyer d'en-tête « Authorization: Bearer ».
// En mode Keycloak, le flux /notifications/stream renvoyait donc 401 et
// ne se connectait jamais. apiClient (axios) injecte le token, lui : un
// simple refetch périodique fonctionne en environnement sécurisé.
const POLL_MS = 20_000;

export function useNotifications() {
  const [items, setItems] = useState<NotifItem[]>([]);
  const [nonLues, setNonLues] = useState(0);

  // Récupère les notifications depuis l'API REST.
  //  - Agent      : toutes les notifications "AGENT" (pas de filtre email).
  //  - Commissaire : ses notifications, filtrées par canal "COMMISSAIRE:<email>".
  //  - Promoteur  : ses notifications, filtrées par son email.
  const charger = useCallback(async () => {
    try {
      let url: string;
      let params: Record<string, string> = {};
      if (hasRole(ROLES.AGENT)) {
        url = ENDPOINTS.notificationsMesAgent;
      } else if (hasRole(ROLES.COMMISSAIRE)) {
        const email = getEmail();
        if (!email) return;
        url = ENDPOINTS.notificationsMesCommissaire;
        params = { email };
      } else {
        const email = getEmail();
        if (!email) return; // Pas connecté / pas d'identité : rien à charger.
        url = ENDPOINTS.notificationsMes;
        params = { email };
      }
      const rep = await apiClient.get<NotifItem[]>(url, { params });
      setItems(rep.data ?? []);
      setNonLues((rep.data ?? []).filter((n) => !n.lu).length);
    } catch {
      // silencieux : les notifications ne sont pas critiques pour l'UI.
    }
  }, []);

  // Bug A corrigé : chargement dès le montage, indépendant de tout flux SSE.
  // Bug B contourné : rafraîchissement périodique via REST authentifié.
  useEffect(() => {
    charger();
    const timer = setInterval(charger, POLL_MS);
    return () => clearInterval(timer);
  }, [charger]);

  const marquerLue = useCallback(async (id: number) => {
    try {
      await apiClient.put(ENDPOINTS.notificationLue(id));
      setItems((prev) => prev.map((n) => (n.id === id ? { ...n, lu: true } : n)));
      setNonLues((c) => Math.max(0, c - 1));
    } catch {/* silencieux */}
  }, []);

  const toutMarquerLu = useCallback(async () => {
    try {
      const email = getEmail();
      if (email) {
        const url = hasRole(ROLES.COMMISSAIRE)
          ? ENDPOINTS.notificationsToutLireCommissaire
          : ENDPOINTS.notificationsToutLire;
        await apiClient.put(url, null, { params: { email } });
      }
      setItems((prev) => prev.map((n) => ({ ...n, lu: true })));
      setNonLues(0);
    } catch {/* silencieux */}
  }, []);

  // `chargerInitial` conservé dans l'API publique pour compatibilité avec
  // d'éventuels appelants qui forcent un rafraîchissement manuel.
  return { items, nonLues, marquerLue, toutMarquerLu, chargerInitial: charger };
}
