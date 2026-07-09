import React from 'react';
import ReactDOM from 'react-dom/client';
import App from './App';
import './index.css';

// Point d'entrée de l'application : on monte le composant racine
// dans la div #root du index.html.
ReactDOM.createRoot(document.getElementById('root')!).render(
  <React.StrictMode>
    <App />
  </React.StrictMode>,
);
