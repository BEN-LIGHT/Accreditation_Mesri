package univ.gov.campusfaso.dgri_accreditation.service.impl;

import com.github.dozermapper.core.Mapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import univ.gov.campusfaso.dgri_accreditation.entities.ResponsableEtablissement;
import univ.gov.campusfaso.dgri_accreditation.entities.Statut;
import univ.gov.campusfaso.dgri_accreditation.enums.EStatut;
import univ.gov.campusfaso.dgri_accreditation.repositories.EtablissementRepository;
import univ.gov.campusfaso.dgri_accreditation.repositories.ResponsableEtablissementRepository;
import univ.gov.campusfaso.dgri_accreditation.dto.ResponsableEtablissementDTO;
import univ.gov.campusfaso.dgri_accreditation.exceptions.ResourceNotFoundException;
import univ.gov.campusfaso.dgri_accreditation.service.ResponsableEtablissementService;
import univ.gov.campusfaso.dgri_accreditation.utils.DateFormatter;
import univ.gov.campusfaso.dgri_accreditation.exceptions.DtoNullException;
import univ.gov.campusfaso.dgri_accreditation.utils.ErrorMessages;

import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ResponsableEtablissementServiceImpl implements ResponsableEtablissementService {

	private static final String ENTITE_RESPONSABLE_ETABLISSEMENT = "Responsable etablissement";

	private final ResponsableEtablissementRepository responsableEtablissementRepository;
	private final EtablissementRepository etablissementRepository;
	private final Mapper mapper;
	private final DateFormatter dateFormatter;
	
	@Override
	public List<ResponsableEtablissementDTO> findAll() {
		return responsableEtablissementRepository.findAll()
					   .stream()
					   .map(this::mapToDTO)
					   .toList();
	}
	
	@Override
	public ResponsableEtablissementDTO findById(Long id) {
		ResponsableEtablissement responsableEtablissement = responsableEtablissementRepository.findById(id)
																	.orElseThrow(() -> new ResourceNotFoundException(ErrorMessages.getResourceNotFoundMessage(ENTITE_RESPONSABLE_ETABLISSEMENT, id)));
		return mapToDTO(responsableEtablissement);
	}
	
	@Override
	public ResponsableEtablissementDTO create(ResponsableEtablissementDTO responsableEtablissementDTO) {
		if (responsableEtablissementDTO == null) {
			throw new DtoNullException(ErrorMessages.getDtoNullMessage());
		}
		if (responsableEtablissementDTO.getIdResponsableEtablissement() != null) {
			throw new IllegalArgumentException("Pas de id requis");
		}
		// Relation obligatoire côté entité (@ManyToOne(optional = false)) :
		// vérifiée explicitement pour renvoyer un 400 clair plutôt qu'une NPE.
		if (responsableEtablissementDTO.getEtablissement() == null
				|| responsableEtablissementDTO.getEtablissement().getIdEtablissement() == null) {
			throw new IllegalArgumentException("L'établissement (id) est obligatoire pour créer un responsable");
		}
		Long idEtablissement = responsableEtablissementDTO.getEtablissement().getIdEtablissement();
		etablissementRepository.findById(idEtablissement).
				orElseThrow(() -> new ResourceNotFoundException(ErrorMessages.getResourceNotFoundMessage("Etablissement", idEtablissement)));
		
		ResponsableEtablissement responsableEtablissement = mapper.map(responsableEtablissementDTO, ResponsableEtablissement.class);
		responsableEtablissement = responsableEtablissementRepository.save(responsableEtablissement);
		return mapToDTO(responsableEtablissement);
		
	}
	
	@Override
	public ResponsableEtablissementDTO update(Long id, ResponsableEtablissementDTO resp) {
		if (!responsableEtablissementRepository.existsById(id) || !resp.getIdResponsableEtablissement().equals(id)) {
			throw new ResourceNotFoundException(ErrorMessages.getResourceNotFoundMessage(ENTITE_RESPONSABLE_ETABLISSEMENT, id));
		}
		ResponsableEtablissement responsableEtablissement = mapper.map(resp, ResponsableEtablissement.class);
		responsableEtablissement = responsableEtablissementRepository.save(responsableEtablissement);
		return mapToDTO(responsableEtablissement);
		
	}
	
	@Override
	public void delete(Long id) {
		ResponsableEtablissement resp = responsableEtablissementRepository.findById(id)
												.orElseThrow(() -> new ResourceNotFoundException(ErrorMessages.getResourceNotFoundMessage(ENTITE_RESPONSABLE_ETABLISSEMENT, id)));
		resp.setStatut(new Statut(EStatut.INACTIF));
		resp.setLastModifiedDate(Instant.now());
		responsableEtablissementRepository.save(resp);
	}
	
	private ResponsableEtablissementDTO mapToDTO(ResponsableEtablissement responsableEtablissement) {
		ResponsableEtablissementDTO dto = new ResponsableEtablissementDTO();
		if (responsableEtablissement != null) {
			dto = mapper.map(responsableEtablissement, ResponsableEtablissementDTO.class);
			String date = dateFormatter.getLocalDateString(dto.getDateNomination());
			dto.setDateNominationString(date);
		}
		return dto;
	}
}
