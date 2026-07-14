package univ.gov.campusfaso.dgri_accreditation.service.impl;

import com.github.dozermapper.core.Mapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import univ.gov.campusfaso.dgri_accreditation.entities.SessionAccreditation;
import univ.gov.campusfaso.dgri_accreditation.entities.Statut;
import univ.gov.campusfaso.dgri_accreditation.enums.EEtatSession;
import univ.gov.campusfaso.dgri_accreditation.enums.EStatut;
import univ.gov.campusfaso.dgri_accreditation.repositories.AnneeRepository;
import univ.gov.campusfaso.dgri_accreditation.repositories.SessionAccreditationRepository;
import univ.gov.campusfaso.dgri_accreditation.repositories.TypeDemandeRepository;
import univ.gov.campusfaso.dgri_accreditation.dto.SessionAccreditationDTO;
import univ.gov.campusfaso.dgri_accreditation.dto.TypeDemandeDTO;
import univ.gov.campusfaso.dgri_accreditation.exceptions.ResourceNotFoundException;
import univ.gov.campusfaso.dgri_accreditation.exceptions.SessionIndisponibleException;
import univ.gov.campusfaso.dgri_accreditation.service.SessionAccreditationService;
import univ.gov.campusfaso.dgri_accreditation.utils.DateFormatter;
import univ.gov.campusfaso.dgri_accreditation.exceptions.DtoNullException;
import univ.gov.campusfaso.dgri_accreditation.utils.ErrorMessages;

import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class SessionAccreditationServiceImpl implements SessionAccreditationService {
	private static final String ENTITE_SESSION = "Session";

	private final SessionAccreditationRepository sessionAccreditationRepository;
	private final AnneeRepository anneeRepository;
	private final TypeDemandeRepository typeDemandeRepository;
	private final Mapper mapper;
	private final DateFormatter dateFormatter;
	
	@Override
	public List<SessionAccreditationDTO> findAll() {
		return sessionAccreditationRepository.findAll()
					   .stream()
					   .map(this::mapToDTO)
					   .toList();
	}
	
	@Override
	public SessionAccreditationDTO findById(Long id) {
		SessionAccreditation sessionAccreditation = sessionAccreditationRepository.findById(id)
															.orElseThrow(() -> new ResourceNotFoundException(ErrorMessages.getResourceNotFoundMessage(ENTITE_SESSION, id)));
		return mapToDTO(sessionAccreditation);
	}
	
	@Override
	public SessionAccreditationDTO create(SessionAccreditationDTO createSessionDTO) {
		if (createSessionDTO == null) {
			throw new DtoNullException(ErrorMessages.getDtoNullMessage());
		}
		
		if (createSessionDTO.getIdSession() != null) {
			throw new IllegalArgumentException("Pas de id requis");
		}
		// Relation obligatoire : vérifiée explicitement pour renvoyer un 400
		// clair plutôt qu'une NullPointerException (500).
		if (createSessionDTO.getAnnee() == null || createSessionDTO.getAnnee().getIdAnnee() == null) {
			throw new IllegalArgumentException("L'année (id) est obligatoire pour créer une session");
		}
		Long idAnnee = createSessionDTO.getAnnee().getIdAnnee();

		anneeRepository.findById(idAnnee)
				.orElseThrow(() -> new ResourceNotFoundException(ErrorMessages.getResourceNotFoundMessage("Année", idAnnee)));
		validerTypesDemande(createSessionDTO);
		SessionAccreditation sessionAccreditation = mapper.map(createSessionDTO, SessionAccreditation.class);
		// Par défaut une session nouvellement créée accepte les dépôts, sauf
		// si l'appelant précise explicitement un autre état.
		if (sessionAccreditation.getEtatSession() == null) {
			sessionAccreditation.setEtatSession(EEtatSession.OUVERT);
		}
		sessionAccreditation = sessionAccreditationRepository.save(sessionAccreditation);

		return mapToDTO(sessionAccreditation);
	}

	@Override
	public SessionAccreditationDTO update(Long id, SessionAccreditationDTO updateSessionDTO) {

		SessionAccreditation existante = sessionAccreditationRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException(ErrorMessages.getResourceNotFoundMessage(ENTITE_SESSION, id)));
		if (!updateSessionDTO.getIdSession().equals(id)) {
			throw new ResourceNotFoundException(ErrorMessages.getResourceNotFoundMessage(ENTITE_SESSION, id));
		}
		if (updateSessionDTO.getAnnee() == null || updateSessionDTO.getAnnee().getIdAnnee() == null) {
			throw new IllegalArgumentException("L'année (id) est obligatoire pour modifier une session");
		}
		Long idAnnee = updateSessionDTO.getAnnee().getIdAnnee();
		anneeRepository.findById(idAnnee)
				.orElseThrow(() -> new ResourceNotFoundException(ErrorMessages.getResourceNotFoundMessage("Année", id)));
		validerTypesDemande(updateSessionDTO);

		SessionAccreditation sessionAccreditation = mapper.map(updateSessionDTO, SessionAccreditation.class);
		// Un appelant qui ne connaît pas encore la notion d'état (anciens
		// clients de l'API) ne doit pas remettre la session à un état null :
		// on conserve l'état courant si l'appelant ne le précise pas.
		if (sessionAccreditation.getEtatSession() == null) {
			sessionAccreditation.setEtatSession(existante.getEtatSession());
		}
		// Un appelant qui ne renvoie pas la liste (ex. toggle ouvrir/fermer
		// depuis PageAdmin) ne doit pas effacer les types de demande déjà
		// couverts par la session.
		if (updateSessionDTO.getTypesDemandeCouverts() == null) {
			sessionAccreditation.setTypesDemandeCouverts(existante.getTypesDemandeCouverts());
		}
		sessionAccreditation = sessionAccreditationRepository.save(sessionAccreditation);
		return mapToDTO(sessionAccreditation);
	}
	
	@Override
	public void delete(Long id) {
		SessionAccreditation sessionAccreditation = sessionAccreditationRepository.findById(id)
															.orElseThrow(() -> new ResourceNotFoundException(ErrorMessages.getResourceNotFoundMessage(ENTITE_SESSION, id)));
		sessionAccreditation.setStatut(new Statut(EStatut.INACTIF));
		sessionAccreditation.setLastModifiedDate(Instant.now());
		sessionAccreditationRepository.save(sessionAccreditation);
	}
	
	public SessionAccreditationDTO getLatestSession() {
		SessionAccreditation sessionAccreditation = sessionAccreditationRepository
				.findFirstByEtatSessionAndStatut_LibStatutOrderByIdSessionDesc(EEtatSession.OUVERT, "ACTIF")
				.orElseThrow(() -> new SessionIndisponibleException(
						"Aucune session d'accréditation n'est actuellement ouverte. "
								+ "Un administrateur doit ouvrir une session avant qu'un dossier puisse être déposé."));
		return mapToDTO(sessionAccreditation);
	}
	
	/** Vérifie que tous les types de demande fournis existent (informatif, jamais bloquant pour un dépôt). */
	private void validerTypesDemande(SessionAccreditationDTO dto) {
		if (dto.getTypesDemandeCouverts() == null) {
			return;
		}
		for (TypeDemandeDTO t : dto.getTypesDemandeCouverts()) {
			Long idTypeDemande = t.getIdTypeDemande();
			if (idTypeDemande == null || !typeDemandeRepository.existsById(idTypeDemande)) {
				throw new ResourceNotFoundException(
						ErrorMessages.getResourceNotFoundMessage("TypeDemande", idTypeDemande));
			}
		}
	}

	private SessionAccreditationDTO mapToDTO(SessionAccreditation sessionAccreditation) {
		SessionAccreditationDTO dto = new SessionAccreditationDTO();
		if (sessionAccreditation != null) {
			dto = mapper.map(sessionAccreditation, SessionAccreditationDTO.class);
			String dateFerme = dateFormatter.getLocalDateString(dto.getDateFermeture());
			String dateOuvert = dateFormatter.getLocalDateString(dto.getDateOuverture());
			dto.setDateFermetureString(dateFerme);
			dto.setDateOuvertureString(dateOuvert);
		}
		return dto;
	}
}
