package univ.gov.campusfaso.accreditations_service.dao.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import univ.gov.campusfaso.accreditations_service.dao.entity.User;

import java.util.List;
import java.util.Optional;


@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    /**
     * recupere un utilisateur à travers sont userName.
     * @param userName le nom utilisateur, pouvant aussi etre l'INE.
     * @return Optional de User.
     */
    Optional<User> findByUsername(String userName);

    /**
     * recupere un utilisateur à travers son email (claim JWT Keycloak).
     * @param email l'adresse email.
     * @return Optional de User.
     */
    Optional<User> findByEmail(String email);

    /**
     * verifie l'existance d'un utilisateur.
     * @param username le nom utilisateur, pouvant etre aussi l'INE.
     * @return UN BOOLEAN {true} si il existe, {false} sinon.
     */
    Boolean existsByUsername(String username);

    /**
     * Recuperer une liste des utilisateurs en fonction de critères.
     * @param username nom utlisateur.
     * @param nom nom
     * @param prenom le prenom
     * @return une liste d'utilisateur
     */
    @Query(value = "SELECT u from User u "
            + " where (:username is null or u.username like %:username%) "
            + " and (:nom is null or u.nom like %:nom%) "
            + " and (:prenom is null or u.prenom like %:prenom%) and u.statut = 1 "
            + " order by u.nom, u.prenom")
    List<User> findByMultiCritere(
            @Param("username") String username,
            @Param("nom") String nom,
            @Param("prenom") String prenom);
}
