package univ.gov.campusfaso.accreditations_service.service;

import univ.gov.campusfaso.accreditations_service.dto.TypeNotificationDTO;

import java.util.List;

public interface TypeNotificationService {
    List<TypeNotificationDTO> findAll();
    TypeNotificationDTO findById(Long id);
    TypeNotificationDTO create(TypeNotificationDTO typeNotificationDTO);
    TypeNotificationDTO update(Long id, TypeNotificationDTO typeNotificationDTO);
    void delete(Long id);
}
