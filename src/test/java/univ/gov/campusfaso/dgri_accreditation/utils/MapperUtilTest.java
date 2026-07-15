package univ.gov.campusfaso.dgri_accreditation.utils;

import org.junit.jupiter.api.Test;
import univ.gov.campusfaso.dgri_accreditation.dto.AnneeDTO;
import univ.gov.campusfaso.dgri_accreditation.entities.Annee;

import java.lang.reflect.Constructor;
import java.lang.reflect.Modifier;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class MapperUtilTest {

    @Test
    void mapEntityToDto_mapsMatchingFields() {
        Annee annee = new Annee();
        annee.setIdAnnee(1L);
        annee.setLibelleAnnee("2026");

        AnneeDTO dto = MapperUtil.mapEntityToDto(annee, AnneeDTO.class);

        assertThat(dto.getIdAnnee()).isEqualTo(1L);
        assertThat(dto.getLibelleAnnee()).isEqualTo("2026");
    }

    @Test
    void mapDtoToEntity_mapsMatchingFields() {
        AnneeDTO dto = new AnneeDTO();
        dto.setIdAnnee(2L);
        dto.setLibelleAnnee("2027");

        Annee annee = MapperUtil.mapDtoToEntity(dto, Annee.class);

        assertThat(annee.getIdAnnee()).isEqualTo(2L);
        assertThat(annee.getLibelleAnnee()).isEqualTo("2027");
    }

    @Test
    void mapEntityListToDtoList_mapsEachElement() {
        Annee annee1 = new Annee();
        annee1.setIdAnnee(1L);
        annee1.setLibelleAnnee("2026");
        Annee annee2 = new Annee();
        annee2.setIdAnnee(2L);
        annee2.setLibelleAnnee("2027");

        List<AnneeDTO> dtos = MapperUtil.mapEntityListToDtoList(List.of(annee1, annee2), AnneeDTO.class);

        assertThat(dtos).hasSize(2);
        assertThat(dtos.get(0).getLibelleAnnee()).isEqualTo("2026");
        assertThat(dtos.get(1).getLibelleAnnee()).isEqualTo("2027");
    }

    @Test
    void mapEntityListToDtoList_emptyList_returnsEmptyList() {
        List<AnneeDTO> dtos = MapperUtil.mapEntityListToDtoList(List.of(), AnneeDTO.class);

        assertThat(dtos).isEmpty();
    }

    @Test
    void mapDtoListToEntityList_mapsEachElement() {
        AnneeDTO dto1 = new AnneeDTO();
        dto1.setIdAnnee(1L);
        dto1.setLibelleAnnee("2026");
        AnneeDTO dto2 = new AnneeDTO();
        dto2.setIdAnnee(2L);
        dto2.setLibelleAnnee("2027");

        List<Annee> entities = MapperUtil.mapDtoListToEntityList(List.of(dto1, dto2), Annee.class);

        assertThat(entities).hasSize(2);
        assertThat(entities.get(0).getLibelleAnnee()).isEqualTo("2026");
        assertThat(entities.get(1).getLibelleAnnee()).isEqualTo("2027");
    }

    @Test
    void mapDtoListToEntityList_emptyList_returnsEmptyList() {
        List<Annee> entities = MapperUtil.mapDtoListToEntityList(List.of(), Annee.class);

        assertThat(entities).isEmpty();
    }

    @Test
    void constructor_isPrivate() throws NoSuchMethodException {
        Constructor<MapperUtil> constructor = MapperUtil.class.getDeclaredConstructor();

        assertThat(Modifier.isPrivate(constructor.getModifiers())).isTrue();
    }
}
