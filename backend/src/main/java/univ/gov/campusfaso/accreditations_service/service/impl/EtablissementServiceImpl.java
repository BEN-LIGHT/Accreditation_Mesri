package univ.gov.campusfaso.accreditations_service.service.impl;

import com.github.dozermapper.core.Mapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import univ.gov.campusfaso.accreditations_service.dao.entity.Etablissement;
import univ.gov.campusfaso.accreditations_service.dao.entity.Statut;
import univ.gov.campusfaso.accreditations_service.dao.entity.enums.EStatut;
import univ.gov.campusfaso.accreditations_service.dao.repository.EtablissementRepository;
import univ.gov.campusfaso.accreditations_service.dao.repository.PromoteurRepository;
import univ.gov.campusfaso.accreditations_service.dao.repository.TypeEtablissementRepository;
import univ.gov.campusfaso.accreditations_service.dao.repository.TypeRechercheRepository;
import univ.gov.campusfaso.accreditations_service.dto.EtablissementDTO;
import univ.gov.campusfaso.accreditations_service.exception.ResourceNotFoundException;
import univ.gov.campusfaso.accreditations_service.service.EtablissementService;
import univ.gov.campusfaso.accreditations_service.utils.DateFormatter;
import univ.gov.campusfaso.accreditations_service.exception.DtoNullException;
import univ.gov.campusfaso.accreditations_service.utils.ErrorMessages;

import java.time.Instant;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class EtablissementServiceImpl implements EtablissementService {
	
	private final EtablissementRepository etablissementRepository;
	private final PromoteurRepository promoteurRepository;
	private final TypeRechercheRepository typeRechercheRepository;
	private final TypeEtablissementRepository typeEtablissementRepository;
	private final DateFormatter dateFormatter;
	private final Mapper mapper;
	
	@Override
	public List<EtablissementDTO> findAll() {
		return etablissementRepository.findAll()
					   .stream()
					   .map(this::mapToDTO)
					   .collect(Collectors.toList());
		
	}
	
	@Override
	public EtablissementDTO findById(Long id) {
		Etablissement etablissement = etablissementRepository.findById(id)
											  .orElseThrow(() -> new ResourceNotFoundException(ErrorMessages.getResourceNotFoundMessage("Etablissement ", id)));
		return mapToDTO(etablissement);
		
	}
	
	@Override
	public EtablissementDTO create(EtablissementDTO createEtablissementDTO) {
		if (createEtablissementDTO == null) {
			throw new DtoNullException(ErrorMessages.getDtoNullMessage());
		}
		if (createEtablissementDTO.getIdEtablissement() != null) {
			throw new IllegalArgumentException("Pas de id requis");
		}
		Long idPromoteur = createEtablissementDTO.getPromoteur().getIdPromoteur();
		Long idTypeRecherche = createEtablissementDTO.getTypeRecherche().getIdTypeRecherche();
		Long idTypeEtablissement = createEtablissementDTO.getTypeEtablissement().getIdTypeEtablissement();
		
		typeEtablissementRepository.findById(idTypeEtablissement)
				.orElseThrow(() -> new ResourceNotFoundException(ErrorMessages.getResourceNotFoundMessage("Type etablissement ", idTypeEtablissement)));
		typeRechercheRepository.findById(idTypeRecherche)
				.orElseThrow(() -> new ResourceNotFoundException(ErrorMessages.getResourceNotFoundMessage("TypeRecherche ", idTypeEtablissement)));
		promoteurRepository.findById(idPromoteur)
				.orElseThrow(() -> new ResourceNotFoundException(ErrorMessages.getResourceNotFoundMessage("Promoteur ", idPromoteur)));
		
		Etablissement etablissement = mapper.map(createEtablissementDTO, Etablissement.class);
		// Dozer ne peut pas fiablement transmettre un Boolean DTO null vers
		// un boolean primitif d'entité : on redérive la valeur nous-mêmes
		// pour que "non fourni" retombe sur le défaut métier (actif).
		etablissement.setEstActif(createEtablissementDTO.getEstActif() == null || createEtablissementDTO.getEstActif());
		etablissement = etablissementRepository.save(etablissement);
		return mapToDTO(etablissement);

	}

	@Override
	public EtablissementDTO update(Long id, EtablissementDTO updateEtablissementDTO) {
		Etablissement existant = etablissementRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException(ErrorMessages.getResourceNotFoundMessage("Etablissement ", id)));
		if (!updateEtablissementDTO.getIdEtablissement().equals(id)) {
			throw new ResourceNotFoundException(ErrorMessages.getResourceNotFoundMessage("Etablissement ", id));
		}

		Etablissement etablissement = mapper.map(updateEtablissementDTO, Etablissement.class);
		// Un appelant qui ne précise pas estActif ne doit pas désactiver
		// silencieusement l'établissement : on conserve la valeur courante.
		etablissement.setEstActif(updateEtablissementDTO.getEstActif() == null
				? existant.isEstActif() : updateEtablissementDTO.getEstActif());
		etablissement = etablissementRepository.save(etablissement);
		return mapToDTO(etablissement);

	}
	
	@Override
	public void delete(Long id) {
		Etablissement etablissement = etablissementRepository.findById(id)
											  .orElseThrow(() -> new ResourceNotFoundException(ErrorMessages.getResourceNotFoundMessage("Etablissement ", id)));
		etablissement.setStatut(new Statut(EStatut.INACTIF));
		etablissement.setLastModifiedDate(Instant.now());
		etablissementRepository.save(etablissement);
	}
	
	private EtablissementDTO mapToDTO(Etablissement etablissement) {
		EtablissementDTO dto = new EtablissementDTO();
		if (etablissement != null) {
			dto = mapper.map(etablissement, EtablissementDTO.class);
			String dateCreation = dateFormatter.getLocalDateString(dto.getDateCreation());
			dto.setDateCreationString(dateCreation);
		}
		return dto;
	}
}
