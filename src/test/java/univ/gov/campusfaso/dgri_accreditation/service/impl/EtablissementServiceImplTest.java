package univ.gov.campusfaso.dgri_accreditation.service.impl;

import com.github.dozermapper.core.Mapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import univ.gov.campusfaso.dgri_accreditation.dto.EtablissementDTO;
import univ.gov.campusfaso.dgri_accreditation.dto.PromoteurDTO;
import univ.gov.campusfaso.dgri_accreditation.dto.TypeEtablissementDTO;
import univ.gov.campusfaso.dgri_accreditation.dto.TypeRechercheDTO;
import univ.gov.campusfaso.dgri_accreditation.entities.Etablissement;
import univ.gov.campusfaso.dgri_accreditation.entities.Promoteur;
import univ.gov.campusfaso.dgri_accreditation.entities.TypeEtablissement;
import univ.gov.campusfaso.dgri_accreditation.entities.TypeRecherche;
import univ.gov.campusfaso.dgri_accreditation.enums.EStatut;
import univ.gov.campusfaso.dgri_accreditation.exceptions.DtoNullException;
import univ.gov.campusfaso.dgri_accreditation.exceptions.ResourceNotFoundException;
import univ.gov.campusfaso.dgri_accreditation.repositories.EtablissementRepository;
import univ.gov.campusfaso.dgri_accreditation.repositories.PromoteurRepository;
import univ.gov.campusfaso.dgri_accreditation.repositories.TypeEtablissementRepository;
import univ.gov.campusfaso.dgri_accreditation.repositories.TypeRechercheRepository;
import univ.gov.campusfaso.dgri_accreditation.utils.DateFormatter;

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
class EtablissementServiceImplTest {

    @Mock
    private EtablissementRepository etablissementRepository;

    @Mock
    private PromoteurRepository promoteurRepository;

    @Mock
    private TypeRechercheRepository typeRechercheRepository;

    @Mock
    private TypeEtablissementRepository typeEtablissementRepository;

    @Mock
    private DateFormatter dateFormatter;

    @Mock
    private Mapper mapper;

    @InjectMocks
    private EtablissementServiceImpl etablissementService;

    @Test
    void findAll_repositoryReturnsEntities_returnsMappedDtoList() {
        Etablissement entity = new Etablissement();
        entity.setIdEtablissement(1L);
        EtablissementDTO dto = new EtablissementDTO();
        when(etablissementRepository.findAll()).thenReturn(List.of(entity));
        when(mapper.map(entity, EtablissementDTO.class)).thenReturn(dto);
        when(dateFormatter.getLocalDateString(any())).thenReturn(null);

        assertThat(etablissementService.findAll()).hasSize(1);
    }

    @Test
    void findAll_repositoryReturnsEmptyList_returnsEmptyList() {
        when(etablissementRepository.findAll()).thenReturn(List.of());

        assertThat(etablissementService.findAll()).isEmpty();
    }

    @Test
    void findById_existingId_returnsMappedDtoWithFormattedDate() {
        Etablissement entity = new Etablissement();
        entity.setIdEtablissement(1L);
        EtablissementDTO dto = new EtablissementDTO();
        when(etablissementRepository.findById(1L)).thenReturn(Optional.of(entity));
        when(mapper.map(entity, EtablissementDTO.class)).thenReturn(dto);
        when(dateFormatter.getLocalDateString(any())).thenReturn("15/01/2026");

        assertThat(etablissementService.findById(1L).getDateCreationString()).isEqualTo("15/01/2026");
    }

    @Test
    void findById_unknownId_throwsResourceNotFoundException() {
        when(etablissementRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> etablissementService.findById(99L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void create_nullDto_throwsDtoNullException() {
        assertThatThrownBy(() -> etablissementService.create(null))
                .isInstanceOf(DtoNullException.class);
        verifyNoMoreInteractions(etablissementRepository, promoteurRepository, typeRechercheRepository, typeEtablissementRepository, mapper);
    }

    @Test
    void create_dtoWithIdAlreadySet_throwsIllegalArgumentException() {
        EtablissementDTO dto = new EtablissementDTO();
        dto.setIdEtablissement(1L);

        assertThatThrownBy(() -> etablissementService.create(dto))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void create_missingPromoteur_throwsIllegalArgumentException() {
        EtablissementDTO dto = new EtablissementDTO();

        assertThatThrownBy(() -> etablissementService.create(dto))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("promoteur");
    }

    @Test
    void create_missingTypeEtablissement_throwsIllegalArgumentException() {
        EtablissementDTO dto = new EtablissementDTO();
        dto.setPromoteur(promoteurDto());

        assertThatThrownBy(() -> etablissementService.create(dto))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("type d'établissement");
    }

    @Test
    void create_missingTypeRecherche_throwsIllegalArgumentException() {
        EtablissementDTO dto = new EtablissementDTO();
        dto.setPromoteur(promoteurDto());
        dto.setTypeEtablissement(typeEtablissementDto());

        assertThatThrownBy(() -> etablissementService.create(dto))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("type de recherche");
    }

    @Test
    void create_unknownTypeEtablissement_throwsResourceNotFoundException() {
        EtablissementDTO dto = validDto();
        when(typeEtablissementRepository.findById(2L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> etablissementService.create(dto))
                .isInstanceOf(ResourceNotFoundException.class);
        verify(etablissementRepository, never()).save(any());
    }

    @Test
    void create_unknownTypeRecherche_throwsResourceNotFoundException() {
        EtablissementDTO dto = validDto();
        when(typeEtablissementRepository.findById(2L)).thenReturn(Optional.of(new TypeEtablissement()));
        when(typeRechercheRepository.findById(3L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> etablissementService.create(dto))
                .isInstanceOf(ResourceNotFoundException.class);
        verify(etablissementRepository, never()).save(any());
    }

    @Test
    void create_unknownPromoteur_throwsResourceNotFoundException() {
        EtablissementDTO dto = validDto();
        when(typeEtablissementRepository.findById(2L)).thenReturn(Optional.of(new TypeEtablissement()));
        when(typeRechercheRepository.findById(3L)).thenReturn(Optional.of(new TypeRecherche()));
        when(promoteurRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> etablissementService.create(dto))
                .isInstanceOf(ResourceNotFoundException.class);
        verify(etablissementRepository, never()).save(any());
    }

    @Test
    void create_estActifNull_defaultsToTrue() {
        EtablissementDTO dto = validDto();
        dto.setEstActif(null);
        Etablissement mapped = new Etablissement();
        Etablissement saved = new Etablissement();
        saved.setIdEtablissement(9L);
        EtablissementDTO resultDto = new EtablissementDTO();

        stubRelationsFound();
        when(mapper.map(dto, Etablissement.class)).thenReturn(mapped);
        when(etablissementRepository.save(any(Etablissement.class))).thenReturn(saved);
        when(mapper.map(saved, EtablissementDTO.class)).thenReturn(resultDto);
        when(dateFormatter.getLocalDateString(any())).thenReturn(null);

        etablissementService.create(dto);

        ArgumentCaptor<Etablissement> captor = ArgumentCaptor.forClass(Etablissement.class);
        verify(etablissementRepository).save(captor.capture());
        assertThat(captor.getValue().isEstActif()).isTrue();
    }

    @Test
    void create_estActifExplicitlyFalse_isRespected() {
        EtablissementDTO dto = validDto();
        dto.setEstActif(false);
        Etablissement mapped = new Etablissement();
        Etablissement saved = new Etablissement();
        EtablissementDTO resultDto = new EtablissementDTO();

        stubRelationsFound();
        when(mapper.map(dto, Etablissement.class)).thenReturn(mapped);
        when(etablissementRepository.save(any(Etablissement.class))).thenReturn(saved);
        when(mapper.map(saved, EtablissementDTO.class)).thenReturn(resultDto);
        when(dateFormatter.getLocalDateString(any())).thenReturn(null);

        etablissementService.create(dto);

        ArgumentCaptor<Etablissement> captor = ArgumentCaptor.forClass(Etablissement.class);
        verify(etablissementRepository).save(captor.capture());
        assertThat(captor.getValue().isEstActif()).isFalse();
    }

    private void stubRelationsFound() {
        when(typeEtablissementRepository.findById(2L)).thenReturn(Optional.of(new TypeEtablissement()));
        when(typeRechercheRepository.findById(3L)).thenReturn(Optional.of(new TypeRecherche()));
        when(promoteurRepository.findById(1L)).thenReturn(Optional.of(new Promoteur()));
    }

    private PromoteurDTO promoteurDto() {
        PromoteurDTO p = new PromoteurDTO();
        p.setIdPromoteur(1L);
        return p;
    }

    private TypeEtablissementDTO typeEtablissementDto() {
        TypeEtablissementDTO t = new TypeEtablissementDTO();
        t.setIdTypeEtablissement(2L);
        return t;
    }

    private TypeRechercheDTO typeRechercheDto() {
        TypeRechercheDTO t = new TypeRechercheDTO();
        t.setIdTypeRecherche(3L);
        return t;
    }

    private EtablissementDTO validDto() {
        EtablissementDTO dto = new EtablissementDTO();
        dto.setPromoteur(promoteurDto());
        dto.setTypeEtablissement(typeEtablissementDto());
        dto.setTypeRecherche(typeRechercheDto());
        return dto;
    }

    @Test
    void update_unknownId_throwsResourceNotFoundException() {
        when(etablissementRepository.findById(1L)).thenReturn(Optional.empty());
        EtablissementDTO dto = new EtablissementDTO();

        assertThatThrownBy(() -> etablissementService.update(1L, dto))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void update_idMismatch_throwsResourceNotFoundException() {
        Etablissement existant = new Etablissement();
        existant.setIdEtablissement(1L);
        EtablissementDTO dto = new EtablissementDTO();
        dto.setIdEtablissement(2L);
        when(etablissementRepository.findById(1L)).thenReturn(Optional.of(existant));

        assertThatThrownBy(() -> etablissementService.update(1L, dto))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void update_estActifNull_keepsExistingValue() {
        Etablissement existant = new Etablissement();
        existant.setIdEtablissement(1L);
        existant.setEstActif(true);
        EtablissementDTO dto = new EtablissementDTO();
        dto.setIdEtablissement(1L);
        dto.setEstActif(null);
        Etablissement mapped = new Etablissement();
        EtablissementDTO resultDto = new EtablissementDTO();

        when(etablissementRepository.findById(1L)).thenReturn(Optional.of(existant));
        when(mapper.map(dto, Etablissement.class)).thenReturn(mapped);
        when(etablissementRepository.save(any(Etablissement.class))).thenReturn(mapped);
        when(mapper.map(mapped, EtablissementDTO.class)).thenReturn(resultDto);
        when(dateFormatter.getLocalDateString(any())).thenReturn(null);

        etablissementService.update(1L, dto);

        assertThat(mapped.isEstActif()).isTrue();
    }

    @Test
    void update_estActifProvided_overridesExistingValue() {
        Etablissement existant = new Etablissement();
        existant.setIdEtablissement(1L);
        existant.setEstActif(true);
        EtablissementDTO dto = new EtablissementDTO();
        dto.setIdEtablissement(1L);
        dto.setEstActif(false);
        Etablissement mapped = new Etablissement();
        EtablissementDTO resultDto = new EtablissementDTO();

        when(etablissementRepository.findById(1L)).thenReturn(Optional.of(existant));
        when(mapper.map(dto, Etablissement.class)).thenReturn(mapped);
        when(etablissementRepository.save(any(Etablissement.class))).thenReturn(mapped);
        when(mapper.map(mapped, EtablissementDTO.class)).thenReturn(resultDto);
        when(dateFormatter.getLocalDateString(any())).thenReturn(null);

        etablissementService.update(1L, dto);

        assertThat(mapped.isEstActif()).isFalse();
    }

    @Test
    void delete_unknownId_throwsResourceNotFoundException() {
        when(etablissementRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> etablissementService.delete(1L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void delete_existingId_setsInactiveStatusAndPersists() {
        Etablissement entity = new Etablissement();
        entity.setIdEtablissement(1L);
        when(etablissementRepository.findById(1L)).thenReturn(Optional.of(entity));
        when(etablissementRepository.save(entity)).thenReturn(entity);

        etablissementService.delete(1L);

        ArgumentCaptor<Etablissement> captor = ArgumentCaptor.forClass(Etablissement.class);
        verify(etablissementRepository, times(1)).save(captor.capture());
        assertThat(captor.getValue().getStatut().getIdStatut()).isEqualTo(EStatut.INACTIF);
    }
}
