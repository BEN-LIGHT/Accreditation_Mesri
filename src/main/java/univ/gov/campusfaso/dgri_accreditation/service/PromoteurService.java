package univ.gov.campusfaso.dgri_accreditation.service;


import univ.gov.campusfaso.dgri_accreditation.dto.PromoteurDTO;

import java.util.List;

public interface PromoteurService {
    List<PromoteurDTO> findAll();
    PromoteurDTO findById(Long id);
    PromoteurDTO create(PromoteurDTO promoteurDTO);
    PromoteurDTO update(Long id, PromoteurDTO updatePromoteurDTO);
    void delete(Long id);
}
