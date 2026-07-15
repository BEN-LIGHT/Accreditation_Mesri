package univ.gov.campusfaso.dgri_accreditation.service.impl;

import com.github.dozermapper.core.Mapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import univ.gov.campusfaso.dgri_accreditation.dto.TypeDocumentDTO;
import univ.gov.campusfaso.dgri_accreditation.entities.TypeDocument;
import univ.gov.campusfaso.dgri_accreditation.enums.EStatut;
import univ.gov.campusfaso.dgri_accreditation.exceptions.DtoNullException;
import univ.gov.campusfaso.dgri_accreditation.exceptions.ResourceNotFoundException;
import univ.gov.campusfaso.dgri_accreditation.repositories.TypeDocumentRepository;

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
class TypeDocumentServiceImplTest {

    @Mock
    private TypeDocumentRepository typeDocumentRepository;

    @Mock
    private Mapper mapper;

    @InjectMocks
    private TypeDocumentServiceImpl typeDocumentService;

    @Test
    void findAll_repositoryReturnsEntities_returnsMappedDtoList() {
        TypeDocument entity = new TypeDocument();
        entity.setIdTypeDocument(1L);
        TypeDocumentDTO dto = new TypeDocumentDTO();
        dto.setIdTypeDocument(1L);
        when(typeDocumentRepository.findAll()).thenReturn(List.of(entity));
        when(mapper.map(entity, TypeDocumentDTO.class)).thenReturn(dto);

        assertThat(typeDocumentService.findAll()).hasSize(1);
    }

    @Test
    void findAll_repositoryReturnsEmptyList_returnsEmptyList() {
        when(typeDocumentRepository.findAll()).thenReturn(List.of());

        assertThat(typeDocumentService.findAll()).isEmpty();
    }

    @Test
    void findById_existingId_returnsMappedDto() {
        TypeDocument entity = new TypeDocument();
        entity.setIdTypeDocument(1L);
        TypeDocumentDTO dto = new TypeDocumentDTO();
        dto.setLibelleTypeDocument("CV");
        when(typeDocumentRepository.findById(1L)).thenReturn(Optional.of(entity));
        when(mapper.map(entity, TypeDocumentDTO.class)).thenReturn(dto);

        assertThat(typeDocumentService.findById(1L).getLibelleTypeDocument()).isEqualTo("CV");
    }

    @Test
    void findById_unknownId_throwsResourceNotFoundException() {
        when(typeDocumentRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> typeDocumentService.findById(99L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void findByLibelle_existingLibelle_returnsMappedDto() {
        TypeDocument entity = new TypeDocument();
        entity.setLibelleTypeDocument("Diplome");
        TypeDocumentDTO dto = new TypeDocumentDTO();
        dto.setLibelleTypeDocument("Diplome");
        when(typeDocumentRepository.findTypeDocumentByLibelleTypeDocument("Diplome")).thenReturn(entity);
        when(mapper.map(entity, TypeDocumentDTO.class)).thenReturn(dto);

        assertThat(typeDocumentService.findByLibelle("Diplome").getLibelleTypeDocument()).isEqualTo("Diplome");
    }

    @Test
    void findByLibelle_unknownLibelle_returnsEmptyDto() {
        when(typeDocumentRepository.findTypeDocumentByLibelleTypeDocument("Inconnu")).thenReturn(null);

        TypeDocumentDTO result = typeDocumentService.findByLibelle("Inconnu");

        assertThat(result).isNotNull();
        assertThat(result.getIdTypeDocument()).isNull();
    }

    @Test
    void create_nullDto_throwsDtoNullException() {
        assertThatThrownBy(() -> typeDocumentService.create(null))
                .isInstanceOf(DtoNullException.class);
        verifyNoMoreInteractions(typeDocumentRepository, mapper);
    }

    @Test
    void create_dtoWithIdAlreadySet_throwsIllegalArgumentException() {
        TypeDocumentDTO dto = new TypeDocumentDTO();
        dto.setIdTypeDocument(1L);

        assertThatThrownBy(() -> typeDocumentService.create(dto))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void create_validDto_savesEntityAndReturnsMappedDto() {
        TypeDocumentDTO createDto = new TypeDocumentDTO();
        createDto.setLibelleTypeDocument("Piece identite");
        TypeDocument toSave = new TypeDocument();
        TypeDocument saved = new TypeDocument();
        saved.setIdTypeDocument(4L);
        TypeDocumentDTO resultDto = new TypeDocumentDTO();
        resultDto.setIdTypeDocument(4L);

        when(mapper.map(createDto, TypeDocument.class)).thenReturn(toSave);
        when(typeDocumentRepository.save(toSave)).thenReturn(saved);
        when(mapper.map(saved, TypeDocumentDTO.class)).thenReturn(resultDto);

        assertThat(typeDocumentService.create(createDto).getIdTypeDocument()).isEqualTo(4L);
    }

    @Test
    void update_unknownId_throwsResourceNotFoundException() {
        TypeDocumentDTO dto = new TypeDocumentDTO();
        dto.setIdTypeDocument(1L);
        when(typeDocumentRepository.existsById(1L)).thenReturn(false);

        assertThatThrownBy(() -> typeDocumentService.update(1L, dto))
                .isInstanceOf(ResourceNotFoundException.class);
        verify(typeDocumentRepository, never()).save(any());
    }

    @Test
    void update_idMismatch_throwsResourceNotFoundException() {
        TypeDocumentDTO dto = new TypeDocumentDTO();
        dto.setIdTypeDocument(2L);
        when(typeDocumentRepository.existsById(1L)).thenReturn(true);

        assertThatThrownBy(() -> typeDocumentService.update(1L, dto))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void update_validDto_savesEntityAndReturnsMappedDto() {
        TypeDocumentDTO updateDto = new TypeDocumentDTO();
        updateDto.setIdTypeDocument(1L);
        TypeDocument mapped = new TypeDocument();
        mapped.setIdTypeDocument(1L);
        TypeDocumentDTO resultDto = new TypeDocumentDTO();
        resultDto.setLibelleTypeDocument("Modifie");

        when(typeDocumentRepository.existsById(1L)).thenReturn(true);
        when(mapper.map(updateDto, TypeDocument.class)).thenReturn(mapped);
        when(typeDocumentRepository.save(mapped)).thenReturn(mapped);
        when(mapper.map(mapped, TypeDocumentDTO.class)).thenReturn(resultDto);

        assertThat(typeDocumentService.update(1L, updateDto).getLibelleTypeDocument()).isEqualTo("Modifie");
    }

    @Test
    void delete_unknownId_throwsResourceNotFoundException() {
        when(typeDocumentRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> typeDocumentService.delete(1L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void delete_existingId_setsInactiveStatusAndPersists() {
        TypeDocument entity = new TypeDocument();
        entity.setIdTypeDocument(1L);
        when(typeDocumentRepository.findById(1L)).thenReturn(Optional.of(entity));
        when(typeDocumentRepository.save(entity)).thenReturn(entity);

        typeDocumentService.delete(1L);

        ArgumentCaptor<TypeDocument> captor = ArgumentCaptor.forClass(TypeDocument.class);
        verify(typeDocumentRepository, times(1)).save(captor.capture());
        assertThat(captor.getValue().getStatut().getIdStatut()).isEqualTo(EStatut.INACTIF);
    }
}
