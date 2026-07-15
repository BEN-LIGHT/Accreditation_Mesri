package univ.gov.campusfaso.dgri_accreditation.service.impl;

import com.github.dozermapper.core.Mapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import univ.gov.campusfaso.dgri_accreditation.dto.CommissaireExpertDTO;
import univ.gov.campusfaso.dgri_accreditation.entities.CommissaireExpert;
import univ.gov.campusfaso.dgri_accreditation.exceptions.ResourceNotFoundException;
import univ.gov.campusfaso.dgri_accreditation.repositories.CommissaireExpertRepository;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CommissaireExpertServiceImplTest {

    @Mock
    private CommissaireExpertRepository commissaireExpertRepository;

    @Mock
    private Mapper mapper;

    @InjectMocks
    private CommissaireExpertServiceImpl commissaireExpertService;

    @Test
    void findAll_returnsMappedList() {
        CommissaireExpert entity = new CommissaireExpert();
        entity.setId(1L);
        CommissaireExpertDTO dto = new CommissaireExpertDTO();
        dto.setId(1L);
        when(commissaireExpertRepository.findAll()).thenReturn(List.of(entity));
        when(mapper.map(entity, CommissaireExpertDTO.class)).thenReturn(dto);

        assertThat(commissaireExpertService.findAll()).hasSize(1);
    }

    @Test
    void findById_existingId_returnsMappedDto() {
        CommissaireExpert entity = new CommissaireExpert();
        entity.setId(1L);
        CommissaireExpertDTO dto = new CommissaireExpertDTO();
        dto.setSpecialite("Droit");
        when(commissaireExpertRepository.findById(1L)).thenReturn(Optional.of(entity));
        when(mapper.map(entity, CommissaireExpertDTO.class)).thenReturn(dto);

        assertThat(commissaireExpertService.findById(1L).getSpecialite()).isEqualTo("Droit");
    }

    @Test
    void findById_unknownId_returnsNull() {
        when(commissaireExpertRepository.findById(99L)).thenReturn(Optional.empty());

        assertThat(commissaireExpertService.findById(99L)).isNull();
    }

    @Test
    void findAllActifs_returnsMappedList() {
        CommissaireExpert entity = new CommissaireExpert();
        entity.setActif(true);
        CommissaireExpertDTO dto = new CommissaireExpertDTO();
        dto.setActif(true);
        when(commissaireExpertRepository.findByActif(true)).thenReturn(List.of(entity));
        when(mapper.map(entity, CommissaireExpertDTO.class)).thenReturn(dto);

        assertThat(commissaireExpertService.findAllActifs()).hasSize(1);
    }

    @Test
    void findBySpecialite_returnsMappedList() {
        CommissaireExpert entity = new CommissaireExpert();
        entity.setSpecialite("Finance");
        CommissaireExpertDTO dto = new CommissaireExpertDTO();
        dto.setSpecialite("Finance");
        when(commissaireExpertRepository.findBySpecialite("Finance")).thenReturn(List.of(entity));
        when(mapper.map(entity, CommissaireExpertDTO.class)).thenReturn(dto);

        assertThat(commissaireExpertService.findBySpecialite("Finance")).hasSize(1);
    }

    @Test
    void create_actifNotProvided_defaultsToTrue() {
        CommissaireExpertDTO createDto = new CommissaireExpertDTO();
        CommissaireExpert mapped = new CommissaireExpert();
        mapped.setActif(null);
        CommissaireExpert saved = new CommissaireExpert();
        saved.setId(2L);
        saved.setActif(true);
        CommissaireExpertDTO resultDto = new CommissaireExpertDTO();
        resultDto.setId(2L);
        resultDto.setActif(true);

        when(mapper.map(createDto, CommissaireExpert.class)).thenReturn(mapped);
        when(commissaireExpertRepository.save(mapped)).thenReturn(saved);
        when(mapper.map(saved, CommissaireExpertDTO.class)).thenReturn(resultDto);

        CommissaireExpertDTO result = commissaireExpertService.create(createDto);

        assertThat(mapped.getActif()).isTrue();
        assertThat(result.getId()).isEqualTo(2L);
    }

    @Test
    void create_actifExplicitlyProvided_isKeptAsIs() {
        CommissaireExpertDTO createDto = new CommissaireExpertDTO();
        CommissaireExpert mapped = new CommissaireExpert();
        mapped.setActif(false);
        CommissaireExpert saved = new CommissaireExpert();
        saved.setId(3L);
        CommissaireExpertDTO resultDto = new CommissaireExpertDTO();
        resultDto.setId(3L);

        when(mapper.map(createDto, CommissaireExpert.class)).thenReturn(mapped);
        when(commissaireExpertRepository.save(mapped)).thenReturn(saved);
        when(mapper.map(saved, CommissaireExpertDTO.class)).thenReturn(resultDto);

        commissaireExpertService.create(createDto);

        assertThat(mapped.getActif()).isFalse();
    }

    @Test
    void update_unknownId_throwsResourceNotFoundException() {
        when(commissaireExpertRepository.findById(99L)).thenReturn(Optional.empty());
        CommissaireExpertDTO dto = new CommissaireExpertDTO();

        assertThatThrownBy(() -> commissaireExpertService.update(99L, dto))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void update_actifProvided_updatesActifField() {
        CommissaireExpert existing = new CommissaireExpert();
        existing.setId(1L);
        existing.setActif(false);
        CommissaireExpertDTO updateDto = new CommissaireExpertDTO();
        updateDto.setSpecialite("Genie civil");
        updateDto.setDiplomes("Ingenieur");
        updateDto.setExperienceAnnees(10);
        updateDto.setActif(true);
        CommissaireExpertDTO resultDto = new CommissaireExpertDTO();
        resultDto.setActif(true);

        when(commissaireExpertRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(commissaireExpertRepository.save(existing)).thenReturn(existing);
        when(mapper.map(existing, CommissaireExpertDTO.class)).thenReturn(resultDto);

        CommissaireExpertDTO result = commissaireExpertService.update(1L, updateDto);

        assertThat(existing.getSpecialite()).isEqualTo("Genie civil");
        assertThat(existing.getActif()).isTrue();
        assertThat(result.getActif()).isTrue();
    }

    @Test
    void update_actifNotProvided_keepsExistingActifValue() {
        CommissaireExpert existing = new CommissaireExpert();
        existing.setId(1L);
        existing.setActif(true);
        CommissaireExpertDTO updateDto = new CommissaireExpertDTO();
        CommissaireExpertDTO resultDto = new CommissaireExpertDTO();

        when(commissaireExpertRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(commissaireExpertRepository.save(existing)).thenReturn(existing);
        when(mapper.map(existing, CommissaireExpertDTO.class)).thenReturn(resultDto);

        commissaireExpertService.update(1L, updateDto);

        assertThat(existing.getActif()).isTrue();
    }

    @Test
    void activate_unknownId_throwsResourceNotFoundException() {
        when(commissaireExpertRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> commissaireExpertService.activate(99L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void deactivate_existingId_setsActifFalse() {
        CommissaireExpert existing = new CommissaireExpert();
        existing.setId(1L);
        existing.setActif(true);
        CommissaireExpertDTO resultDto = new CommissaireExpertDTO();
        resultDto.setActif(false);
        when(commissaireExpertRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(commissaireExpertRepository.save(existing)).thenReturn(existing);
        when(mapper.map(existing, CommissaireExpertDTO.class)).thenReturn(resultDto);

        CommissaireExpertDTO result = commissaireExpertService.deactivate(1L);

        assertThat(existing.getActif()).isFalse();
        assertThat(result.getActif()).isFalse();
    }

    @Test
    void deactivate_unknownId_throwsResourceNotFoundException() {
        when(commissaireExpertRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> commissaireExpertService.deactivate(99L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void delete_existingId_deletesEntity() {
        CommissaireExpert existing = new CommissaireExpert();
        existing.setId(1L);
        when(commissaireExpertRepository.findById(1L)).thenReturn(Optional.of(existing));

        commissaireExpertService.delete(1L);

        org.mockito.Mockito.verify(commissaireExpertRepository).delete(existing);
    }

    @Test
    void delete_unknownId_throwsResourceNotFoundException() {
        when(commissaireExpertRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> commissaireExpertService.delete(99L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void isActive_delegatesToRepository() {
        when(commissaireExpertRepository.isCommissaireActif(1L)).thenReturn(true);

        assertThat(commissaireExpertService.isActive(1L)).isTrue();
    }

    @Test
    void countBySpecialite_delegatesToRepository() {
        when(commissaireExpertRepository.countBySpecialite("Droit")).thenReturn(3L);

        assertThat(commissaireExpertService.countBySpecialite("Droit")).isEqualTo(3L);
    }
}
