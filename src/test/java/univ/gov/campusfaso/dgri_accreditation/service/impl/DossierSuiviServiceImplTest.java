package univ.gov.campusfaso.dgri_accreditation.service.impl;

import com.github.dozermapper.core.Mapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import univ.gov.campusfaso.dgri_accreditation.dto.AnneeDTO;
import univ.gov.campusfaso.dgri_accreditation.dto.DossierSuiviDTO;
import univ.gov.campusfaso.dgri_accreditation.dto.EtablissementDTO;
import univ.gov.campusfaso.dgri_accreditation.entities.Annee;
import univ.gov.campusfaso.dgri_accreditation.entities.DossierSuivi;
import univ.gov.campusfaso.dgri_accreditation.entities.Etablissement;
import univ.gov.campusfaso.dgri_accreditation.enums.EStatut;
import univ.gov.campusfaso.dgri_accreditation.exceptions.DtoNullException;
import univ.gov.campusfaso.dgri_accreditation.exceptions.ResourceNotFoundException;
import univ.gov.campusfaso.dgri_accreditation.repositories.AnneeRepository;
import univ.gov.campusfaso.dgri_accreditation.repositories.DossierSuiviRepository;
import univ.gov.campusfaso.dgri_accreditation.repositories.EtablissementRepository;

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
class DossierSuiviServiceImplTest {

    @Mock
    private DossierSuiviRepository dossierSuiviRepository;

    @Mock
    private EtablissementRepository etablissementRepository;

    @Mock
    private AnneeRepository anneeRepository;

    @Mock
    private Mapper mapper;

    @InjectMocks
    private DossierSuiviServiceImpl dossierSuiviService;

    @Test
    void findAll_repositoryReturnsEntities_returnsMappedDtoList() {
        DossierSuivi entity = new DossierSuivi();
        entity.setIdDossierSuivi(1L);
        DossierSuiviDTO dto = new DossierSuiviDTO();
        dto.setIdDossierSuivi(1L);
        when(dossierSuiviRepository.findAll()).thenReturn(List.of(entity));
        when(mapper.map(entity, DossierSuiviDTO.class)).thenReturn(dto);

        assertThat(dossierSuiviService.findAll()).hasSize(1);
    }

    @Test
    void findAll_repositoryReturnsEmptyList_returnsEmptyList() {
        when(dossierSuiviRepository.findAll()).thenReturn(List.of());

        assertThat(dossierSuiviService.findAll()).isEmpty();
    }

    @Test
    void findById_existingId_returnsMappedDto() {
        DossierSuivi entity = new DossierSuivi();
        entity.setIdDossierSuivi(1L);
        DossierSuiviDTO dto = new DossierSuiviDTO();
        dto.setLibelleDossierSuivi("Dossier A");
        when(dossierSuiviRepository.findById(1L)).thenReturn(Optional.of(entity));
        when(mapper.map(entity, DossierSuiviDTO.class)).thenReturn(dto);

        assertThat(dossierSuiviService.findById(1L).getLibelleDossierSuivi()).isEqualTo("Dossier A");
    }

    @Test
    void findById_unknownId_throwsResourceNotFoundException() {
        when(dossierSuiviRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> dossierSuiviService.findById(99L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void create_nullDto_throwsDtoNullException() {
        assertThatThrownBy(() -> dossierSuiviService.create(null))
                .isInstanceOf(DtoNullException.class);
        verifyNoMoreInteractions(dossierSuiviRepository, etablissementRepository, anneeRepository, mapper);
    }

    @Test
    void create_dtoWithIdAlreadySet_throwsIllegalArgumentException() {
        DossierSuiviDTO dto = new DossierSuiviDTO();
        dto.setIdDossierSuivi(1L);

        assertThatThrownBy(() -> dossierSuiviService.create(dto))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void create_missingEtablissement_throwsIllegalArgumentException() {
        DossierSuiviDTO dto = new DossierSuiviDTO();

        assertThatThrownBy(() -> dossierSuiviService.create(dto))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("établissement");
    }

    @Test
    void create_etablissementWithoutId_throwsIllegalArgumentException() {
        DossierSuiviDTO dto = new DossierSuiviDTO();
        dto.setEtablissement(new EtablissementDTO());

        assertThatThrownBy(() -> dossierSuiviService.create(dto))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("établissement");
    }

    @Test
    void create_missingAnnee_throwsIllegalArgumentException() {
        DossierSuiviDTO dto = new DossierSuiviDTO();
        EtablissementDTO etab = new EtablissementDTO();
        etab.setIdEtablissement(1L);
        dto.setEtablissement(etab);

        assertThatThrownBy(() -> dossierSuiviService.create(dto))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("année");
    }

    @Test
    void create_anneeWithoutId_throwsIllegalArgumentException() {
        DossierSuiviDTO dto = new DossierSuiviDTO();
        EtablissementDTO etab = new EtablissementDTO();
        etab.setIdEtablissement(1L);
        dto.setEtablissement(etab);
        dto.setAnnee(new AnneeDTO());

        assertThatThrownBy(() -> dossierSuiviService.create(dto))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("année");
    }

    @Test
    void create_unknownEtablissement_throwsResourceNotFoundException() {
        DossierSuiviDTO dto = validCreateDto();
        when(etablissementRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> dossierSuiviService.create(dto))
                .isInstanceOf(ResourceNotFoundException.class);
        verify(dossierSuiviRepository, never()).save(any());
    }

    @Test
    void create_unknownAnnee_throwsResourceNotFoundException() {
        DossierSuiviDTO dto = validCreateDto();
        when(etablissementRepository.findById(1L)).thenReturn(Optional.of(new Etablissement()));
        when(anneeRepository.findById(2L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> dossierSuiviService.create(dto))
                .isInstanceOf(ResourceNotFoundException.class);
        verify(dossierSuiviRepository, never()).save(any());
    }

    @Test
    void create_validDto_savesEntityAndReturnsMappedDto() {
        DossierSuiviDTO dto = validCreateDto();
        DossierSuivi toSave = new DossierSuivi();
        DossierSuivi saved = new DossierSuivi();
        saved.setIdDossierSuivi(10L);
        DossierSuiviDTO resultDto = new DossierSuiviDTO();
        resultDto.setIdDossierSuivi(10L);

        when(etablissementRepository.findById(1L)).thenReturn(Optional.of(new Etablissement()));
        when(anneeRepository.findById(2L)).thenReturn(Optional.of(new Annee()));
        when(mapper.map(dto, DossierSuivi.class)).thenReturn(toSave);
        when(dossierSuiviRepository.save(toSave)).thenReturn(saved);
        when(mapper.map(saved, DossierSuiviDTO.class)).thenReturn(resultDto);

        assertThat(dossierSuiviService.create(dto).getIdDossierSuivi()).isEqualTo(10L);
    }

    private DossierSuiviDTO validCreateDto() {
        DossierSuiviDTO dto = new DossierSuiviDTO();
        EtablissementDTO etab = new EtablissementDTO();
        etab.setIdEtablissement(1L);
        dto.setEtablissement(etab);
        AnneeDTO annee = new AnneeDTO();
        annee.setIdAnnee(2L);
        dto.setAnnee(annee);
        return dto;
    }

    @Test
    void update_unknownId_throwsResourceNotFoundException() {
        DossierSuiviDTO dto = new DossierSuiviDTO();
        dto.setIdDossierSuivi(1L);
        when(dossierSuiviRepository.existsById(1L)).thenReturn(false);

        assertThatThrownBy(() -> dossierSuiviService.update(1L, dto))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void update_idMismatch_throwsResourceNotFoundException() {
        DossierSuiviDTO dto = new DossierSuiviDTO();
        dto.setIdDossierSuivi(2L);
        when(dossierSuiviRepository.existsById(1L)).thenReturn(true);

        assertThatThrownBy(() -> dossierSuiviService.update(1L, dto))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void update_validDto_savesEntityAndReturnsMappedDto() {
        DossierSuiviDTO updateDto = new DossierSuiviDTO();
        updateDto.setIdDossierSuivi(1L);
        DossierSuivi mapped = new DossierSuivi();
        mapped.setIdDossierSuivi(1L);
        DossierSuiviDTO resultDto = new DossierSuiviDTO();
        resultDto.setLibelleDossierSuivi("Modifie");

        when(dossierSuiviRepository.existsById(1L)).thenReturn(true);
        when(mapper.map(updateDto, DossierSuivi.class)).thenReturn(mapped);
        when(dossierSuiviRepository.save(mapped)).thenReturn(mapped);
        when(mapper.map(mapped, DossierSuiviDTO.class)).thenReturn(resultDto);

        assertThat(dossierSuiviService.update(1L, updateDto).getLibelleDossierSuivi()).isEqualTo("Modifie");
    }

    @Test
    void delete_unknownId_throwsResourceNotFoundException() {
        when(dossierSuiviRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> dossierSuiviService.delete(1L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void delete_existingId_setsInactiveStatusAndPersists() {
        DossierSuivi entity = new DossierSuivi();
        entity.setIdDossierSuivi(1L);
        when(dossierSuiviRepository.findById(1L)).thenReturn(Optional.of(entity));
        when(dossierSuiviRepository.save(entity)).thenReturn(entity);

        dossierSuiviService.delete(1L);

        ArgumentCaptor<DossierSuivi> captor = ArgumentCaptor.forClass(DossierSuivi.class);
        verify(dossierSuiviRepository, times(1)).save(captor.capture());
        assertThat(captor.getValue().getStatut().getIdStatut()).isEqualTo(EStatut.INACTIF);
    }
}
