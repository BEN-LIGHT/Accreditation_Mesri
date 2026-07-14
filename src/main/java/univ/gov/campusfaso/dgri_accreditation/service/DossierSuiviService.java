package univ.gov.campusfaso.dgri_accreditation.service;

import univ.gov.campusfaso.dgri_accreditation.dto.DossierSuiviDTO;

import java.util.List;

public interface DossierSuiviService {
    List<DossierSuiviDTO> findAll();
    DossierSuiviDTO findById(Long id);
    DossierSuiviDTO create(DossierSuiviDTO dossierSuiviDTO);
    DossierSuiviDTO update(Long id, DossierSuiviDTO updateDossierSuiviDTO);
    void delete(Long id);
}
