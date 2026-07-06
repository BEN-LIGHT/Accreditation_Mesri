// Drapeau du Burkina Faso au format SVG inline.
// Composition : bande rouge en haut, bande verte en bas, étoile dorée au centre.
// Avantages du SVG inline : zéro requête HTTP, taille adaptable via la prop `size`.
export default function DrapeauBurkina({ size = 28, className }: { size?: number; className?: string }) {
  const width = size;
  const height = (size * 2) / 3; // ratio officiel 3:2
  return (
    <svg
      width={width}
      height={height}
      viewBox="0 0 300 200"
      xmlns="http://www.w3.org/2000/svg"
      className={className}
      aria-label="Drapeau du Burkina Faso"
      role="img"
    >
      {/* Bande rouge supérieure */}
      <rect width="300" height="100" fill="#CE1126" />
      {/* Bande verte inférieure */}
      <rect y="100" width="300" height="100" fill="#009E60" />
      {/* Étoile dorée à 5 branches centrée */}
      <polygon
        fill="#FCD116"
        points="150,70 161.76,105.34 199.05,105.34 168.65,127.32 180.42,162.66 150,140.68 119.58,162.66 131.35,127.32 100.95,105.34 138.24,105.34"
      />
    </svg>
  );
}
