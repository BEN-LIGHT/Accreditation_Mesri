package univ.gov.campusfaso.accreditations_service.config;//package univ.gov.campusfaso.Firsitbackend.configs;


import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SwaggerConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("DGRI Accreditations API Documentation")
                        .version("v1.0")
                        .description("Documentation des endpoints pour le service Accreditations")
                        .contact(new Contact()
                                .name("Support API")
                                .email("support@campusfaso.bf")
                                .url("https://campusfaso.bf")))
                .addServersItem(new Server()
                        .url(EndpointConfig.BACKEND_URL)
                        .description("Serveur Local (Développement)"));
    }
}
