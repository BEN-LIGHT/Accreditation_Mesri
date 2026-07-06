package univ.gov.campusfaso.accreditations_service.service;

import univ.gov.campusfaso.accreditations_service.dto.EquipeDTO;

import java.util.List;

public interface EquipeService {
    List<EquipeDTO> findAll();
    List<EquipeDTO> findByPromoteur(Long idPromoteur);
    EquipeDTO findById(Long id);
    EquipeDTO create(EquipeDTO createEquipeDTO);
    EquipeDTO update(Long id, EquipeDTO updateEquipeDTO);
    void delete(Long id);
}
