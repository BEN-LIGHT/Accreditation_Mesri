package univ.gov.campusfaso.accreditations_service.service;

import java.util.List;

import univ.gov.campusfaso.accreditations_service.dto.NotificationDTO;

public interface NotificationService {
    List<NotificationDTO> findAll();
    NotificationDTO findById(Long id);
    NotificationDTO create(NotificationDTO notificationDTO);
    NotificationDTO update(Long id, NotificationDTO notificationDTO);
    void delete(Long id);
}
