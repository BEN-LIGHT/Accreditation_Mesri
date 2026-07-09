package univ.gov.campusfaso.accreditations_service.dao.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import univ.gov.campusfaso.accreditations_service.dao.entity.TypeNotification;

import java.util.Optional;

@Repository
public interface TypeNotificationRepository extends JpaRepository<TypeNotification, Long> {

    /** Recherche un type de notification par son libellé (seedé en V3). */
    Optional<TypeNotification> findByLibelleTypeNotification(String libelle);
}
