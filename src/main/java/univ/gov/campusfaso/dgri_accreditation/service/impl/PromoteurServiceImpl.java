package univ.gov.campusfaso.dgri_accreditation.service.impl;

import com.github.dozermapper.core.Mapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import univ.gov.campusfaso.dgri_accreditation.entities.Promoteur;
import univ.gov.campusfaso.dgri_accreditation.entities.Statut;
import univ.gov.campusfaso.dgri_accreditation.enums.EStatut;
import univ.gov.campusfaso.dgri_accreditation.repositories.PromoteurRepository;
import univ.gov.campusfaso.dgri_accreditation.dto.PromoteurDTO;
import univ.gov.campusfaso.dgri_accreditation.exceptions.ResourceNotFoundException;
import univ.gov.campusfaso.dgri_accreditation.service.PromoteurService;
import univ.gov.campusfaso.dgri_accreditation.exceptions.DtoNullException;
import univ.gov.campusfaso.dgri_accreditation.utils.ErrorMessages;

import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PromoteurServiceImpl implements PromoteurService {
	private static final String ENTITE_PROMOTEUR = "Promoteur";

	private final PromoteurRepository promoteurRepository;
	private final Mapper mapper;
	
	@Override
	public List<PromoteurDTO> findAll() {
		return promoteurRepository.findAll()
					   .stream()
					   .map(this::mapToDTO)
					   .toList();
		
	}
	
	@Override
	public PromoteurDTO findById(Long id) {
		Promoteur promoteur = promoteurRepository.findById(id)
									  .orElseThrow(() -> new ResourceNotFoundException(ErrorMessages.getResourceNotFoundMessage(ENTITE_PROMOTEUR, id)));
		return mapToDTO(promoteur);
	}
	
	@Override
	public PromoteurDTO create(PromoteurDTO createPromoteurDTO) {
		if (createPromoteurDTO == null) {
			throw new DtoNullException(ErrorMessages.getDtoNullMessage());
		}
		if (createPromoteurDTO.getIdPromoteur() != null) {
			throw new IllegalArgumentException("Pas de id requis");
		}
		Promoteur promoteur = mapper.map(createPromoteurDTO, Promoteur.class);
		promoteur = promoteurRepository.save(promoteur);
		return mapToDTO(promoteur);
		
	}
	
	@Override
	public PromoteurDTO update(Long id, PromoteurDTO updatePromoteurDTO) {
		if (!promoteurRepository.existsById(id) || !updatePromoteurDTO.getIdPromoteur().equals(id)) {
			throw new ResourceNotFoundException(ErrorMessages.getResourceNotFoundMessage(ENTITE_PROMOTEUR, id));
		}
		Promoteur promoteur = mapper.map(updatePromoteurDTO, Promoteur.class);
		promoteur.setLastModifiedDate(Instant.now());
		promoteur = promoteurRepository.save(promoteur);
		return mapToDTO(promoteur);
	}
	
	@Override
	public void delete(Long id) {
		Promoteur promoteur = promoteurRepository.findById(id)
									  .orElseThrow(() -> new ResourceNotFoundException(ErrorMessages.getResourceNotFoundMessage(ENTITE_PROMOTEUR, id)));
		promoteur.setStatut(new Statut(EStatut.INACTIF));
		promoteur.setLastModifiedDate(Instant.now());
		promoteurRepository.save(promoteur);
	}
	
	private PromoteurDTO mapToDTO(Promoteur promoteur) {
		PromoteurDTO dto = new PromoteurDTO();
		if (promoteur != null) {
			dto = mapper.map(promoteur, PromoteurDTO.class);
		}
		return dto;
	}
}
