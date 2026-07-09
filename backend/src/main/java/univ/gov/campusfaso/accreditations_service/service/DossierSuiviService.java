package univ.gov.campusfaso.accreditations_service.service;

import univ.gov.campusfaso.accreditations_service.dto.DossierSuiviDTO;

import java.util.List;

public interface DossierSuiviService {
    List<DossierSuiviDTO> findAll();
    DossierSuiviDTO findById(Long id);
    DossierSuiviDTO create(DossierSuiviDTO DossierSuiviDTO);
    DossierSuiviDTO update(Long id, DossierSuiviDTO updateDossierSuiviDTO);
    void delete(Long id);
}
