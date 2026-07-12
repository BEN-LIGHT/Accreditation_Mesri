package univ.gov.campusfaso.dgri_accreditation.service;

import univ.gov.campusfaso.dgri_accreditation.dto.TypeNotificationDTO;

import java.util.List;

public interface TypeNotificationService {
    List<TypeNotificationDTO> findAll();
    TypeNotificationDTO findById(Long id);
    TypeNotificationDTO create(TypeNotificationDTO typeNotificationDTO);
    TypeNotificationDTO update(Long id, TypeNotificationDTO typeNotificationDTO);
    void delete(Long id);
}
