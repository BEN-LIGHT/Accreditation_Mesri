package univ.gov.campusfaso.accreditations_service.service.impl;

import com.github.dozermapper.core.Mapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import univ.gov.campusfaso.accreditations_service.dao.entity.Statut;
import univ.gov.campusfaso.accreditations_service.dao.entity.TypeNotification;
import univ.gov.campusfaso.accreditations_service.dao.entity.enums.EStatut;
import univ.gov.campusfaso.accreditations_service.dao.repository.TypeNotificationRepository;
import univ.gov.campusfaso.accreditations_service.dto.TypeNotificationDTO;
import univ.gov.campusfaso.accreditations_service.exception.ResourceNotFoundException;
import univ.gov.campusfaso.accreditations_service.service.TypeNotificationService;
import univ.gov.campusfaso.accreditations_service.exception.DtoNullException;
import univ.gov.campusfaso.accreditations_service.utils.ErrorMessages;

import java.time.Instant;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TypeNotificationServiceImpl implements TypeNotificationService {
	
	private final TypeNotificationRepository typeNotificationRepository;
	private final Mapper mapper;
	
	@Override
	public List<TypeNotificationDTO> findAll() {
		return typeNotificationRepository.findAll()
					   .stream()
					   .map(this::mapToDTO)
					   .collect(Collectors.toList());
	}
	
	@Override
	public TypeNotificationDTO findById(Long id) {
		TypeNotification typeNotification = typeNotificationRepository.findById(id)
													.orElseThrow(() -> new ResourceNotFoundException(ErrorMessages.getResourceNotFoundMessage("type notification", id)));
		return mapToDTO(typeNotification);
	}
	
	@Override
	public TypeNotificationDTO create(TypeNotificationDTO typeNotificationDTO) {
		if (typeNotificationDTO == null) {
			throw new DtoNullException(ErrorMessages.getDtoNullMessage());
		}
		if (typeNotificationDTO.getIdTypeNotification() != null) {
			throw new IllegalArgumentException("Pas de id requis");
		}
		TypeNotification typeNotification = mapper.map(typeNotificationDTO, TypeNotification.class);
		return mapToDTO(typeNotificationRepository.save(typeNotification));
	}
	
	@Override
	public TypeNotificationDTO update(Long id, TypeNotificationDTO updateTypeNotificationDTO) {
		if (!typeNotificationRepository.existsById(id) || !updateTypeNotificationDTO.getIdTypeNotification().equals(id)) {
			throw new ResourceNotFoundException(ErrorMessages.getResourceNotFoundMessage("type notification", id));
		}
		TypeNotification typeNotification = mapper.map(updateTypeNotificationDTO, TypeNotification.class);
		return mapToDTO(typeNotification);
	}
	
	@Override
	public void delete(Long id) {
		TypeNotification typeNotification = typeNotificationRepository.findById(id)
													.orElseThrow(() -> new ResourceNotFoundException(ErrorMessages.getResourceNotFoundMessage("type notification", id)));
		typeNotification.setStatut(new Statut(EStatut.INACTIF));
		typeNotification.setLastModifiedDate(Instant.now());
		typeNotificationRepository.save(typeNotification);
	}
	
	private TypeNotificationDTO mapToDTO(TypeNotification typeNotification) {
		TypeNotificationDTO dto = new TypeNotificationDTO();
		if (typeNotification != null) {
			dto = mapper.map(typeNotification, TypeNotificationDTO.class);
		}
		return dto;
	}
}
