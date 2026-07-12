package univ.gov.campusfaso.dgri_accreditation.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import univ.gov.campusfaso.dgri_accreditation.entities.TypeNotification;

import java.util.Optional;

@Repository
public interface TypeNotificationRepository extends JpaRepository<TypeNotification, Long> {

    /** Recherche un type de notification par son libellé (seedé en V3). */
    Optional<TypeNotification> findByLibelleTypeNotification(String libelle);
}
