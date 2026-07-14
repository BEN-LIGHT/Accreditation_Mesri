package univ.gov.campusfaso.dgri_accreditation.service.impl;

import com.github.dozermapper.core.Mapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import univ.gov.campusfaso.dgri_accreditation.entities.DossierSuivi;
import univ.gov.campusfaso.dgri_accreditation.entities.Statut;
import univ.gov.campusfaso.dgri_accreditation.enums.EStatut;
import univ.gov.campusfaso.dgri_accreditation.repositories.AnneeRepository;
import univ.gov.campusfaso.dgri_accreditation.repositories.DossierSuiviRepository;
import univ.gov.campusfaso.dgri_accreditation.repositories.EtablissementRepository;
import univ.gov.campusfaso.dgri_accreditation.dto.DossierSuiviDTO;
import univ.gov.campusfaso.dgri_accreditation.exceptions.ResourceNotFoundException;
import univ.gov.campusfaso.dgri_accreditation.service.DossierSuiviService;
import univ.gov.campusfaso.dgri_accreditation.exceptions.DtoNullException;
import univ.gov.campusfaso.dgri_accreditation.utils.ErrorMessages;

import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
public class DossierSuiviServiceImpl implements DossierSuiviService {
	private static final String ENTITE_DOSSIER_SUIVI = "Dossier suivi ";

	private final DossierSuiviRepository dossierSuiviRepository;
	private final EtablissementRepository etablissementRepository;
	private final AnneeRepository anneeRepository;
	private final Mapper mapper;
	
	@Override
	public List<DossierSuiviDTO> findAll() {
		
		return dossierSuiviRepository.findAll()
					   .stream()
					   .map(this::mapToDTO)
					   .toList();
	}
	
	@Override
	public DossierSuiviDTO findById(Long id) {
		DossierSuivi dossierSuivi = dossierSuiviRepository.findById(id)
											.orElseThrow(() -> new ResourceNotFoundException(ErrorMessages.getResourceNotFoundMessage(ENTITE_DOSSIER_SUIVI, id)));
		return mapToDTO(dossierSuivi);
	}
	
	@Override
	public DossierSuiviDTO create(DossierSuiviDTO createDossierSuiviDTO) {
		if (createDossierSuiviDTO == null) {
			throw new DtoNullException(ErrorMessages.getDtoNullMessage());
		}
		if (createDossierSuiviDTO.getIdDossierSuivi() != null) {
			throw new IllegalArgumentException("Pas de id requis");
		}
		// Relations obligatoires : vérifiées explicitement pour renvoyer un 400
		// clair plutôt qu'une NullPointerException (500).
		if (createDossierSuiviDTO.getEtablissement() == null || createDossierSuiviDTO.getEtablissement().getIdEtablissement() == null) {
			throw new IllegalArgumentException("L'établissement (id) est obligatoire pour créer un dossier de suivi");
		}
		if (createDossierSuiviDTO.getAnnee() == null || createDossierSuiviDTO.getAnnee().getIdAnnee() == null) {
			throw new IllegalArgumentException("L'année (id) est obligatoire pour créer un dossier de suivi");
		}
		Long idEtablissement = createDossierSuiviDTO.getEtablissement().getIdEtablissement();
		Long idAnnee = createDossierSuiviDTO.getAnnee().getIdAnnee();
		etablissementRepository.findById(idEtablissement)
				.orElseThrow(() -> new ResourceNotFoundException(ErrorMessages.getResourceNotFoundMessage("Etablissement ", idEtablissement)));
		anneeRepository.findById(idAnnee)
				.orElseThrow(() -> new ResourceNotFoundException(ErrorMessages.getResourceNotFoundMessage("Annee ", idAnnee)));
		
		DossierSuivi dossierSuivi = mapper.map(createDossierSuiviDTO, DossierSuivi.class);
		return mapToDTO(dossierSuiviRepository.save(dossierSuivi));
	}
	
	@Override
	public DossierSuiviDTO update(Long id, DossierSuiviDTO updateDossierSuiviDTO) {
		if (!dossierSuiviRepository.existsById(id) || !updateDossierSuiviDTO.getIdDossierSuivi().equals(id)) {
			throw new ResourceNotFoundException(ErrorMessages.getResourceNotFoundMessage(ENTITE_DOSSIER_SUIVI, id));
		}
		DossierSuivi dossierSuivi = mapper.map(updateDossierSuiviDTO, DossierSuivi.class);
		dossierSuivi = dossierSuiviRepository.save(dossierSuivi);
		return mapToDTO(dossierSuivi);
	}
	
	@Override
	public void delete(Long id) {
		DossierSuivi dossierSuivi = dossierSuiviRepository.findById(id)
											.orElseThrow(() -> new ResourceNotFoundException(ErrorMessages.getResourceNotFoundMessage(ENTITE_DOSSIER_SUIVI, id)));
		dossierSuivi.setStatut(new Statut(EStatut.INACTIF));
		dossierSuivi.setLastModifiedDate(Instant.now());
		dossierSuiviRepository.save(dossierSuivi);
		
	}
	
	private DossierSuiviDTO mapToDTO(DossierSuivi dossierSuivi) {
		DossierSuiviDTO dto = new DossierSuiviDTO();
		if (dossierSuivi != null) {
			dto = mapper.map(dossierSuivi, DossierSuiviDTO.class);
		}
		return dto;
	}
}
