package univ.gov.campusfaso.accreditations_service.config;

import org.springframework.context.annotation.Bean;
import org.springframework.data.domain.AuditorAware;

import java.util.Optional;

//@Configuration
//@EnableJpaAuditing(auditorAwareRef = "auditorAware")
//@Profile("dev")
public class AuditPersistenceConfigDev {
    /**
     * Methode de gestion des information d'audit.
     * @return AuditorAware
     */
    @Bean
    public AuditorAware auditorAware() {
        return new AuditorAwareImpl();
    }

    public class AuditorAwareImpl implements AuditorAware {
        /**
         * Returns the current auditor of the application.
         *
         * @return the current auditor
         */
        @Override
        public Optional getCurrentAuditor() {
            return Optional.of("system");
        }
    }
}
