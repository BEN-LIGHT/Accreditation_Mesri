package univ.gov.campusfaso.accreditations_service.dao.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import univ.gov.campusfaso.accreditations_service.dao.entity.DemandeAccreditation;

import java.util.List;

@Repository
public interface DemandeAccreditationRepository extends JpaRepository<DemandeAccreditation, Long> {

    /**
     * Toutes les demandes rattachées au promoteur dont l'email correspond.
     * Le "_" navigue dans l'association : DemandeAccreditation.promoteur.email.
     * Sert à filtrer le tableau de bord sur les demandes du promoteur connecté.
     */
    List<DemandeAccreditation> findByPromoteur_Email(String email);

    /**
     * Les autres demandes rattachées au même promoteur, hors le dossier en
     * cours. Alimente la vue "portefeuille promoteur" côté agent instructeur
     * (historique/renouvellements du même promoteur, visible depuis un
     * dossier en cours d'instruction).
     */
    List<DemandeAccreditation> findByPromoteur_IdPromoteurAndIdDemandeAccreditationNot(
            Long idPromoteur, Long idDemandeAccreditation);

    /**
     * Nombre de demandes créées par mois sur les 12 derniers mois.
     * Retourne des lignes [periode (String "YYYY-MM"), total (Long)].
     * Utilisé pour le graphique d'évolution mensuelle du tableau de bord admin.
     */
    @Query(value = """
            SELECT TO_CHAR(created_date AT TIME ZONE 'UTC', 'YYYY-MM') AS periode,
                   COUNT(*) AS total
            FROM demande_accreditation
            WHERE created_date >= NOW() - INTERVAL '12 months'
            GROUP BY periode
            ORDER BY periode ASC
            """, nativeQuery = true)
    List<Object[]> countParMoisDerniers12Mois();
}
