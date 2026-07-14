package univ.gov.campusfaso.dgri_accreditation.service.impl;

import com.github.dozermapper.core.Mapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import univ.gov.campusfaso.dgri_accreditation.entities.Notification;
import univ.gov.campusfaso.dgri_accreditation.entities.Statut;
import univ.gov.campusfaso.dgri_accreditation.enums.EStatut;
import univ.gov.campusfaso.dgri_accreditation.repositories.DemandeAccreditationRepository;
import univ.gov.campusfaso.dgri_accreditation.repositories.NotificationRepository;
import univ.gov.campusfaso.dgri_accreditation.dto.NotificationDTO;
import univ.gov.campusfaso.dgri_accreditation.exceptions.ResourceNotFoundException;
import univ.gov.campusfaso.dgri_accreditation.service.NotificationService;
import univ.gov.campusfaso.dgri_accreditation.utils.DateFormatter;
import univ.gov.campusfaso.dgri_accreditation.exceptions.DtoNullException;
import univ.gov.campusfaso.dgri_accreditation.utils.ErrorMessages;

import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
public class NotificationServiceImpl implements NotificationService {

	private static final String ENTITE_NOTIFICATION = "Notification ";

	private final NotificationRepository notificationRepository;
	private final DemandeAccreditationRepository demandeAccreditationRepository;
	private final DateFormatter dateFormatter;
	private final Mapper mapper;
	
	@Override
	public List<NotificationDTO> findAll() {
		return notificationRepository.findAll()
					   .stream()
					   .map(this::mapToDTO)
					   .toList();
	}
	
	@Override
	public NotificationDTO findById(Long id) {
		Notification notification = notificationRepository.findById(id)
											.orElseThrow(() -> new ResourceNotFoundException(ErrorMessages.getResourceNotFoundMessage(ENTITE_NOTIFICATION, id)));
		return mapToDTO(notification);
	}
	
	@Override
	public NotificationDTO create(NotificationDTO createNotificationDTO) {
		if (createNotificationDTO == null) {
			throw new DtoNullException(ErrorMessages.getDtoNullMessage());
		}
		if (createNotificationDTO.getIdNotification() != null) {
			throw new IllegalArgumentException("Pas de id requis");
		}
		Long idDemmande = createNotificationDTO.getDemandeAccreditation().getIdDemandeAccreditation();
		demandeAccreditationRepository.findById(idDemmande)
				.orElseThrow(() -> new ResourceNotFoundException(ErrorMessages.getResourceNotFoundMessage("Demande ", idDemmande)));
		
		Notification notification = mapper.map(createNotificationDTO, Notification.class);
		return mapToDTO(notificationRepository.save(notification));
	}
	
	@Override
	public NotificationDTO update(Long id, NotificationDTO updateNotificationDTO) {
		if (!notificationRepository.existsById(id) || !updateNotificationDTO.getIdNotification().equals(id)) {
			throw new ResourceNotFoundException(ErrorMessages.getResourceNotFoundMessage(ENTITE_NOTIFICATION, id));
		}
		Notification notification = mapper.map(updateNotificationDTO, Notification.class);
		return mapToDTO(notificationRepository.save(notification));
		
	}
	
	@Override
	public void delete(Long id) {
		Notification notification = notificationRepository.findById(id)
											.orElseThrow(() -> new ResourceNotFoundException(ErrorMessages.getResourceNotFoundMessage(ENTITE_NOTIFICATION, id)));
		notification.setStatut(new Statut(EStatut.INACTIF));
		notification.setLastModifiedDate(Instant.now());
		notificationRepository.save(notification);
	}
	
	private NotificationDTO mapToDTO(Notification notification) {
		NotificationDTO dto = new NotificationDTO();
		if (notification != null) {
			dto = mapper.map(notification, NotificationDTO.class);
			String date = dateFormatter.getInstantDateString(dto.getDateEnvoi());
			dto.setDateEnvoiString(date);
		}
		return dto;
	}
}
