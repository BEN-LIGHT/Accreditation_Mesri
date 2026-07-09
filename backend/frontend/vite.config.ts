import { defineConfig } from 'vite';
import react from '@vitejs/plugin-react';

// Configuration Vite — voir https://vitejs.dev/config/
export default defineConfig({
  plugins: [react()],
  server: {
    port: 5173,
    strictPort: true,
    // Proxy : toutes les requêtes /api/* sont redirigées vers le backend Spring Boot.
    // Évite les soucis CORS en développement.
    proxy: {
      '/api': {
        target: 'http://localhost:8083',
        changeOrigin: true,
        rewrite: (path) => path.replace(/^\/api/, '/service/api/dgri'),
      },
    },
  },
});
