package univ.gov.campusfaso.dgri_accreditation.service;

import univ.gov.campusfaso.dgri_accreditation.dto.TypeEtablissementDTO;

import java.util.List;

public interface TypeEtablissementService {
    List<TypeEtablissementDTO> findAll();
    TypeEtablissementDTO findById(Long id);
    TypeEtablissementDTO create(TypeEtablissementDTO typeEtablissementDTO);
    TypeEtablissementDTO update(Long id, TypeEtablissementDTO typeEtablissementDTO);
    void delete(Long id);
}
