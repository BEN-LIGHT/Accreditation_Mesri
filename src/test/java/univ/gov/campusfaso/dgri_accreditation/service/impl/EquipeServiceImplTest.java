package univ.gov.campusfaso.dgri_accreditation.service.impl;

import com.github.dozermapper.core.Mapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import univ.gov.campusfaso.dgri_accreditation.dto.EquipeDTO;
import univ.gov.campusfaso.dgri_accreditation.dto.PromoteurDTO;
import univ.gov.campusfaso.dgri_accreditation.dto.TypeEquipeDTO;
import univ.gov.campusfaso.dgri_accreditation.entities.Equipe;
import univ.gov.campusfaso.dgri_accreditation.entities.Promoteur;
import univ.gov.campusfaso.dgri_accreditation.entities.TypeEquipe;
import univ.gov.campusfaso.dgri_accreditation.enums.EStatut;
import univ.gov.campusfaso.dgri_accreditation.exceptions.DtoNullException;
import univ.gov.campusfaso.dgri_accreditation.exceptions.ResourceNotFoundException;
import univ.gov.campusfaso.dgri_accreditation.repositories.EquipeRepository;
import univ.gov.campusfaso.dgri_accreditation.repositories.PromoteurRepository;
import univ.gov.campusfaso.dgri_accreditation.repositories.TypeEquipeRepository;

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
class EquipeServiceImplTest {

    @Mock
    private EquipeRepository equipeRepository;

    @Mock
    private TypeEquipeRepository typeEquipeRepository;

    @Mock
    private PromoteurRepository promoteurRepository;

    @Mock
    private Mapper mapper;

    @InjectMocks
    private EquipeServiceImpl equipeService;

    @Test
    void findAll_repositoryReturnsEntities_returnsMappedDtoList() {
        Equipe entity = new Equipe();
        entity.setIdEquipe(1L);
        EquipeDTO dto = new EquipeDTO();
        dto.setIdEquipe(1L);
        when(equipeRepository.findAll()).thenReturn(List.of(entity));
        when(mapper.map(entity, EquipeDTO.class)).thenReturn(dto);

        assertThat(equipeService.findAll()).hasSize(1);
    }

    @Test
    void findByPromoteur_returnsFilteredMappedDtoList() {
        Equipe entity = new Equipe();
        entity.setIdEquipe(1L);
        EquipeDTO dto = new EquipeDTO();
        dto.setIdEquipe(1L);
        when(equipeRepository.findByPromoteurIdPromoteur(5L)).thenReturn(List.of(entity));
        when(mapper.map(entity, EquipeDTO.class)).thenReturn(dto);

        assertThat(equipeService.findByPromoteur(5L)).hasSize(1);
    }

    @Test
    void findByPromoteur_noMatch_returnsEmptyList() {
        when(equipeRepository.findByPromoteurIdPromoteur(5L)).thenReturn(List.of());

        assertThat(equipeService.findByPromoteur(5L)).isEmpty();
    }

    @Test
    void findById_existingId_returnsMappedDto() {
        Equipe entity = new Equipe();
        entity.setIdEquipe(1L);
        EquipeDTO dto = new EquipeDTO();
        dto.setLibelleEquipe("Equipe A");
        when(equipeRepository.findById(1L)).thenReturn(Optional.of(entity));
        when(mapper.map(entity, EquipeDTO.class)).thenReturn(dto);

        assertThat(equipeService.findById(1L).getLibelleEquipe()).isEqualTo("Equipe A");
    }

    @Test
    void findById_unknownId_throwsResourceNotFoundException() {
        when(equipeRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> equipeService.findById(99L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void create_nullDto_throwsDtoNullException() {
        assertThatThrownBy(() -> equipeService.create(null))
                .isInstanceOf(DtoNullException.class);
        verifyNoMoreInteractions(equipeRepository, typeEquipeRepository, promoteurRepository, mapper);
    }

    @Test
    void create_dtoWithIdAlreadySet_throwsIllegalArgumentException() {
        EquipeDTO dto = new EquipeDTO();
        dto.setIdEquipe(1L);

        assertThatThrownBy(() -> equipeService.create(dto))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void create_missingTypeEquipe_throwsIllegalArgumentException() {
        EquipeDTO dto = new EquipeDTO();

        assertThatThrownBy(() -> equipeService.create(dto))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("type d'équipe");
    }

    @Test
    void create_missingPromoteur_throwsIllegalArgumentException() {
        EquipeDTO dto = new EquipeDTO();
        TypeEquipeDTO type = new TypeEquipeDTO();
        type.setIdTypeEquipe(1L);
        dto.setTypeEquipe(type);

        assertThatThrownBy(() -> equipeService.create(dto))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("promoteur");
    }

    @Test
    void create_unknownTypeEquipe_throwsResourceNotFoundException() {
        EquipeDTO dto = validCreateDto();
        when(typeEquipeRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> equipeService.create(dto))
                .isInstanceOf(ResourceNotFoundException.class);
        verify(equipeRepository, never()).save(any());
    }

    @Test
    void create_unknownPromoteur_throwsResourceNotFoundException() {
        EquipeDTO dto = validCreateDto();
        when(typeEquipeRepository.findById(1L)).thenReturn(Optional.of(new TypeEquipe()));
        when(promoteurRepository.findById(2L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> equipeService.create(dto))
                .isInstanceOf(ResourceNotFoundException.class);
        verify(equipeRepository, never()).save(any());
    }

    @Test
    void create_validDto_savesEntityAndReturnsMappedDto() {
        EquipeDTO dto = validCreateDto();
        Equipe toSave = new Equipe();
        Equipe saved = new Equipe();
        saved.setIdEquipe(9L);
        EquipeDTO resultDto = new EquipeDTO();
        resultDto.setIdEquipe(9L);

        when(typeEquipeRepository.findById(1L)).thenReturn(Optional.of(new TypeEquipe()));
        when(promoteurRepository.findById(2L)).thenReturn(Optional.of(new Promoteur()));
        when(mapper.map(dto, Equipe.class)).thenReturn(toSave);
        when(equipeRepository.save(toSave)).thenReturn(saved);
        when(mapper.map(saved, EquipeDTO.class)).thenReturn(resultDto);

        assertThat(equipeService.create(dto).getIdEquipe()).isEqualTo(9L);
    }

    private EquipeDTO validCreateDto() {
        EquipeDTO dto = new EquipeDTO();
        TypeEquipeDTO type = new TypeEquipeDTO();
        type.setIdTypeEquipe(1L);
        dto.setTypeEquipe(type);
        PromoteurDTO promoteur = new PromoteurDTO();
        promoteur.setIdPromoteur(2L);
        dto.setPromoteur(promoteur);
        return dto;
    }

    @Test
    void update_unknownId_throwsResourceNotFoundException() {
        EquipeDTO dto = new EquipeDTO();
        dto.setIdEquipe(1L);
        when(equipeRepository.existsById(1L)).thenReturn(false);

        assertThatThrownBy(() -> equipeService.update(1L, dto))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void update_idMismatch_throwsResourceNotFoundException() {
        EquipeDTO dto = new EquipeDTO();
        dto.setIdEquipe(2L);
        when(equipeRepository.existsById(1L)).thenReturn(true);

        assertThatThrownBy(() -> equipeService.update(1L, dto))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void update_validDto_savesEntityAndReturnsMappedDto() {
        EquipeDTO updateDto = new EquipeDTO();
        updateDto.setIdEquipe(1L);
        Equipe mapped = new Equipe();
        mapped.setIdEquipe(1L);
        EquipeDTO resultDto = new EquipeDTO();
        resultDto.setLibelleEquipe("Modifie");

        when(equipeRepository.existsById(1L)).thenReturn(true);
        when(mapper.map(updateDto, Equipe.class)).thenReturn(mapped);
        when(equipeRepository.save(mapped)).thenReturn(mapped);
        when(mapper.map(mapped, EquipeDTO.class)).thenReturn(resultDto);

        assertThat(equipeService.update(1L, updateDto).getLibelleEquipe()).isEqualTo("Modifie");
    }

    @Test
    void delete_unknownId_throwsResourceNotFoundException() {
        when(equipeRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> equipeService.delete(1L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void delete_existingId_setsInactiveStatusAndPersists() {
        Equipe entity = new Equipe();
        entity.setIdEquipe(1L);
        when(equipeRepository.findById(1L)).thenReturn(Optional.of(entity));
        when(equipeRepository.save(entity)).thenReturn(entity);

        equipeService.delete(1L);

        ArgumentCaptor<Equipe> captor = ArgumentCaptor.forClass(Equipe.class);
        verify(equipeRepository, times(1)).save(captor.capture());
        assertThat(captor.getValue().getStatut().getIdStatut()).isEqualTo(EStatut.INACTIF);
    }
}
