package univ.gov.campusfaso.dgri_accreditation.service.impl;

import com.github.dozermapper.core.Mapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import univ.gov.campusfaso.dgri_accreditation.dto.AnneeDTO;
import univ.gov.campusfaso.dgri_accreditation.entities.Annee;
import univ.gov.campusfaso.dgri_accreditation.enums.EStatut;
import univ.gov.campusfaso.dgri_accreditation.exceptions.DtoNullException;
import univ.gov.campusfaso.dgri_accreditation.exceptions.ResourceNotFoundException;
import univ.gov.campusfaso.dgri_accreditation.repositories.AnneeRepository;

import java.lang.reflect.Method;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AnneeServiceImplTest {

    @Mock
    private AnneeRepository anneeRepository;

    @Mock
    private Mapper mapper;

    @InjectMocks
    private AnneeServiceImpl anneeService;

    // ------------------------------------------------------------------
    // findAll
    // ------------------------------------------------------------------

    @Test
    void findAll_repositoryReturnsEntities_returnsMappedDtoList() {
        Annee annee1 = new Annee();
        annee1.setIdAnnee(1L);
        Annee annee2 = new Annee();
        annee2.setIdAnnee(2L);
        AnneeDTO dto1 = new AnneeDTO();
        dto1.setIdAnnee(1L);
        AnneeDTO dto2 = new AnneeDTO();
        dto2.setIdAnnee(2L);

        when(anneeRepository.findAll()).thenReturn(List.of(annee1, annee2));
        when(mapper.map(annee1, AnneeDTO.class)).thenReturn(dto1);
        when(mapper.map(annee2, AnneeDTO.class)).thenReturn(dto2);

        List<AnneeDTO> result = anneeService.findAll();

        assertThat(result).hasSize(2);
        assertThat(result).extracting(AnneeDTO::getIdAnnee).containsExactly(1L, 2L);
        verify(anneeRepository).findAll();
        verifyNoMoreInteractions(anneeRepository);
    }

    @Test
    void findAll_repositoryReturnsEmptyList_returnsEmptyList() {
        when(anneeRepository.findAll()).thenReturn(List.of());

        List<AnneeDTO> result = anneeService.findAll();

        assertThat(result).isEmpty();
        verify(anneeRepository).findAll();
    }

    // ------------------------------------------------------------------
    // findById
    // ------------------------------------------------------------------

    @Test
    void findById_existingId_returnsMappedDto() {
        Annee annee = new Annee();
        annee.setIdAnnee(1L);
        AnneeDTO dto = new AnneeDTO();
        dto.setIdAnnee(1L);
        dto.setLibelleAnnee("2026");

        when(anneeRepository.findById(1L)).thenReturn(Optional.of(annee));
        when(mapper.map(annee, AnneeDTO.class)).thenReturn(dto);

        AnneeDTO result = anneeService.findById(1L);

        assertThat(result.getIdAnnee()).isEqualTo(1L);
        assertThat(result.getLibelleAnnee()).isEqualTo("2026");
    }

    @Test
    void findById_unknownId_throwsResourceNotFoundException() {
        when(anneeRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> anneeService.findById(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("99");
        verify(mapper, never()).map(any(), eq(AnneeDTO.class));
    }

    // ------------------------------------------------------------------
    // create
    // ------------------------------------------------------------------

    @Test
    void create_nullDto_throwsDtoNullException() {
        assertThatThrownBy(() -> anneeService.create(null))
                .isInstanceOf(DtoNullException.class);
        verifyNoMoreInteractions(anneeRepository, mapper);
    }

    @Test
    void create_dtoWithIdAlreadySet_throwsIllegalArgumentException() {
        AnneeDTO dto = new AnneeDTO();
        dto.setIdAnnee(1L);

        assertThatThrownBy(() -> anneeService.create(dto))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Pas de id requis");
        verifyNoMoreInteractions(anneeRepository, mapper);
    }

    @Test
    void create_validDto_savesEntityAndReturnsMappedDto() {
        AnneeDTO createDto = new AnneeDTO();
        createDto.setLibelleAnnee("2027");
        Annee entityToSave = new Annee();
        entityToSave.setLibelleAnnee("2027");
        Annee savedEntity = new Annee();
        savedEntity.setIdAnnee(5L);
        savedEntity.setLibelleAnnee("2027");
        AnneeDTO resultDto = new AnneeDTO();
        resultDto.setIdAnnee(5L);
        resultDto.setLibelleAnnee("2027");

        when(mapper.map(createDto, Annee.class)).thenReturn(entityToSave);
        when(anneeRepository.save(entityToSave)).thenReturn(savedEntity);
        when(mapper.map(savedEntity, AnneeDTO.class)).thenReturn(resultDto);

        AnneeDTO result = anneeService.create(createDto);

        assertThat(result.getIdAnnee()).isEqualTo(5L);
        assertThat(result.getLibelleAnnee()).isEqualTo("2027");

        ArgumentCaptor<Annee> captor = ArgumentCaptor.forClass(Annee.class);
        verify(anneeRepository).save(captor.capture());
        assertThat(captor.getValue().getLibelleAnnee()).isEqualTo("2027");
    }

    // ------------------------------------------------------------------
    // update
    // ------------------------------------------------------------------

    @Test
    void update_unknownId_throwsResourceNotFoundException() {
        AnneeDTO dto = new AnneeDTO();
        dto.setIdAnnee(1L);
        when(anneeRepository.existsById(1L)).thenReturn(false);

        assertThatThrownBy(() -> anneeService.update(1L, dto))
                .isInstanceOf(ResourceNotFoundException.class);
        verify(anneeRepository, never()).save(any());
    }

    @Test
    void update_idMismatchBetweenPathAndDto_throwsResourceNotFoundException() {
        AnneeDTO dto = new AnneeDTO();
        dto.setIdAnnee(2L);
        when(anneeRepository.existsById(1L)).thenReturn(true);

        assertThatThrownBy(() -> anneeService.update(1L, dto))
                .isInstanceOf(ResourceNotFoundException.class);
        verify(anneeRepository, never()).save(any());
    }

    @Test
    void update_validDto_savesEntityAndReturnsMappedDto() {
        AnneeDTO updateDto = new AnneeDTO();
        updateDto.setIdAnnee(1L);
        updateDto.setLibelleAnnee("2026 modifiee");
        Annee mappedEntity = new Annee();
        mappedEntity.setIdAnnee(1L);
        mappedEntity.setLibelleAnnee("2026 modifiee");
        AnneeDTO resultDto = new AnneeDTO();
        resultDto.setIdAnnee(1L);
        resultDto.setLibelleAnnee("2026 modifiee");

        when(anneeRepository.existsById(1L)).thenReturn(true);
        when(mapper.map(updateDto, Annee.class)).thenReturn(mappedEntity);
        when(anneeRepository.save(mappedEntity)).thenReturn(mappedEntity);
        when(mapper.map(mappedEntity, AnneeDTO.class)).thenReturn(resultDto);

        AnneeDTO result = anneeService.update(1L, updateDto);

        assertThat(result.getLibelleAnnee()).isEqualTo("2026 modifiee");
        verify(anneeRepository).save(mappedEntity);
    }

    // ------------------------------------------------------------------
    // delete
    // ------------------------------------------------------------------

    @Test
    void delete_unknownId_throwsResourceNotFoundException() {
        when(anneeRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> anneeService.delete(1L))
                .isInstanceOf(ResourceNotFoundException.class);
        verify(anneeRepository, never()).save(any());
    }

    @Test
    void delete_existingId_setsInactiveStatusAndPersists() {
        Annee annee = new Annee();
        annee.setIdAnnee(1L);
        when(anneeRepository.findById(1L)).thenReturn(Optional.of(annee));
        when(anneeRepository.save(annee)).thenReturn(annee);

        anneeService.delete(1L);

        ArgumentCaptor<Annee> captor = ArgumentCaptor.forClass(Annee.class);
        verify(anneeRepository, times(1)).save(captor.capture());
        Annee saved = captor.getValue();
        assertThat(saved.getStatut().getIdStatut()).isEqualTo(EStatut.INACTIF);
        assertThat(saved.getLastModifiedDate()).isNotNull();
    }

    // ------------------------------------------------------------------
    // mapToDTO (méthode privée) : branche annee == null
    // ------------------------------------------------------------------

    @Test
    void mapToDTO_nullEntity_returnsEmptyDtoWithoutCallingMapper() throws Exception {
        Method mapToDTO = AnneeServiceImpl.class.getDeclaredMethod("mapToDTO", Annee.class);
        mapToDTO.setAccessible(true);

        AnneeDTO result = (AnneeDTO) mapToDTO.invoke(anneeService, new Object[]{null});

        assertThat(result).isNotNull();
        assertThat(result.getIdAnnee()).isNull();
        verifyNoMoreInteractions(mapper);
    }
}
