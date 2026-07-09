package univ.gov.campusfaso.accreditations_service.config;

import com.github.dozermapper.core.DozerBeanMapperBuilder;
import com.github.dozermapper.core.Mapper;
import com.github.dozermapper.core.loader.api.BeanMappingBuilder;
import com.github.dozermapper.core.loader.api.TypeMappingOptions;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import univ.gov.campusfaso.accreditations_service.dao.entity.TechTables;
import univ.gov.campusfaso.accreditations_service.dto.TechTablesDto;

/**
 * Classe de mapping des objets.
 *
 * @author yigalpen
 * @version 1.0.0
 * @since 14/07/2020
 */
@Configuration
public class DozerConfig {

    private final BeanMappingBuilder builder = new BeanMappingBuilder() {
        @Override
        protected void configure() {
            // Mapping entre l'entité TechTables et son DTO. mapNull(false) évite d'écraser
            // les champs cible avec des null venant de la source.
            mapping(TechTablesDto.class, TechTables.class, TypeMappingOptions.mapNull(false));
        }
    };

    /**
     * builds the dozer mapper.
     *
     * @return Mapper
     */
    @Bean
    public Mapper buildDozerMapper() {
        return DozerBeanMapperBuilder.create()
                .withMappingBuilder(builder)
                .build();
    }
}
