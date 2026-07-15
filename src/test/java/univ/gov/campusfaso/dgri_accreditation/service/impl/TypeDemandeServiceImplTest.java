package univ.gov.campusfaso.dgri_accreditation.service.impl;

import com.github.dozermapper.core.Mapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import univ.gov.campusfaso.dgri_accreditation.dto.TypeDemandeDTO;
import univ.gov.campusfaso.dgri_accreditation.entities.TypeDemande;
import univ.gov.campusfaso.dgri_accreditation.enums.EStatut;
import univ.gov.campusfaso.dgri_accreditation.exceptions.DtoNullException;
import univ.gov.campusfaso.dgri_accreditation.exceptions.ResourceNotFoundException;
import univ.gov.campusfaso.dgri_accreditation.repositories.TypeDemandeRepository;

import java.lang.reflect.Method;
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
class TypeDemandeServiceImplTest {

    @Mock
    private TypeDemandeRepository typeDemandeRepository;

    @Mock
    private Mapper mapper;

    @InjectMocks
    private TypeDemandeServiceImpl typeDemandeService;

    @Test
    void findAll_repositoryReturnsEntities_returnsMappedDtoList() {
        TypeDemande entity = new TypeDemande();
        entity.setIdTypeDemande(1L);
        TypeDemandeDTO dto = new TypeDemandeDTO();
        dto.setIdTypeDemande(1L);

        when(typeDemandeRepository.findAll()).thenReturn(List.of(entity));
        when(mapper.map(entity, TypeDemandeDTO.class)).thenReturn(dto);

        assertThat(typeDemandeService.findAll()).hasSize(1);
    }

    @Test
    void findAll_repositoryReturnsEmptyList_returnsEmptyList() {
        when(typeDemandeRepository.findAll()).thenReturn(List.of());

        assertThat(typeDemandeService.findAll()).isEmpty();
    }

    @Test
    void findById_existingId_returnsMappedDto() {
        TypeDemande entity = new TypeDemande();
        entity.setIdTypeDemande(1L);
        TypeDemandeDTO dto = new TypeDemandeDTO();
        dto.setIdTypeDemande(1L);
        dto.setLibelleTypeDemande("Creation");

        when(typeDemandeRepository.findById(1L)).thenReturn(Optional.of(entity));
        when(mapper.map(entity, TypeDemandeDTO.class)).thenReturn(dto);

        assertThat(typeDemandeService.findById(1L).getLibelleTypeDemande()).isEqualTo("Creation");
    }

    @Test
    void findById_unknownId_throwsResourceNotFoundException() {
        when(typeDemandeRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> typeDemandeService.findById(99L))
                .isInstanceOf(ResourceNotFoundException.class);
        verify(mapper, never()).map(any(), any());
    }

    @Test
    void create_nullDto_throwsDtoNullException() {
        assertThatThrownBy(() -> typeDemandeService.create(null))
                .isInstanceOf(DtoNullException.class);
        verifyNoMoreInteractions(typeDemandeRepository, mapper);
    }

    @Test
    void create_dtoWithIdAlreadySet_throwsIllegalArgumentException() {
        TypeDemandeDTO dto = new TypeDemandeDTO();
        dto.setIdTypeDemande(1L);

        assertThatThrownBy(() -> typeDemandeService.create(dto))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Pas de id requis");
        verifyNoMoreInteractions(typeDemandeRepository, mapper);
    }

    @Test
    void create_validDto_savesEntityAndReturnsMappedDto() {
        TypeDemandeDTO createDto = new TypeDemandeDTO();
        createDto.setLibelleTypeDemande("Ouverture");
        TypeDemande toSave = new TypeDemande();
        toSave.setLibelleTypeDemande("Ouverture");
        TypeDemande saved = new TypeDemande();
        saved.setIdTypeDemande(2L);
        saved.setLibelleTypeDemande("Ouverture");
        TypeDemandeDTO resultDto = new TypeDemandeDTO();
        resultDto.setIdTypeDemande(2L);
        resultDto.setLibelleTypeDemande("Ouverture");

        when(mapper.map(createDto, TypeDemande.class)).thenReturn(toSave);
        when(typeDemandeRepository.save(toSave)).thenReturn(saved);
        when(mapper.map(saved, TypeDemandeDTO.class)).thenReturn(resultDto);

        TypeDemandeDTO result = typeDemandeService.create(createDto);

        assertThat(result.getIdTypeDemande()).isEqualTo(2L);
    }

    @Test
    void update_unknownId_throwsResourceNotFoundException() {
        TypeDemandeDTO dto = new TypeDemandeDTO();
        dto.setIdTypeDemande(1L);
        when(typeDemandeRepository.existsById(1L)).thenReturn(false);

        assertThatThrownBy(() -> typeDemandeService.update(1L, dto))
                .isInstanceOf(ResourceNotFoundException.class);
        verify(typeDemandeRepository, never()).save(any());
    }

    @Test
    void update_idMismatch_throwsResourceNotFoundException() {
        TypeDemandeDTO dto = new TypeDemandeDTO();
        dto.setIdTypeDemande(2L);
        when(typeDemandeRepository.existsById(1L)).thenReturn(true);

        assertThatThrownBy(() -> typeDemandeService.update(1L, dto))
                .isInstanceOf(ResourceNotFoundException.class);
        verify(typeDemandeRepository, never()).save(any());
    }

    @Test
    void update_validDto_savesEntityAndReturnsMappedDto() {
        TypeDemandeDTO updateDto = new TypeDemandeDTO();
        updateDto.setIdTypeDemande(1L);
        updateDto.setLibelleTypeDemande("Modifie");
        TypeDemande mapped = new TypeDemande();
        mapped.setIdTypeDemande(1L);
        TypeDemandeDTO resultDto = new TypeDemandeDTO();
        resultDto.setIdTypeDemande(1L);
        resultDto.setLibelleTypeDemande("Modifie");

        when(typeDemandeRepository.existsById(1L)).thenReturn(true);
        when(mapper.map(updateDto, TypeDemande.class)).thenReturn(mapped);
        when(typeDemandeRepository.save(mapped)).thenReturn(mapped);
        when(mapper.map(mapped, TypeDemandeDTO.class)).thenReturn(resultDto);

        assertThat(typeDemandeService.update(1L, updateDto).getLibelleTypeDemande()).isEqualTo("Modifie");
    }

    @Test
    void delete_unknownId_throwsResourceNotFoundException() {
        when(typeDemandeRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> typeDemandeService.delete(1L))
                .isInstanceOf(ResourceNotFoundException.class);
        verify(typeDemandeRepository, never()).save(any());
    }

    @Test
    void delete_existingId_setsInactiveStatusAndPersists() {
        TypeDemande entity = new TypeDemande();
        entity.setIdTypeDemande(1L);
        when(typeDemandeRepository.findById(1L)).thenReturn(Optional.of(entity));
        when(typeDemandeRepository.save(entity)).thenReturn(entity);

        typeDemandeService.delete(1L);

        ArgumentCaptor<TypeDemande> captor = ArgumentCaptor.forClass(TypeDemande.class);
        verify(typeDemandeRepository, times(1)).save(captor.capture());
        assertThat(captor.getValue().getStatut().getIdStatut()).isEqualTo(EStatut.INACTIF);
        assertThat(captor.getValue().getLastModifiedDate()).isNotNull();
    }

    @Test
    void mapToDTO_nullEntity_returnsEmptyDtoWithoutCallingMapper() throws Exception {
        Method mapToDTO = TypeDemandeServiceImpl.class.getDeclaredMethod("mapToDTO", TypeDemande.class);
        mapToDTO.setAccessible(true);

        TypeDemandeDTO result = (TypeDemandeDTO) mapToDTO.invoke(typeDemandeService, new Object[]{null});

        assertThat(result).isNotNull();
        assertThat(result.getIdTypeDemande()).isNull();
        verifyNoMoreInteractions(mapper);
    }
}
