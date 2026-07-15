package univ.gov.campusfaso.dgri_accreditation.service.impl;

import com.github.dozermapper.core.Mapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import univ.gov.campusfaso.dgri_accreditation.dto.EtablissementDTO;
import univ.gov.campusfaso.dgri_accreditation.dto.ResponsableEtablissementDTO;
import univ.gov.campusfaso.dgri_accreditation.entities.Etablissement;
import univ.gov.campusfaso.dgri_accreditation.entities.ResponsableEtablissement;
import univ.gov.campusfaso.dgri_accreditation.enums.EStatut;
import univ.gov.campusfaso.dgri_accreditation.exceptions.DtoNullException;
import univ.gov.campusfaso.dgri_accreditation.exceptions.ResourceNotFoundException;
import univ.gov.campusfaso.dgri_accreditation.repositories.EtablissementRepository;
import univ.gov.campusfaso.dgri_accreditation.repositories.ResponsableEtablissementRepository;
import univ.gov.campusfaso.dgri_accreditation.utils.DateFormatter;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ResponsableEtablissementServiceImplTest {

    @Mock
    private ResponsableEtablissementRepository responsableEtablissementRepository;

    @Mock
    private EtablissementRepository etablissementRepository;

    @Mock
    private Mapper mapper;

    @Mock
    private DateFormatter dateFormatter;

    @InjectMocks
    private ResponsableEtablissementServiceImpl responsableEtablissementService;

    @Test
    void findAll_repositoryReturnsEntities_returnsMappedDtoListWithFormattedDate() {
        ResponsableEtablissement entity = new ResponsableEtablissement();
        entity.setIdResponsableEtablissement(1L);
        ResponsableEtablissementDTO dto = new ResponsableEtablissementDTO();
        dto.setDateNomination(LocalDate.of(2026, 1, 1));
        when(responsableEtablissementRepository.findAll()).thenReturn(List.of(entity));
        when(mapper.map(entity, ResponsableEtablissementDTO.class)).thenReturn(dto);
        when(dateFormatter.getLocalDateString(dto.getDateNomination())).thenReturn("01/01/2026");

        List<ResponsableEtablissementDTO> result = responsableEtablissementService.findAll();

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getDateNominationString()).isEqualTo("01/01/2026");
    }

    @Test
    void findAll_repositoryReturnsEmptyList_returnsEmptyList() {
        when(responsableEtablissementRepository.findAll()).thenReturn(List.of());

        assertThat(responsableEtablissementService.findAll()).isEmpty();
    }

    @Test
    void findById_existingId_returnsMappedDto() {
        ResponsableEtablissement entity = new ResponsableEtablissement();
        entity.setIdResponsableEtablissement(1L);
        ResponsableEtablissementDTO dto = new ResponsableEtablissementDTO();
        dto.setNom("Kabore");
        when(responsableEtablissementRepository.findById(1L)).thenReturn(Optional.of(entity));
        when(mapper.map(entity, ResponsableEtablissementDTO.class)).thenReturn(dto);
        when(dateFormatter.getLocalDateString(any())).thenReturn(null);

        assertThat(responsableEtablissementService.findById(1L).getNom()).isEqualTo("Kabore");
    }

    @Test
    void findById_unknownId_throwsResourceNotFoundException() {
        when(responsableEtablissementRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> responsableEtablissementService.findById(99L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void create_nullDto_throwsDtoNullException() {
        assertThatThrownBy(() -> responsableEtablissementService.create(null))
                .isInstanceOf(DtoNullException.class);
        verifyNoMoreInteractions(responsableEtablissementRepository, etablissementRepository, mapper);
    }

    @Test
    void create_dtoWithIdAlreadySet_throwsIllegalArgumentException() {
        ResponsableEtablissementDTO dto = new ResponsableEtablissementDTO();
        dto.setIdResponsableEtablissement(1L);

        assertThatThrownBy(() -> responsableEtablissementService.create(dto))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void create_missingEtablissement_throwsIllegalArgumentException() {
        ResponsableEtablissementDTO dto = new ResponsableEtablissementDTO();

        assertThatThrownBy(() -> responsableEtablissementService.create(dto))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("établissement");
    }

    @Test
    void create_unknownEtablissement_throwsResourceNotFoundException() {
        ResponsableEtablissementDTO dto = validDto();
        when(etablissementRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> responsableEtablissementService.create(dto))
                .isInstanceOf(ResourceNotFoundException.class);
        verify(responsableEtablissementRepository, never()).save(any());
    }

    @Test
    void create_validDto_savesEntityAndReturnsMappedDto() {
        ResponsableEtablissementDTO dto = validDto();
        ResponsableEtablissement toSave = new ResponsableEtablissement();
        ResponsableEtablissement saved = new ResponsableEtablissement();
        saved.setIdResponsableEtablissement(6L);
        ResponsableEtablissementDTO resultDto = new ResponsableEtablissementDTO();
        resultDto.setIdResponsableEtablissement(6L);

        when(etablissementRepository.findById(1L)).thenReturn(Optional.of(new Etablissement()));
        when(mapper.map(dto, ResponsableEtablissement.class)).thenReturn(toSave);
        when(responsableEtablissementRepository.save(toSave)).thenReturn(saved);
        when(mapper.map(saved, ResponsableEtablissementDTO.class)).thenReturn(resultDto);
        when(dateFormatter.getLocalDateString(any())).thenReturn(null);

        assertThat(responsableEtablissementService.create(dto).getIdResponsableEtablissement()).isEqualTo(6L);
    }

    private ResponsableEtablissementDTO validDto() {
        ResponsableEtablissementDTO dto = new ResponsableEtablissementDTO();
        EtablissementDTO etab = new EtablissementDTO();
        etab.setIdEtablissement(1L);
        dto.setEtablissement(etab);
        return dto;
    }

    @Test
    void update_unknownId_throwsResourceNotFoundException() {
        ResponsableEtablissementDTO dto = new ResponsableEtablissementDTO();
        dto.setIdResponsableEtablissement(1L);
        when(responsableEtablissementRepository.existsById(1L)).thenReturn(false);

        assertThatThrownBy(() -> responsableEtablissementService.update(1L, dto))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void update_idMismatch_throwsResourceNotFoundException() {
        ResponsableEtablissementDTO dto = new ResponsableEtablissementDTO();
        dto.setIdResponsableEtablissement(2L);
        when(responsableEtablissementRepository.existsById(1L)).thenReturn(true);

        assertThatThrownBy(() -> responsableEtablissementService.update(1L, dto))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void update_validDto_savesEntityAndReturnsMappedDto() {
        ResponsableEtablissementDTO dto = new ResponsableEtablissementDTO();
        dto.setIdResponsableEtablissement(1L);
        ResponsableEtablissement mapped = new ResponsableEtablissement();
        mapped.setIdResponsableEtablissement(1L);
        ResponsableEtablissementDTO resultDto = new ResponsableEtablissementDTO();
        resultDto.setNom("Modifie");

        when(responsableEtablissementRepository.existsById(1L)).thenReturn(true);
        when(mapper.map(dto, ResponsableEtablissement.class)).thenReturn(mapped);
        when(responsableEtablissementRepository.save(mapped)).thenReturn(mapped);
        when(mapper.map(mapped, ResponsableEtablissementDTO.class)).thenReturn(resultDto);
        when(dateFormatter.getLocalDateString(any())).thenReturn(null);

        assertThat(responsableEtablissementService.update(1L, dto).getNom()).isEqualTo("Modifie");
    }

    @Test
    void delete_unknownId_throwsResourceNotFoundException() {
        when(responsableEtablissementRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> responsableEtablissementService.delete(1L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void delete_existingId_setsInactiveStatusAndPersists() {
        ResponsableEtablissement entity = new ResponsableEtablissement();
        entity.setIdResponsableEtablissement(1L);
        when(responsableEtablissementRepository.findById(1L)).thenReturn(Optional.of(entity));
        when(responsableEtablissementRepository.save(entity)).thenReturn(entity);

        responsableEtablissementService.delete(1L);

        ArgumentCaptor<ResponsableEtablissement> captor = ArgumentCaptor.forClass(ResponsableEtablissement.class);
        verify(responsableEtablissementRepository, times(1)).save(captor.capture());
        assertThat(captor.getValue().getStatut().getIdStatut()).isEqualTo(EStatut.INACTIF);
    }
}
