package univ.gov.campusfaso.accreditations_service.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;


/**
 * Configuration du cors.
 *
 * @author :  <A HREF="mailto:y.peterpan.dev.com">Yigalpen BADO</A>
 * @version : 1.0
 * @since : 06/07/2022 à 11:20
 * Copyright (c) 2021 DGSI, All rights reserved.
 */

@Configuration
public class CorsConfiguration {
    /**
     * configuration cors.
     * @return WebMvcConfigurer.
     */
    @Bean
    public WebMvcConfigurer corsConfigurer() {
        return new WebMvcConfigurer() {
            @Override
            public void addCorsMappings(final CorsRegistry registry) {
                // DELETE et OPTIONS ajoutés :
                //  - DELETE : suppression d'un brouillon
                //  - OPTIONS : requête de preflight CORS automatique
                //    qu'envoie le navigateur AVANT tout DELETE/PUT/PATCH.
                //    Sans elle, le navigateur bloque la vraie requête.
                registry.addMapping("/**")
                        .allowedMethods("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS")
                        .allowedOrigins("*")
                        .allowedHeaders("*");
            }
        };
    }
}
