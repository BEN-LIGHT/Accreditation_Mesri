package univ.gov.campusfaso.accreditations_service.service.impl;

import com.github.dozermapper.core.Mapper;
import com.github.dozermapper.core.MappingException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import univ.gov.campusfaso.accreditations_service.dao.entity.*;
import univ.gov.campusfaso.accreditations_service.dao.entity.enums.EStatut;
import univ.gov.campusfaso.accreditations_service.dao.entity.enums.EStatutPaiement;
import univ.gov.campusfaso.accreditations_service.dao.repository.*;
import univ.gov.campusfaso.accreditations_service.dto.*;
import univ.gov.campusfaso.accreditations_service.exception.FileNotSupportedException;
import univ.gov.campusfaso.accreditations_service.exception.ResourceNotFoundException;
import univ.gov.campusfaso.accreditations_service.service.*;
import univ.gov.campusfaso.accreditations_service.utils.DateFormatter;
import univ.gov.campusfaso.accreditations_service.exception.DtoNullException;
import univ.gov.campusfaso.accreditations_service.utils.ErrorMessages;

import javax.servlet.http.HttpServletRequest;
import java.io.IOException;
import java.nio.file.Paths;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class DemandeAccreditationServiceImpl implements DemandeAccreditationService {
    private final DemandeAccreditationRepository demandeAccreditationRepository;
    private final TypeDemandeRepository typeDemandeRepository;
    private final PromoteurRepository promoteurRepository;
    private final EtablissementRepository etablissementRepository;
    private final Mapper mapper;
    private final DateFormatter dateFormatter;
    private final PromoteurService promoteurService;
    private final EtablissementService etablissementService;
    private final DocumentService documentService;
    private final TypeRechercheService typeRechercheService;
    private final TypeDemandeService typeDemandeService;
    private final TypeEtablissementService typeEtablissementService;
    private final SessionAccreditationService sessionAccreditationService;
    private final UserService userService;
    private final PaiementRepository paiementRepository;

    @Value("${file.upload.base-dir:/demandes}")
    private String uploadDir;


    // @Transactional(readOnly = true) sur les méthodes de lecture :
    //   Dozer mapper accède aux relations JPA lazy (promoteur, etablissement,
    //   typeDemande…) PENDANT le mapping. Sans transaction ouverte, la session
    //   Hibernate est déjà fermée → LazyInitializationException → 500.
    //   readOnly = true : optimisation (pas de dirty checking, pas de flush).
    @Override
    @Transactional(readOnly = true)
    public List<DemandeAccreditationDTO> findAll() {
        return demandeAccreditationRepository.findAll().
                stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public DemandeAccreditationDTO findById(Long id) {
        DemandeAccreditation demandeAccreditation = demandeAccreditationRepository.findById(id).
                orElseThrow(() -> new ResourceNotFoundException(ErrorMessages.getResourceNotFoundMessage("Demande ", id)));
        return mapToDTO(demandeAccreditation);
    }

    @Override
    public DemandeAccreditationDTO createSimple(DemandeAccreditationDTO createDemandeAccreditationDTO) {
        if (createDemandeAccreditationDTO == null) {
            throw new DtoNullException(ErrorMessages.getDtoNullMessage());
        }
        Long idTypeDemande = createDemandeAccreditationDTO.getTypeDemande().getIdTypeDemande();
        Long idPromoteur = createDemandeAccreditationDTO.getPromoteur().getIdPromoteur();
        Long idEtablissement = createDemandeAccreditationDTO.getEtablissement().getIdEtablissement();

        typeDemandeRepository.findById(idTypeDemande)
                .orElseThrow(() -> new ResourceNotFoundException(ErrorMessages.getResourceNotFoundMessage("Type demande ", idTypeDemande)));

        promoteurRepository.findById(idPromoteur)
                .orElseThrow(() -> new ResourceNotFoundException(ErrorMessages.getResourceNotFoundMessage("Promoteur ", idPromoteur)));

        etablissementRepository.findById(idEtablissement)
                .orElseThrow(() -> new ResourceNotFoundException(ErrorMessages.getResourceNotFoundMessage("Etablissement ", idEtablissement)));
        DemandeAccreditation demandeAccreditation = mapper.map(createDemandeAccreditationDTO, DemandeAccreditation.class);
        return mapToDTO(demandeAccreditationRepository.save(demandeAccreditation));
    }

    @Override
    public DemandeAccreditationDTO update(Long id, DemandeAccreditationDTO updateDemandeAccreditationDTO) {

        if (!demandeAccreditationRepository.existsById(id) || !updateDemandeAccreditationDTO.getIdDemandeAccreditation().equals(id)) {
            throw new ResourceNotFoundException(ErrorMessages.getResourceNotFoundMessage("Demande ", id));
        }
        DemandeAccreditation demandeAccreditation = mapper.map(updateDemandeAccreditationDTO, DemandeAccreditation.class);
        demandeAccreditation = demandeAccreditationRepository.save(demandeAccreditation);
        return mapToDTO(demandeAccreditation);
    }

    /**
     * @param createDemandeDTO, documentJoints, metadata
     */
    @Override
    @Transactional(rollbackFor = {FileNotSupportedException.class, MappingException.class})
    public String createDemandeAccreditation(CreateDemandeDTO createDemandeDTO, MultipartFile[] documentJoints, Map<String, String> metadata, HttpServletRequest request) throws IOException {
        if (createDemandeDTO == null) {
            throw new DtoNullException(ErrorMessages.getDtoNullMessage());
        }
        TypeDemandeDTO typeDemandeDTO = typeDemandeService.findById(createDemandeDTO.getIdTypeDemandeAccreditation());
        TypeEtablissementDTO typeEtablissementDTO = typeEtablissementService.findById(createDemandeDTO.getIdTypeEtablissement());
        TypeRechercheDTO typeRechercheDTO = typeRechercheService.findById(createDemandeDTO.getIdTypeRecherche());
        List<DocumentDTO> documentDTOs = createDemandeDTO.getDocumentDTOS();

        //Renseignement champs promoteurs
        PromoteurDTO promoteurDTO = mapper.map(createDemandeDTO, PromoteurDTO.class);

        //creation de promoteur
        promoteurDTO = promoteurService.create(promoteurDTO);
        //creation etablissement
        EtablissementDTO etablissementDTO = mapper.map(createDemandeDTO, EtablissementDTO.class);
        etablissementDTO.setTypeEtablissement(typeEtablissementDTO);
        etablissementDTO.setTypeRecherche(typeRechercheDTO);
        etablissementDTO.setPromoteur(promoteurDTO);
        etablissementDTO = etablissementService.create(etablissementDTO);
        //creation pour la demande
        DemandeAccreditationDTO demandeAccreditationDTO = new DemandeAccreditationDTO();
        SessionAccreditationDTO sessionAccreditationDTO = sessionAccreditationService.getLatestSession();
        demandeAccreditationDTO.setLibelleDemande(createDemandeDTO.getLibelleDemande());
        demandeAccreditationDTO.setStatutDemande(createDemandeDTO.getStatutDemande());
        demandeAccreditationDTO.setSessionAccreditation(sessionAccreditationDTO);
        demandeAccreditationDTO.setTypeDemande(typeDemandeDTO);
        demandeAccreditationDTO.setPromoteur(promoteurDTO);
        demandeAccreditationDTO.setEtablissement(etablissementDTO);
        demandeAccreditationDTO = createSimple(demandeAccreditationDTO);
        //set des documents de la demande

        //créatin d'un nouveau user
        UserDTO userDTO = new UserDTO();
        String username = (String) request.getAttribute("username");
        String email = (String) request.getAttribute("email");
        String nom = (String) request.getAttribute("nom");
        String prenom = (String) request.getAttribute("prenom");
        String nomComplet = (String) request.getAttribute("nom complet");

        userDTO.setNom(nom);
        userDTO.setPrenom(prenom);
        userDTO.setUserName(username);
        userDTO.setEmail(email);
        userDTO.setPromoteur(promoteurDTO);
        userDTO = userService.create(userDTO);
        log.debug("Utilisateur promoteur créé (id={})", userDTO.getId());
        String folderPath = String.valueOf(Paths.get(uploadDir,
                String.valueOf(demandeAccreditationDTO.getEtablissement().getNomEtablissement())));
        documentService.saveDocument(demandeAccreditationDTO, documentJoints, metadata, folderPath);
        return "Creation Ok";
    }

    @Override
    public void delete(Long id) {
        DemandeAccreditation demandeAccreditation = demandeAccreditationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(ErrorMessages.getResourceNotFoundMessage("Demande ", id)));
        demandeAccreditation.setStatut(new Statut(EStatut.INACTIF));
        demandeAccreditation.setLastModifiedDate(Instant.now());
        demandeAccreditationRepository.save(demandeAccreditation);
    }

    @Override
    @Transactional(readOnly = true)
    public List<DemandeResumeDTO> findAutresDossiersDuPromoteur(Long id) {
        DemandeAccreditation demande = demandeAccreditationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(ErrorMessages.getResourceNotFoundMessage("Demande ", id)));
        Long idPromoteur = demande.getPromoteur().getIdPromoteur();
        return demandeAccreditationRepository
                .findByPromoteur_IdPromoteurAndIdDemandeAccreditationNot(idPromoteur, id)
                .stream()
                .map(this::toResume)
                .collect(Collectors.toList());
    }

    private DemandeResumeDTO toResume(DemandeAccreditation d) {
        DemandeResumeDTO r = new DemandeResumeDTO();
        r.setIdDemande(d.getIdDemandeAccreditation());
        r.setLibelle(d.getLibelleDemande());
        if (d.getTypeDemande() != null) {
            r.setType(d.getTypeDemande().getLibelleTypeDemande());
        }
        r.setDateDepot(dateFormatter.getInstantDateString(d.getDateSoumission()));
        r.setStatut(d.getStatutDemande());
        if (d.getSessionAccreditation() != null) {
            r.setSession(new SessionResumeDTO(
                    d.getSessionAccreditation().getIdSession(),
                    d.getSessionAccreditation().getLibelleSession()));
        }
        return r;
    }

    private DemandeAccreditationDTO mapToDTO(DemandeAccreditation demandeAccreditation) {
        DemandeAccreditationDTO dto = new DemandeAccreditationDTO();
        if (demandeAccreditation != null) {
            dto = mapper.map(demandeAccreditation, DemandeAccreditationDTO.class);
            String date = dateFormatter.getInstantDateString(demandeAccreditation.getDateSoumission());
            dto.setDateSoumissionString(date);
            boolean paye = paiementRepository
                    .existsByDemandeAccreditationIdDemandeAccreditationAndStatutPaiement(
                            demandeAccreditation.getIdDemandeAccreditation(), EStatutPaiement.VALIDE);
            dto.setPaiementValide(paye);
        }
        return dto;
    }
}
