/** @type {import('tailwindcss').Config} */
// Design system inspiré du portail Campus Faso :
// - palette tirée du drapeau burkinabè (rouge / vert / or) ;
// - neutres chauds pour fonds et cartes ;
// - dégradés institutionnels pour l'identité visuelle.
export default {
  content: ['./index.html', './src/**/*.{ts,tsx}'],
  theme: {
    extend: {
      colors: {
        // Couleurs nationales (valeurs officielles du drapeau).
        burkina: {
          rouge:   '#CE1126',
          vert:    '#009E60',
          or:      '#FCD116',
        },
        // Alias rétro-compatibles avec l'ancien thème.
        mesri: {
          rouge: '#CE1126',
          vert:  '#009E60',
          jaune: '#FCD116',
          bleu:  '#0B3D91',
        },
        // Neutres chauds (fond papier, cartes, séparateurs).
        sable: {
          50:  '#FBF8F3',
          100: '#F3EEE3',
          200: '#E7DFCB',
          300: '#CDC0A0',
          400: '#A89373',
          500: '#7C6A4A',
        },
        // Anthracite pour le texte principal.
        encre: {
          DEFAULT: '#1F2937',
          claire:  '#374151',
        },
      },
      fontFamily: {
        sans: ['Inter', 'system-ui', '-apple-system', 'Segoe UI', 'Roboto', 'sans-serif'],
        display: ['"Plus Jakarta Sans"', 'Inter', 'system-ui', 'sans-serif'],
      },
      boxShadow: {
        carte: '0 1px 3px rgba(0,0,0,0.04), 0 8px 24px -8px rgba(0,0,0,0.08)',
        eleve: '0 10px 30px -10px rgba(0,158,96,0.25)',
      },
      backgroundImage: {
        // Dégradé subtil "drapeau" pour les bandeaux d'en-tête.
        'gradient-burkina':
          'linear-gradient(135deg, #009E60 0%, #00794A 50%, #006B41 100%)',
        // Bande tricolore fine (à utiliser comme liseré).
        'liseree-burkina':
          'linear-gradient(90deg, #CE1126 0%, #CE1126 33%, #FCD116 33%, #FCD116 66%, #009E60 66%, #009E60 100%)',
        // Dégradé doux pour hero / pages publiques.
        'gradient-hero':
          'radial-gradient(ellipse at top left, rgba(0,158,96,0.12), transparent 60%), radial-gradient(ellipse at bottom right, rgba(252,209,22,0.18), transparent 60%)',
      },
      animation: {
        'fade-in': 'fadeIn 0.4s ease-out',
        'slide-up': 'slideUp 0.5s ease-out',
      },
      keyframes: {
        fadeIn: {
          '0%': { opacity: '0' },
          '100%': { opacity: '1' },
        },
        slideUp: {
          '0%': { opacity: '0', transform: 'translateY(8px)' },
          '100%': { opacity: '1', transform: 'translateY(0)' },
        },
      },
    },
  },
  plugins: [],
};
