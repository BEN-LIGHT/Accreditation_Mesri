package univ.gov.campusfaso.dgri_accreditation.service.impl;

import com.github.dozermapper.core.Mapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import univ.gov.campusfaso.dgri_accreditation.dto.PromoteurDTO;
import univ.gov.campusfaso.dgri_accreditation.entities.Promoteur;
import univ.gov.campusfaso.dgri_accreditation.enums.EStatut;
import univ.gov.campusfaso.dgri_accreditation.exceptions.DtoNullException;
import univ.gov.campusfaso.dgri_accreditation.exceptions.ResourceNotFoundException;
import univ.gov.campusfaso.dgri_accreditation.repositories.PromoteurRepository;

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
class PromoteurServiceImplTest {

    @Mock
    private PromoteurRepository promoteurRepository;

    @Mock
    private Mapper mapper;

    @InjectMocks
    private PromoteurServiceImpl promoteurService;

    @Test
    void findAll_repositoryReturnsEntities_returnsMappedDtoList() {
        Promoteur promoteur = new Promoteur();
        promoteur.setIdPromoteur(1L);
        PromoteurDTO dto = new PromoteurDTO();
        dto.setIdPromoteur(1L);

        when(promoteurRepository.findAll()).thenReturn(List.of(promoteur));
        when(mapper.map(promoteur, PromoteurDTO.class)).thenReturn(dto);

        List<PromoteurDTO> result = promoteurService.findAll();

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getIdPromoteur()).isEqualTo(1L);
        verify(promoteurRepository).findAll();
    }

    @Test
    void findAll_repositoryReturnsEmptyList_returnsEmptyList() {
        when(promoteurRepository.findAll()).thenReturn(List.of());

        assertThat(promoteurService.findAll()).isEmpty();
    }

    @Test
    void findById_existingId_returnsMappedDto() {
        Promoteur promoteur = new Promoteur();
        promoteur.setIdPromoteur(1L);
        PromoteurDTO dto = new PromoteurDTO();
        dto.setIdPromoteur(1L);
        dto.setNomPromoteur("Ouedraogo");

        when(promoteurRepository.findById(1L)).thenReturn(Optional.of(promoteur));
        when(mapper.map(promoteur, PromoteurDTO.class)).thenReturn(dto);

        PromoteurDTO result = promoteurService.findById(1L);

        assertThat(result.getNomPromoteur()).isEqualTo("Ouedraogo");
    }

    @Test
    void findById_unknownId_throwsResourceNotFoundException() {
        when(promoteurRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> promoteurService.findById(99L))
                .isInstanceOf(ResourceNotFoundException.class);
        verify(mapper, never()).map(any(), any());
    }

    @Test
    void create_nullDto_throwsDtoNullException() {
        assertThatThrownBy(() -> promoteurService.create(null))
                .isInstanceOf(DtoNullException.class);
        verifyNoMoreInteractions(promoteurRepository, mapper);
    }

    @Test
    void create_dtoWithIdAlreadySet_throwsIllegalArgumentException() {
        PromoteurDTO dto = new PromoteurDTO();
        dto.setIdPromoteur(1L);

        assertThatThrownBy(() -> promoteurService.create(dto))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Pas de id requis");
        verifyNoMoreInteractions(promoteurRepository, mapper);
    }

    @Test
    void create_validDto_savesEntityAndReturnsMappedDto() {
        PromoteurDTO createDto = new PromoteurDTO();
        createDto.setNomPromoteur("Sawadogo");
        Promoteur toSave = new Promoteur();
        toSave.setNomPromoteur("Sawadogo");
        Promoteur saved = new Promoteur();
        saved.setIdPromoteur(3L);
        saved.setNomPromoteur("Sawadogo");
        PromoteurDTO resultDto = new PromoteurDTO();
        resultDto.setIdPromoteur(3L);
        resultDto.setNomPromoteur("Sawadogo");

        when(mapper.map(createDto, Promoteur.class)).thenReturn(toSave);
        when(promoteurRepository.save(toSave)).thenReturn(saved);
        when(mapper.map(saved, PromoteurDTO.class)).thenReturn(resultDto);

        PromoteurDTO result = promoteurService.create(createDto);

        assertThat(result.getIdPromoteur()).isEqualTo(3L);
        verify(promoteurRepository).save(toSave);
    }

    @Test
    void update_unknownId_throwsResourceNotFoundException() {
        PromoteurDTO dto = new PromoteurDTO();
        dto.setIdPromoteur(1L);
        when(promoteurRepository.existsById(1L)).thenReturn(false);

        assertThatThrownBy(() -> promoteurService.update(1L, dto))
                .isInstanceOf(ResourceNotFoundException.class);
        verify(promoteurRepository, never()).save(any());
    }

    @Test
    void update_idMismatch_throwsResourceNotFoundException() {
        PromoteurDTO dto = new PromoteurDTO();
        dto.setIdPromoteur(2L);
        when(promoteurRepository.existsById(1L)).thenReturn(true);

        assertThatThrownBy(() -> promoteurService.update(1L, dto))
                .isInstanceOf(ResourceNotFoundException.class);
        verify(promoteurRepository, never()).save(any());
    }

    @Test
    void update_validDto_setsLastModifiedDateAndSaves() {
        PromoteurDTO updateDto = new PromoteurDTO();
        updateDto.setIdPromoteur(1L);
        updateDto.setNomPromoteur("Nouveau nom");
        Promoteur mapped = new Promoteur();
        mapped.setIdPromoteur(1L);
        PromoteurDTO resultDto = new PromoteurDTO();
        resultDto.setIdPromoteur(1L);
        resultDto.setNomPromoteur("Nouveau nom");

        when(promoteurRepository.existsById(1L)).thenReturn(true);
        when(mapper.map(updateDto, Promoteur.class)).thenReturn(mapped);
        when(promoteurRepository.save(mapped)).thenReturn(mapped);
        when(mapper.map(mapped, PromoteurDTO.class)).thenReturn(resultDto);

        PromoteurDTO result = promoteurService.update(1L, updateDto);

        assertThat(result.getNomPromoteur()).isEqualTo("Nouveau nom");
        assertThat(mapped.getLastModifiedDate()).isNotNull();
        verify(promoteurRepository).save(mapped);
    }

    @Test
    void delete_unknownId_throwsResourceNotFoundException() {
        when(promoteurRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> promoteurService.delete(1L))
                .isInstanceOf(ResourceNotFoundException.class);
        verify(promoteurRepository, never()).save(any());
    }

    @Test
    void delete_existingId_setsInactiveStatusAndPersists() {
        Promoteur promoteur = new Promoteur();
        promoteur.setIdPromoteur(1L);
        when(promoteurRepository.findById(1L)).thenReturn(Optional.of(promoteur));
        when(promoteurRepository.save(promoteur)).thenReturn(promoteur);

        promoteurService.delete(1L);

        ArgumentCaptor<Promoteur> captor = ArgumentCaptor.forClass(Promoteur.class);
        verify(promoteurRepository, times(1)).save(captor.capture());
        assertThat(captor.getValue().getStatut().getIdStatut()).isEqualTo(EStatut.INACTIF);
        assertThat(captor.getValue().getLastModifiedDate()).isNotNull();
    }

    @Test
    void mapToDTO_nullEntity_returnsEmptyDtoWithoutCallingMapper() throws Exception {
        Method mapToDTO = PromoteurServiceImpl.class.getDeclaredMethod("mapToDTO", Promoteur.class);
        mapToDTO.setAccessible(true);

        PromoteurDTO result = (PromoteurDTO) mapToDTO.invoke(promoteurService, new Object[]{null});

        assertThat(result).isNotNull();
        assertThat(result.getIdPromoteur()).isNull();
        verifyNoMoreInteractions(mapper);
    }
}
