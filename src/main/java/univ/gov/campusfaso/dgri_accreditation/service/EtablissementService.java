package univ.gov.campusfaso.dgri_accreditation.service;

import univ.gov.campusfaso.dgri_accreditation.dto.EtablissementDTO;

import java.util.List;

public interface EtablissementService {
    List<EtablissementDTO> findAll();
    EtablissementDTO findById(Long id);
    EtablissementDTO create(EtablissementDTO etablissementDTO);
    EtablissementDTO update(Long id, EtablissementDTO updateEtablissementDTO);
    void delete(Long id);
}
