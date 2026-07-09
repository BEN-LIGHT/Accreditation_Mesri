package univ.gov.campusfaso.accreditations_service.service;

import univ.gov.campusfaso.accreditations_service.dto.TypeEtablissementDTO;
import univ.gov.campusfaso.accreditations_service.dto.TypeRechercheDTO;

import java.util.List;

public interface TypeEtablissementService {
    List<TypeEtablissementDTO> findAll();
    TypeEtablissementDTO findById(Long id);
    TypeEtablissementDTO create(TypeEtablissementDTO typeEtablissementDTO);
    TypeEtablissementDTO update(Long id, TypeEtablissementDTO typeEtablissementDTO);
    void delete(Long id);
}
