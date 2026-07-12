package univ.gov.campusfaso.dgri_accreditation.service;

import univ.gov.campusfaso.dgri_accreditation.dto.TypeEquipeDTO;

import java.util.List;

public interface TypeEquipeService {
    List<TypeEquipeDTO> findAll();
    List<TypeEquipeDTO> findByTypeEtablissement(Long idTypeEtablissement);
    TypeEquipeDTO findById(Long id);
    TypeEquipeDTO create(TypeEquipeDTO createTypeEquipeDTO);
    TypeEquipeDTO update(Long id, TypeEquipeDTO updateTypeEquipeDTO);
    void delete(Long id);
}
