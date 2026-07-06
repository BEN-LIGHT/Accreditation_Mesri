import { useState } from 'react';
import { hasRole, ROLES } from '../features/auth/keycloak';

// -----------------------------------------------------------------------------
// Guide utilisateur contextuel : icône (?) dans la nav.
// Au clic, ouvre une modale plein écran montrant les étapes clés du parcours
// utilisateur — adaptées au rôle de la personne connectée.
//
// Pourquoi un composant à part : il sera utilisé dans le header global et
// pourrait aussi être réutilisé en bas de pages (« Besoin d'aide ? »).
// -----------------------------------------------------------------------------

type Etape = {
  num: number;
  titre: string;
  description: string;
  emoji: string;
};

// Les contenus sont volontairement inlines : la longueur reste modeste et
// éviter d'aller chercher en BDD pour un guide statique simplifie la livraison.
const ETAPES_PROMOTEUR: Etape[] = [
  { num: 1, titre: 'Créer une demande', emoji: '📝',
    description: 'Depuis « Mes demandes », cliquez sur « Nouvelle demande ». Un brouillon est créé automatiquement et sauvegardé en continu.' },
  { num: 2, titre: 'Remplir les 6 étapes', emoji: '📋',
    description: 'Renseignez successivement Établissement, Demande, Pièces, Promoteur, Équipe, puis Récapitulatif. Vous pouvez quitter et revenir à tout moment, le brouillon est conservé.' },
  { num: 3, titre: 'Soumettre le dossier', emoji: '🚀',
    description: 'À la 6ᵉ étape, cochez les déclarations et cliquez sur « Soumettre la demande ». Le statut passe à SOUMISE.' },
  { num: 4, titre: 'Payer les frais d\'analyse', emoji: '💳',
    description: '50 000 FCFA via Mobile Money, carte ou virement (simulation Faso Arzéka). Une popup confirme le paiement et place le dossier en attente d\'instruction.' },
  { num: 5, titre: 'Suivre l\'instruction', emoji: '👀',
    description: 'Le statut évolue en EN_INSTRUCTION puis EN_EVALUATION. Vous recevez des notifications dans votre tableau de bord et par email à chaque changement.' },
  { num: 6, titre: 'Recevoir la décision', emoji: '✅',
    description: 'Si la commission accepte, votre dossier passe à ACCRÉDITÉE et un numéro d\'arrêté vous est attribué. Sinon : compléments demandés ou rejet motivé.' },
  { num: 7, titre: 'Télécharger l\'arrêté', emoji: '📄',
    description: 'En cas d\'accréditation, un bouton « Arrêté PDF » apparaît sur votre dossier. Le PDF officiel contient le numéro, un QR code de vérification et la durée de validité (5 ans).' },
];

const ETAPES_AGENT: Etape[] = [
  { num: 1, titre: 'Consulter la file des dossiers', emoji: '📂',
    description: 'L\'espace « Instruction » liste tous les dossiers soumis (les brouillons restent invisibles, ils appartiennent au promoteur).' },
  { num: 2, titre: 'Démarrer l\'instruction', emoji: '🚀',
    description: 'Cliquez sur « Démarrer l\'instruction ». Le statut passe automatiquement à EN_INSTRUCTION et la fiche détaillée du dossier s\'ouvre.' },
  { num: 3, titre: 'Vérifier les pièces', emoji: '🔍',
    description: 'Sur la page détail, consultez Promoteur · Établissement · Type de demande, puis ouvrez chaque pièce justificative dans un nouvel onglet via le bouton « Ouvrir ».' },
  { num: 4, titre: 'Valider ou rejeter', emoji: '⚖️',
    description: 'Deux décisions : « ✅ Valider » (transmet à la commission) ou « ❌ Rejeter » (avec choix entre demande de compléments motivée et rejet total).' },
  { num: 5, titre: 'Exporter les données', emoji: '📥',
    description: 'Après validation, une modale propose un export CSV complet du dossier — utile pour la commission et l\'archivage hors plateforme.' },
  { num: 6, titre: 'Uploader les résultats de délibération', emoji: '📤',
    description: 'Une fois la commission réunie, déposez le PDF (ou tout autre fichier) de la délibération. Le statut passe à RESULTATS_UPLOADES.' },
  { num: 7, titre: 'Accréditer + générer l\'arrêté', emoji: '🎉',
    description: 'Cliquez sur « Accréditer & générer l\'arrêté ». Un PDF officiel avec numéro BUR-RES-AAAA-XXXX et QR code est créé automatiquement, le promoteur est notifié.' },
];

const ETAPES_ADMIN: Etape[] = [
  { num: 1, titre: 'Définir les critères d\'éligibilité', emoji: '🎯',
    description: 'Ajoutez les pièces et conditions requises par type de demande. Niveau : OBLIGATOIRE, RECOMMANDÉ ou INFORMATIF.' },
  { num: 2, titre: 'Paramétrer les tarifs', emoji: '💰',
    description: 'Saisissez le montant des frais d\'analyse pour chaque type de demande, avec date d\'entrée en vigueur.' },
  { num: 3, titre: 'Gérer les types de demande', emoji: '📑',
    description: 'Catalogue des types affichés au promoteur (création, ouverture, transfert, extension, etc.).' },
  { num: 4, titre: 'Gérer les domaines de recherche', emoji: '🔬',
    description: 'Référentiel utilisé pour qualifier les établissements et filtrer le répertoire public.' },
  { num: 5, titre: 'Auditer les actions', emoji: '🛡️',
    description: 'Toutes les actions (créations, modifications, transitions de workflow) sont tracées dans le journal d\'audit immuable.' },
];

export default function GuideUtilisateur({ classeIcone = '' }: { classeIcone?: string }) {
  const [ouvert, setOuvert] = useState(false);

  // Détection du rôle pour adapter le contenu. L'ordre des if matche la
  // hiérarchie d'accès : un ADMIN voit aussi le guide AGENT en bonus.
  const role = hasRole(ROLES.ADMIN)
    ? 'admin'
    : hasRole(ROLES.AGENT)
    ? 'agent'
    : hasRole(ROLES.PROMOTEUR)
    ? 'promoteur'
    : 'visiteur';

  const etapes =
    role === 'admin'
      ? ETAPES_ADMIN
      : role === 'agent'
      ? ETAPES_AGENT
      : ETAPES_PROMOTEUR; // visiteur voit aussi le parcours promoteur (intro)

  const titre =
    role === 'admin'
      ? 'Guide Administrateur'
      : role === 'agent'
      ? 'Guide Agent DGRI'
      : role === 'promoteur'
      ? 'Guide Promoteur'
      : 'Comment fonctionne la plateforme';

  return (
    <>
      <button
        onClick={() => setOuvert(true)}
        title="Besoin d'aide ? Voir le guide d'utilisation"
        aria-label="Ouvrir le guide d'utilisation"
        className={[
          'inline-flex items-center justify-center w-7 h-7 rounded-full',
          'bg-white/15 text-white hover:bg-white/25 transition-colors',
          'text-sm font-bold',
          classeIcone,
        ].join(' ')}
      >
        ?
      </button>

      {ouvert && (
        <div
          role="dialog"
          aria-modal="true"
          className="fixed inset-0 z-50 flex items-start justify-center bg-encre/60 p-4 animate-fade-in overflow-y-auto"
          onClick={() => setOuvert(false)}
        >
          {/* stopPropagation : clic sur la carte ne ferme pas la modale */}
          <div
            className="bg-white rounded-xl max-w-2xl w-full my-8 shadow-eleve"
            onClick={(ev) => ev.stopPropagation()}
          >
            <div className="flex items-start justify-between p-6 border-b border-sable-100">
              <div>
                <div className="text-xs uppercase tracking-wider text-burkina-vert font-semibold">
                  Aide contextuelle
                </div>
                <h2 className="text-2xl font-bold text-encre mt-1">{titre}</h2>
                <p className="text-sm text-encre-claire mt-1">
                  Suivez ces étapes clés pour mener à bien votre parcours sur la plateforme.
                </p>
              </div>
              <button
                onClick={() => setOuvert(false)}
                aria-label="Fermer le guide"
                className="text-encre-claire hover:text-encre text-2xl leading-none px-2"
              >
                ×
              </button>
            </div>

            <ol className="p-6 space-y-4">
              {etapes.map((e) => (
                <li
                  key={e.num}
                  className="flex gap-4 p-4 rounded-lg bg-sable-50 border border-sable-100"
                >
                  <div className="shrink-0 w-10 h-10 rounded-full bg-burkina-vert text-white flex items-center justify-center font-bold">
                    {e.num}
                  </div>
                  <div className="min-w-0">
                    <div className="font-semibold text-encre flex items-center gap-2">
                      <span>{e.emoji}</span>
                      <span>{e.titre}</span>
                    </div>
                    <p className="text-sm text-encre-claire mt-1 leading-relaxed">
                      {e.description}
                    </p>
                  </div>
                </li>
              ))}
            </ol>

            <div className="p-6 border-t border-sable-100 bg-sable-50 rounded-b-xl text-center">
              <button
                onClick={() => setOuvert(false)}
                className="text-burkina-vert font-semibold hover:underline"
              >
                J'ai compris, fermer
              </button>
            </div>
          </div>
        </div>
      )}
    </>
  );
}
