package univ.gov.campusfaso.dgri_accreditation.security.keycloak;

import lombok.extern.slf4j.Slf4j;
import org.keycloak.OAuth2Constants;
import org.keycloak.admin.client.Keycloak;
import org.keycloak.admin.client.KeycloakBuilder;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@Slf4j
public class KeycloakConfig {

    @Value("${keycloak.auth-server-url}")
    private String authServerUrl;

    @Value("${keycloak.realm}")
    private String realm;

    @Value("${keycloak.admin.client-id}")
    private String adminClientId;

    @Value("${keycloak.admin.client-secret}")
    private String adminClientSecret;

    @Value("${keycloak.admin.grant-type:password}")
    private String grantType;

    @Value("${keycloak.admin.username:}")
    private String adminUsername;

    @Value("${keycloak.admin.password:}")
    private String adminPassword;

    @Bean
    public Keycloak keycloakAdminClient() {
        log.info("Keycloak Admin Client: auth-server-url={}, realm={}, client-id={}, grant-type={}",
                authServerUrl, realm, adminClientId, grantType.trim().toLowerCase());

        KeycloakBuilder builder = KeycloakBuilder.builder()
                .serverUrl(authServerUrl)
                .realm(realm)
                .clientId(adminClientId)
                .clientSecret(adminClientSecret);

        if (OAuth2Constants.CLIENT_CREDENTIALS.equalsIgnoreCase(grantType.trim())) {
            builder.grantType(OAuth2Constants.CLIENT_CREDENTIALS);
        } else {
            builder.grantType(OAuth2Constants.PASSWORD)
                    .username(adminUsername)
                    .password(adminPassword);
        }

        return builder.build();
    }
}
