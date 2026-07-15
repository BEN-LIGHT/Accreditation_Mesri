package univ.gov.campusfaso.dgri_accreditation.service.impl;

import com.github.dozermapper.core.Mapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import univ.gov.campusfaso.dgri_accreditation.dto.DemandeAccreditationDTO;
import univ.gov.campusfaso.dgri_accreditation.dto.NotificationDTO;
import univ.gov.campusfaso.dgri_accreditation.entities.DemandeAccreditation;
import univ.gov.campusfaso.dgri_accreditation.entities.Notification;
import univ.gov.campusfaso.dgri_accreditation.enums.EStatut;
import univ.gov.campusfaso.dgri_accreditation.exceptions.DtoNullException;
import univ.gov.campusfaso.dgri_accreditation.exceptions.ResourceNotFoundException;
import univ.gov.campusfaso.dgri_accreditation.repositories.DemandeAccreditationRepository;
import univ.gov.campusfaso.dgri_accreditation.repositories.NotificationRepository;
import univ.gov.campusfaso.dgri_accreditation.utils.DateFormatter;

import java.time.Instant;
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
class NotificationServiceImplTest {

    @Mock
    private NotificationRepository notificationRepository;

    @Mock
    private DemandeAccreditationRepository demandeAccreditationRepository;

    @Mock
    private DateFormatter dateFormatter;

    @Mock
    private Mapper mapper;

    @InjectMocks
    private NotificationServiceImpl notificationService;

    @Test
    void findAll_repositoryReturnsEntities_returnsMappedDtoListWithFormattedDate() {
        Notification entity = new Notification();
        entity.setIdNotification(1L);
        entity.setDateEnvoi(Instant.parse("2026-01-10T00:00:00Z"));
        NotificationDTO dto = new NotificationDTO();
        dto.setIdNotification(1L);
        dto.setDateEnvoi(entity.getDateEnvoi());

        when(notificationRepository.findAll()).thenReturn(List.of(entity));
        when(mapper.map(entity, NotificationDTO.class)).thenReturn(dto);
        when(dateFormatter.getInstantDateString(dto.getDateEnvoi())).thenReturn("2026-01-10");

        List<NotificationDTO> result = notificationService.findAll();

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getDateEnvoiString()).isEqualTo("2026-01-10");
    }

    @Test
    void findAll_repositoryReturnsEmptyList_returnsEmptyList() {
        when(notificationRepository.findAll()).thenReturn(List.of());

        assertThat(notificationService.findAll()).isEmpty();
    }

    @Test
    void findById_existingId_returnsMappedDto() {
        Notification entity = new Notification();
        entity.setIdNotification(1L);
        NotificationDTO dto = new NotificationDTO();
        dto.setMessage("Bienvenue");

        when(notificationRepository.findById(1L)).thenReturn(Optional.of(entity));
        when(mapper.map(entity, NotificationDTO.class)).thenReturn(dto);
        when(dateFormatter.getInstantDateString(any())).thenReturn(null);

        assertThat(notificationService.findById(1L).getMessage()).isEqualTo("Bienvenue");
    }

    @Test
    void findById_unknownId_throwsResourceNotFoundException() {
        when(notificationRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> notificationService.findById(99L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void create_nullDto_throwsDtoNullException() {
        assertThatThrownBy(() -> notificationService.create(null))
                .isInstanceOf(DtoNullException.class);
        verifyNoMoreInteractions(notificationRepository, demandeAccreditationRepository, mapper);
    }

    @Test
    void create_dtoWithIdAlreadySet_throwsIllegalArgumentException() {
        NotificationDTO dto = new NotificationDTO();
        dto.setIdNotification(1L);

        assertThatThrownBy(() -> notificationService.create(dto))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void create_unknownDemande_throwsResourceNotFoundException() {
        NotificationDTO dto = new NotificationDTO();
        DemandeAccreditationDTO demandeDto = new DemandeAccreditationDTO();
        demandeDto.setIdDemandeAccreditation(7L);
        dto.setDemandeAccreditation(demandeDto);
        when(demandeAccreditationRepository.findById(7L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> notificationService.create(dto))
                .isInstanceOf(ResourceNotFoundException.class);
        verify(notificationRepository, never()).save(any());
    }

    @Test
    void create_validDto_savesEntityAndReturnsMappedDto() {
        NotificationDTO createDto = new NotificationDTO();
        DemandeAccreditationDTO demandeDto = new DemandeAccreditationDTO();
        demandeDto.setIdDemandeAccreditation(7L);
        createDto.setDemandeAccreditation(demandeDto);
        DemandeAccreditation demande = new DemandeAccreditation();
        demande.setIdDemandeAccreditation(7L);
        Notification toSave = new Notification();
        Notification saved = new Notification();
        saved.setIdNotification(3L);
        NotificationDTO resultDto = new NotificationDTO();
        resultDto.setIdNotification(3L);

        when(demandeAccreditationRepository.findById(7L)).thenReturn(Optional.of(demande));
        when(mapper.map(createDto, Notification.class)).thenReturn(toSave);
        when(notificationRepository.save(toSave)).thenReturn(saved);
        when(mapper.map(saved, NotificationDTO.class)).thenReturn(resultDto);
        when(dateFormatter.getInstantDateString(any())).thenReturn(null);

        assertThat(notificationService.create(createDto).getIdNotification()).isEqualTo(3L);
    }

    @Test
    void update_unknownId_throwsResourceNotFoundException() {
        NotificationDTO dto = new NotificationDTO();
        dto.setIdNotification(1L);
        when(notificationRepository.existsById(1L)).thenReturn(false);

        assertThatThrownBy(() -> notificationService.update(1L, dto))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void update_idMismatch_throwsResourceNotFoundException() {
        NotificationDTO dto = new NotificationDTO();
        dto.setIdNotification(2L);
        when(notificationRepository.existsById(1L)).thenReturn(true);

        assertThatThrownBy(() -> notificationService.update(1L, dto))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void update_validDto_savesEntityAndReturnsMappedDto() {
        NotificationDTO updateDto = new NotificationDTO();
        updateDto.setIdNotification(1L);
        Notification mapped = new Notification();
        mapped.setIdNotification(1L);
        NotificationDTO resultDto = new NotificationDTO();
        resultDto.setMessage("Mis a jour");

        when(notificationRepository.existsById(1L)).thenReturn(true);
        when(mapper.map(updateDto, Notification.class)).thenReturn(mapped);
        when(notificationRepository.save(mapped)).thenReturn(mapped);
        when(mapper.map(mapped, NotificationDTO.class)).thenReturn(resultDto);
        when(dateFormatter.getInstantDateString(any())).thenReturn(null);

        assertThat(notificationService.update(1L, updateDto).getMessage()).isEqualTo("Mis a jour");
    }

    @Test
    void delete_unknownId_throwsResourceNotFoundException() {
        when(notificationRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> notificationService.delete(1L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void delete_existingId_setsInactiveStatusAndPersists() {
        Notification entity = new Notification();
        entity.setIdNotification(1L);
        when(notificationRepository.findById(1L)).thenReturn(Optional.of(entity));
        when(notificationRepository.save(entity)).thenReturn(entity);

        notificationService.delete(1L);

        ArgumentCaptor<Notification> captor = ArgumentCaptor.forClass(Notification.class);
        verify(notificationRepository, times(1)).save(captor.capture());
        assertThat(captor.getValue().getStatut().getIdStatut()).isEqualTo(EStatut.INACTIF);
    }
}
