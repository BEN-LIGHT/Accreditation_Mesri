package univ.gov.campusfaso.dgri_accreditation.service;

import univ.gov.campusfaso.dgri_accreditation.dto.TypeRechercheDTO;

import java.util.List;

public interface TypeRechercheService {
    List<TypeRechercheDTO> findAll();
    TypeRechercheDTO findById(Long id);
    TypeRechercheDTO create(TypeRechercheDTO typeRechercheDTO);
    TypeRechercheDTO update(Long id, TypeRechercheDTO typeRechercheDTO);
    void delete(Long id);
}
