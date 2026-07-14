package univ.gov.campusfaso.dgri_accreditation.service.impl;

import com.github.dozermapper.core.Mapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import univ.gov.campusfaso.dgri_accreditation.entities.Etablissement;
import univ.gov.campusfaso.dgri_accreditation.entities.Statut;
import univ.gov.campusfaso.dgri_accreditation.enums.EStatut;
import univ.gov.campusfaso.dgri_accreditation.repositories.EtablissementRepository;
import univ.gov.campusfaso.dgri_accreditation.repositories.PromoteurRepository;
import univ.gov.campusfaso.dgri_accreditation.repositories.TypeEtablissementRepository;
import univ.gov.campusfaso.dgri_accreditation.repositories.TypeRechercheRepository;
import univ.gov.campusfaso.dgri_accreditation.dto.EtablissementDTO;
import univ.gov.campusfaso.dgri_accreditation.exceptions.ResourceNotFoundException;
import univ.gov.campusfaso.dgri_accreditation.service.EtablissementService;
import univ.gov.campusfaso.dgri_accreditation.utils.DateFormatter;
import univ.gov.campusfaso.dgri_accreditation.exceptions.DtoNullException;
import univ.gov.campusfaso.dgri_accreditation.utils.ErrorMessages;

import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
public class EtablissementServiceImpl implements EtablissementService {

	private static final String ENTITE_ETABLISSEMENT = "Etablissement ";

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
					   .toList();
		
	}
	
	@Override
	public EtablissementDTO findById(Long id) {
		Etablissement etablissement = etablissementRepository.findById(id)
											  .orElseThrow(() -> new ResourceNotFoundException(ErrorMessages.getResourceNotFoundMessage(ENTITE_ETABLISSEMENT, id)));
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
		// Relations obligatoires côté entité (@ManyToOne(optional = false)) :
		// vérifiées explicitement ici pour renvoyer un 400 clair plutôt qu'une
		// NullPointerException (500) quand le client omet promoteur/type.
		if (createEtablissementDTO.getPromoteur() == null || createEtablissementDTO.getPromoteur().getIdPromoteur() == null) {
			throw new IllegalArgumentException("Le promoteur (id) est obligatoire pour créer un établissement");
		}
		if (createEtablissementDTO.getTypeEtablissement() == null || createEtablissementDTO.getTypeEtablissement().getIdTypeEtablissement() == null) {
			throw new IllegalArgumentException("Le type d'établissement (id) est obligatoire pour créer un établissement");
		}
		if (createEtablissementDTO.getTypeRecherche() == null || createEtablissementDTO.getTypeRecherche().getIdTypeRecherche() == null) {
			throw new IllegalArgumentException("Le type de recherche (id) est obligatoire pour créer un établissement");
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
				.orElseThrow(() -> new ResourceNotFoundException(ErrorMessages.getResourceNotFoundMessage(ENTITE_ETABLISSEMENT, id)));
		if (!updateEtablissementDTO.getIdEtablissement().equals(id)) {
			throw new ResourceNotFoundException(ErrorMessages.getResourceNotFoundMessage(ENTITE_ETABLISSEMENT, id));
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
											  .orElseThrow(() -> new ResourceNotFoundException(ErrorMessages.getResourceNotFoundMessage(ENTITE_ETABLISSEMENT, id)));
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
