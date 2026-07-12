package univ.gov.campusfaso.dgri_accreditation.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.time.Year;

/**
 * Génère le numéro unique d'accréditation au format :
 *
 *   BUR-RES-AAAA-XXXX
 *
 * - BUR  : code pays (Burkina Faso)
 * - RES  : type (établissement de recherche)
 * - AAAA : année courante
 * - XXXX : numéro séquentiel atomique (séquence Postgres 'seq_arrete_numero')
 *
 * L'unicité est garantie par la séquence en base : impossible que deux
 * appels concurrents génèrent le même numéro.
 */
@Service
public class NumeroAccreditationService {

    private static final String PREFIXE_PAYS = "BUR";
    private static final String CODE_TYPE = "RES";

    @PersistenceContext
    private EntityManager entityManager;

    /** Construit le prochain numéro disponible. */
    public String genererProchainNumero() {
        Number sequence = (Number) entityManager
                .createNativeQuery("SELECT nextval('seq_arrete_numero')")
                .getSingleResult();
        int annee = Year.now().getValue();
        return String.format("%s-%s-%d-%04d", PREFIXE_PAYS, CODE_TYPE, annee, sequence.intValue());
    }
}
