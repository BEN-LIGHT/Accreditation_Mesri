package univ.gov.campusfaso.accreditations_service.service.impl;

import com.github.dozermapper.core.Mapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import univ.gov.campusfaso.accreditations_service.dao.entity.Notification;
import univ.gov.campusfaso.accreditations_service.dao.entity.Statut;
import univ.gov.campusfaso.accreditations_service.dao.entity.enums.EStatut;
import univ.gov.campusfaso.accreditations_service.dao.repository.DemandeAccreditationRepository;
import univ.gov.campusfaso.accreditations_service.dao.repository.NotificationRepository;
import univ.gov.campusfaso.accreditations_service.dto.NotificationDTO;
import univ.gov.campusfaso.accreditations_service.exception.ResourceNotFoundException;
import univ.gov.campusfaso.accreditations_service.service.NotificationService;
import univ.gov.campusfaso.accreditations_service.utils.DateFormatter;
import univ.gov.campusfaso.accreditations_service.exception.DtoNullException;
import univ.gov.campusfaso.accreditations_service.utils.ErrorMessages;

import java.time.Instant;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class NotificationServiceImpl implements NotificationService {
	
	private final NotificationRepository notificationRepository;
	private final DemandeAccreditationRepository demandeAccreditationRepository;
	private final DateFormatter dateFormatter;
	private final Mapper mapper;
	
	@Override
	public List<NotificationDTO> findAll() {
		return notificationRepository.findAll()
					   .stream()
					   .map(this::mapToDTO)
					   .collect(Collectors.toList());
	}
	
	@Override
	public NotificationDTO findById(Long id) {
		Notification notification = notificationRepository.findById(id)
											.orElseThrow(() -> new ResourceNotFoundException(ErrorMessages.getResourceNotFoundMessage("Notification ", id)));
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
			throw new ResourceNotFoundException(ErrorMessages.getResourceNotFoundMessage("Notification ", id));
		}
		Notification notification = mapper.map(updateNotificationDTO, Notification.class);
		return mapToDTO(notificationRepository.save(notification));
		
	}
	
	@Override
	public void delete(Long id) {
		Notification notification = notificationRepository.findById(id)
											.orElseThrow(() -> new ResourceNotFoundException(ErrorMessages.getResourceNotFoundMessage("Notification ", id)));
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
