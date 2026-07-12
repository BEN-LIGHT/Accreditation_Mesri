package univ.gov.campusfaso.dgri_accreditation.service;

import univ.gov.campusfaso.dgri_accreditation.dto.ResponsableEtablissementDTO;

import java.util.List;

public interface ResponsableEtablissementService {
    List<ResponsableEtablissementDTO> findAll();
    ResponsableEtablissementDTO findById(Long id);
    ResponsableEtablissementDTO create(ResponsableEtablissementDTO responsableEtablissementDTO);
    ResponsableEtablissementDTO update(Long id, ResponsableEtablissementDTO responsableEtablissementDTO);
    void delete(Long id);
}
