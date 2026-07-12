package univ.gov.campusfaso.dgri_accreditation.service;

import univ.gov.campusfaso.dgri_accreditation.dto.AnneeDTO;

import java.util.List;

public interface AnneeService {
    List<AnneeDTO> findAll();
    AnneeDTO findById(Long id);
    AnneeDTO create(AnneeDTO anneeDTO);
    AnneeDTO update(Long id, AnneeDTO updateAnneeDTO);
    void delete(Long id);
}
