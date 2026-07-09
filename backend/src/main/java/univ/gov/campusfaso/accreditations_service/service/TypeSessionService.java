package univ.gov.campusfaso.accreditations_service.service;

import univ.gov.campusfaso.accreditations_service.dto.TypeSessionDTO;

import java.util.List;

public interface TypeSessionService {
    List<TypeSessionDTO> findAll();
    TypeSessionDTO findById(Long id);
    TypeSessionDTO create(TypeSessionDTO createTypeSessionDTO);
    TypeSessionDTO update(Long id, TypeSessionDTO updateTypeSessionDTO);
    void delete(Long id);
}
