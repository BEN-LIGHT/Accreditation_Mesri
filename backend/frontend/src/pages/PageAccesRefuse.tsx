import { Link } from 'react-router-dom';
import Carte from '../components/Carte';
import Bouton from '../components/Bouton';
import { IconeAlerte } from '../components/Icone';
import { getRoles } from '../features/auth/keycloak';

// Page affichée quand un utilisateur connecté tente d'accéder à un
// espace réservé à un autre rôle.
export default function PageAccesRefuse({ roleAttendu }: { roleAttendu: string }) {
  const mesRoles = getRoles();
  return (
    <Carte className="p-10 text-center max-w-xl mx-auto">
      <IconeAlerte className="w-14 h-14 mx-auto text-burkina-rouge" />
      <h1 className="text-2xl font-bold text-encre mt-4">Accès refusé</h1>
      <p className="text-encre-claire mt-2">
        Cet espace est réservé au rôle <strong>{roleAttendu}</strong>.
      </p>
      <p className="text-sm text-encre-claire mt-2">
        Votre compte porte les rôles : {mesRoles.length > 0 ? mesRoles.join(', ') : 'aucun'}.
      </p>
      <div className="mt-6 flex gap-3 justify-center">
        <Link to="/">
          <Bouton variante="secondary">Retour à l'accueil</Bouton>
        </Link>
      </div>
    </Carte>
  );
}
