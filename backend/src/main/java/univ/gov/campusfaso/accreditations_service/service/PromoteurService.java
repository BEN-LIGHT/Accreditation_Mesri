package univ.gov.campusfaso.accreditations_service.service;


import univ.gov.campusfaso.accreditations_service.dto.PromoteurDTO;

import java.util.List;

public interface PromoteurService {
    List<PromoteurDTO> findAll();
    PromoteurDTO findById(Long id);
    PromoteurDTO create(PromoteurDTO PromoteurDTO);
    PromoteurDTO update(Long id, PromoteurDTO updatePromoteurDTO);
    void delete(Long id);
}
