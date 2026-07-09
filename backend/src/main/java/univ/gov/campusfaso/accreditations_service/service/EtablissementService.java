package univ.gov.campusfaso.accreditations_service.service;

import univ.gov.campusfaso.accreditations_service.dto.EtablissementDTO;

import java.util.List;

public interface EtablissementService {
    List<EtablissementDTO> findAll();
    EtablissementDTO findById(Long id);
    EtablissementDTO create(EtablissementDTO EtablissementDTO);
    EtablissementDTO update(Long id, EtablissementDTO updateEtablissementDTO);
    void delete(Long id);
}
