package univ.gov.campusfaso.accreditations_service.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import univ.gov.campusfaso.accreditations_service.dao.entity.CritereEligibilite;
import univ.gov.campusfaso.accreditations_service.dao.entity.enums.ENiveauCritere;
import univ.gov.campusfaso.accreditations_service.dao.repository.CritereEligibiliteRepository;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Sert les critères d'éligibilité en vigueur et vérifie qu'un dossier
 * les satisfait avant soumission (cahier §6.1.2 / §6.3.1).
 *
 * Un critère OBLIGATOIRE non satisfait bloque la soumission ;
 * un critère RECOMMANDE génère un avertissement non bloquant.
 */
@Service
public class CritereEligibiliteService {

    private final CritereEligibiliteRepository repository;

    @Autowired
    public CritereEligibiliteService(CritereEligibiliteRepository repository) {
        this.repository = repository;
    }

    /** Liste des critères actifs pour un type de demande à la date du jour. */
    public List<CritereEligibilite> critereEnVigueur(Long idTypeDemande) {
        return repository
                .findByTypeDemandeIdTypeDemandeAndActifTrueAndDateEntreeVigueurLessThanEqual(
                        idTypeDemande, LocalDate.now());
    }

    /**
     * Vérifie qu'une soumission satisfait tous les critères obligatoires.
     *
     * @param idTypeDemande     type de demande concerné
     * @param critereSatisfait  fonction qui dit si tel critère est satisfait
     *                          dans le dossier en cours (le service appelant
     *                          doit savoir comment vérifier chaque critère)
     * @return rapport listant les critères manquants et les avertissements
     */
    public RapportEligibilite verifier(Long idTypeDemande,
                                       Function<CritereEligibilite, Boolean> critereSatisfait) {
        List<CritereEligibilite> tous = critereEnVigueur(idTypeDemande);
        List<CritereEligibilite> manquantsBloquants = new ArrayList<>();
        List<CritereEligibilite> avertissements = new ArrayList<>();
        for (CritereEligibilite c : tous) {
            if (Boolean.TRUE.equals(critereSatisfait.apply(c))) {
                continue;
            }
            if (c.getNiveau() == ENiveauCritere.OBLIGATOIRE) {
                manquantsBloquants.add(c);
            } else if (c.getNiveau() == ENiveauCritere.RECOMMANDE) {
                avertissements.add(c);
            }
        }
        return new RapportEligibilite(manquantsBloquants, avertissements);
    }

    /** Détail des manques constatés sur une soumission. */
    public static final class RapportEligibilite {
        private final List<CritereEligibilite> manquantsBloquants;
        private final List<CritereEligibilite> avertissements;

        public RapportEligibilite(List<CritereEligibilite> manquantsBloquants,
                                  List<CritereEligibilite> avertissements) {
            this.manquantsBloquants = manquantsBloquants;
            this.avertissements = avertissements;
        }

        public boolean estEligible() {
            return manquantsBloquants.isEmpty();
        }

        public List<CritereEligibilite> getManquantsBloquants() {
            return manquantsBloquants;
        }

        public List<CritereEligibilite> getAvertissements() {
            return avertissements;
        }

        public Set<String> libellesManquants() {
            return manquantsBloquants.stream()
                    .map(CritereEligibilite::getLibelle)
                    .collect(Collectors.toCollection(java.util.LinkedHashSet::new));
        }
    }
}
