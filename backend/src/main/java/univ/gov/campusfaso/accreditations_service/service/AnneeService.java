package univ.gov.campusfaso.accreditations_service.service;

import univ.gov.campusfaso.accreditations_service.dto.AnneeDTO;

import java.util.List;

public interface AnneeService {
    List<AnneeDTO> findAll();
    AnneeDTO findById(Long id);
    AnneeDTO create(AnneeDTO anneeDTO);
    AnneeDTO update(Long id, AnneeDTO updateAnneeDTO);
    void delete(Long id);
}
