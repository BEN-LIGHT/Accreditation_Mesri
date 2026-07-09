package univ.gov.campusfaso.accreditations_service.service;

import univ.gov.campusfaso.accreditations_service.dto.TypeDemandeDTO;

import java.util.List;

public interface TypeDemandeService {
    List<TypeDemandeDTO> findAll();
    TypeDemandeDTO findById(Long id);
    TypeDemandeDTO create(TypeDemandeDTO TypeDemandeDTO);
    TypeDemandeDTO update(Long id, TypeDemandeDTO updateTypeDemandeDTO);
    void delete(Long id);
}
