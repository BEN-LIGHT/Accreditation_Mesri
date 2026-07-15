package univ.gov.campusfaso.dgri_accreditation.service.impl;

import com.github.dozermapper.core.Mapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import univ.gov.campusfaso.dgri_accreditation.dto.TypeEquipeDTO;
import univ.gov.campusfaso.dgri_accreditation.dto.TypeEtablissementDTO;
import univ.gov.campusfaso.dgri_accreditation.entities.TypeEquipe;
import univ.gov.campusfaso.dgri_accreditation.entities.TypeEtablissement;
import univ.gov.campusfaso.dgri_accreditation.enums.EStatut;
import univ.gov.campusfaso.dgri_accreditation.exceptions.DtoNullException;
import univ.gov.campusfaso.dgri_accreditation.exceptions.ResourceNotFoundException;
import univ.gov.campusfaso.dgri_accreditation.repositories.TypeEquipeRepository;
import univ.gov.campusfaso.dgri_accreditation.repositories.TypeEtablissementRepository;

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
class TypeEquipeServiceImplTest {

    @Mock
    private TypeEquipeRepository typeEquipeRepository;

    @Mock
    private TypeEtablissementRepository typeEtablissementRepository;

    @Mock
    private Mapper mapper;

    @InjectMocks
    private TypeEquipeServiceImpl typeEquipeService;

    @Test
    void findAll_repositoryReturnsEntities_returnsMappedDtoList() {
        TypeEquipe entity = new TypeEquipe();
        entity.setIdTypeEquipe(1L);
        TypeEquipeDTO dto = new TypeEquipeDTO();
        dto.setIdTypeEquipe(1L);
        when(typeEquipeRepository.findAll()).thenReturn(List.of(entity));
        when(mapper.map(entity, TypeEquipeDTO.class)).thenReturn(dto);

        assertThat(typeEquipeService.findAll()).hasSize(1);
    }

    @Test
    void findByTypeEtablissement_returnsFilteredMappedDtoList() {
        TypeEquipe entity = new TypeEquipe();
        entity.setIdTypeEquipe(1L);
        TypeEquipeDTO dto = new TypeEquipeDTO();
        dto.setIdTypeEquipe(1L);
        when(typeEquipeRepository.findByTypeEtablissementIdTypeEtablissement(3L)).thenReturn(List.of(entity));
        when(mapper.map(entity, TypeEquipeDTO.class)).thenReturn(dto);

        assertThat(typeEquipeService.findByTypeEtablissement(3L)).hasSize(1);
    }

    @Test
    void findById_existingId_returnsMappedDto() {
        TypeEquipe entity = new TypeEquipe();
        entity.setIdTypeEquipe(1L);
        TypeEquipeDTO dto = new TypeEquipeDTO();
        dto.setLibelleTypeEquipe("Direction");
        when(typeEquipeRepository.findById(1L)).thenReturn(Optional.of(entity));
        when(mapper.map(entity, TypeEquipeDTO.class)).thenReturn(dto);

        assertThat(typeEquipeService.findById(1L).getLibelleTypeEquipe()).isEqualTo("Direction");
    }

    @Test
    void findById_unknownId_throwsResourceNotFoundException() {
        when(typeEquipeRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> typeEquipeService.findById(99L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void create_nullDto_throwsDtoNullException() {
        assertThatThrownBy(() -> typeEquipeService.create(null))
                .isInstanceOf(DtoNullException.class);
        verifyNoMoreInteractions(typeEquipeRepository, typeEtablissementRepository, mapper);
    }

    @Test
    void create_dtoWithIdAlreadySet_throwsIllegalArgumentException() {
        TypeEquipeDTO dto = new TypeEquipeDTO();
        dto.setIdTypeEquipe(1L);

        assertThatThrownBy(() -> typeEquipeService.create(dto))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void create_missingTypeEtablissement_throwsIllegalArgumentException() {
        TypeEquipeDTO dto = new TypeEquipeDTO();

        assertThatThrownBy(() -> typeEquipeService.create(dto))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("type d'établissement");
    }

    @Test
    void create_unknownTypeEtablissement_throwsResourceNotFoundException() {
        TypeEquipeDTO dto = validDto();
        when(typeEtablissementRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> typeEquipeService.create(dto))
                .isInstanceOf(ResourceNotFoundException.class);
        verify(typeEquipeRepository, never()).save(any());
    }

    @Test
    void create_validDto_savesEntityAndReturnsMappedDto() {
        TypeEquipeDTO dto = validDto();
        TypeEquipe toSave = new TypeEquipe();
        TypeEquipe saved = new TypeEquipe();
        saved.setIdTypeEquipe(8L);
        TypeEquipeDTO resultDto = new TypeEquipeDTO();
        resultDto.setIdTypeEquipe(8L);

        when(typeEtablissementRepository.findById(1L)).thenReturn(Optional.of(new TypeEtablissement()));
        when(mapper.map(dto, TypeEquipe.class)).thenReturn(toSave);
        when(typeEquipeRepository.save(toSave)).thenReturn(saved);
        when(mapper.map(saved, TypeEquipeDTO.class)).thenReturn(resultDto);

        assertThat(typeEquipeService.create(dto).getIdTypeEquipe()).isEqualTo(8L);
    }

    private TypeEquipeDTO validDto() {
        TypeEquipeDTO dto = new TypeEquipeDTO();
        TypeEtablissementDTO type = new TypeEtablissementDTO();
        type.setIdTypeEtablissement(1L);
        dto.setTypeEtablissement(type);
        return dto;
    }

    @Test
    void update_unknownId_throwsResourceNotFoundException() {
        TypeEquipeDTO dto = new TypeEquipeDTO();
        dto.setIdTypeEquipe(1L);
        when(typeEquipeRepository.existsById(1L)).thenReturn(false);

        assertThatThrownBy(() -> typeEquipeService.update(1L, dto))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void update_idMismatch_throwsResourceNotFoundException() {
        TypeEquipeDTO dto = new TypeEquipeDTO();
        dto.setIdTypeEquipe(2L);
        when(typeEquipeRepository.existsById(1L)).thenReturn(true);

        assertThatThrownBy(() -> typeEquipeService.update(1L, dto))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void update_missingTypeEtablissement_throwsIllegalArgumentException() {
        TypeEquipeDTO dto = new TypeEquipeDTO();
        dto.setIdTypeEquipe(1L);
        when(typeEquipeRepository.existsById(1L)).thenReturn(true);

        assertThatThrownBy(() -> typeEquipeService.update(1L, dto))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("type d'établissement");
    }

    @Test
    void update_unknownTypeEtablissement_throwsResourceNotFoundException() {
        TypeEquipeDTO dto = validDto();
        dto.setIdTypeEquipe(1L);
        when(typeEquipeRepository.existsById(1L)).thenReturn(true);
        when(typeEtablissementRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> typeEquipeService.update(1L, dto))
                .isInstanceOf(ResourceNotFoundException.class);
        verify(typeEquipeRepository, never()).save(any());
    }

    @Test
    void update_validDto_savesEntityAndReturnsMappedDto() {
        TypeEquipeDTO dto = validDto();
        dto.setIdTypeEquipe(1L);
        TypeEquipe mapped = new TypeEquipe();
        mapped.setIdTypeEquipe(1L);
        TypeEquipeDTO resultDto = new TypeEquipeDTO();
        resultDto.setLibelleTypeEquipe("Modifie");

        when(typeEquipeRepository.existsById(1L)).thenReturn(true);
        when(typeEtablissementRepository.findById(1L)).thenReturn(Optional.of(new TypeEtablissement()));
        when(mapper.map(dto, TypeEquipe.class)).thenReturn(mapped);
        when(typeEquipeRepository.save(mapped)).thenReturn(mapped);
        when(mapper.map(mapped, TypeEquipeDTO.class)).thenReturn(resultDto);

        assertThat(typeEquipeService.update(1L, dto).getLibelleTypeEquipe()).isEqualTo("Modifie");
    }

    @Test
    void delete_unknownId_throwsResourceNotFoundException() {
        when(typeEquipeRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> typeEquipeService.delete(1L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void delete_existingId_setsInactiveStatusAndPersists() {
        TypeEquipe entity = new TypeEquipe();
        entity.setIdTypeEquipe(1L);
        when(typeEquipeRepository.findById(1L)).thenReturn(Optional.of(entity));
        when(typeEquipeRepository.save(entity)).thenReturn(entity);

        typeEquipeService.delete(1L);

        ArgumentCaptor<TypeEquipe> captor = ArgumentCaptor.forClass(TypeEquipe.class);
        verify(typeEquipeRepository, times(1)).save(captor.capture());
        assertThat(captor.getValue().getStatut().getIdStatut()).isEqualTo(EStatut.INACTIF);
    }
}
