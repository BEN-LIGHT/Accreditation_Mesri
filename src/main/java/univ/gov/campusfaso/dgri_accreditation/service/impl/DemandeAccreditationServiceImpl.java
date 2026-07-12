package univ.gov.campusfaso.dgri_accreditation.service.impl;

import com.github.dozermapper.core.Mapper;
import com.github.dozermapper.core.MappingException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import univ.gov.campusfaso.dgri_accreditation.entities.*;
import univ.gov.campusfaso.dgri_accreditation.enums.EStatut;
import univ.gov.campusfaso.dgri_accreditation.enums.EStatutPaiement;
import univ.gov.campusfaso.dgri_accreditation.repositories.*;
import univ.gov.campusfaso.dgri_accreditation.dto.*;
import univ.gov.campusfaso.dgri_accreditation.exceptions.FileNotSupportedException;
import univ.gov.campusfaso.dgri_accreditation.exceptions.ResourceNotFoundException;
import univ.gov.campusfaso.dgri_accreditation.service.*;
import univ.gov.campusfaso.dgri_accreditation.utils.DateFormatter;
import univ.gov.campusfaso.dgri_accreditation.exceptions.DtoNullException;
import univ.gov.campusfaso.dgri_accreditation.utils.ErrorMessages;

import jakarta.servlet.http.HttpServletRequest;
import java.io.IOException;
import java.nio.file.Paths;
import java.time.Instant;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class DemandeAccreditationServiceImpl implements DemandeAccreditationService {
    private static final String ROLE_PROMOTEUR = "ROLE_PROMOTEUR";
    private static final String ROLE_AGENT = "ROLE_AGENT_INSTRUCTEUR";
    private static final String ROLE_ADMIN = "ROLE_ADMIN";
    private static final String ROLE_COMMISSAIRE = "ROLE_COMMISSAIRE_EXPERT";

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
    private final AffectationDossierRepository affectationDossierRepository;
    private final UserRepository userRepository;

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
        return demandesVisiblesParRoleCourant().stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    /**
     * Périmètre des demandes renvoyées par {@link #findAll()}, selon le rôle lu
     * dans le contexte de sécurité — même règle que TableauDeBordServiceImpl :
     *  - PROMOTEUR (et rien d'autre) : uniquement ses propres demandes.
     *  - COMMISSAIRE_EXPERT (et rien d'autre) : uniquement ses dossiers affectés.
     *  - AGENT_INSTRUCTEUR / ADMIN, ou requête non authentifiée (mode dev sans
     *    Keycloak) : toutes les demandes.
     */
    private List<DemandeAccreditation> demandesVisiblesParRoleCourant() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        boolean estAgentOuAdmin = aRole(auth, ROLE_AGENT) || aRole(auth, ROLE_ADMIN);
        boolean estPromoteur = aRole(auth, ROLE_PROMOTEUR);
        boolean estCommissaire = aRole(auth, ROLE_COMMISSAIRE);

        if (estPromoteur && !estAgentOuAdmin && !estCommissaire) {
            String email = emailCourant(auth);
            return email == null ? Collections.emptyList()
                    : demandeAccreditationRepository.findByPromoteur_Email(email);
        }
        if (estCommissaire && !estAgentOuAdmin) {
            String email = emailCourant(auth);
            if (email == null) {
                return Collections.emptyList();
            }
            return affectationsDuCommissaire(email).stream()
                    .map(AffectationDossier::getDemandeAccreditation)
                    .collect(Collectors.toList());
        }
        return demandeAccreditationRepository.findAll();
    }

    /**
     * Vérifie que l'utilisateur courant a le droit de consulter cette demande
     * précise — même périmètre que {@link #demandesVisiblesParRoleCourant()}
     * appliqué à un seul dossier (utilisé par {@link #findById}, et donc
     * aussi par l'export CSV qui s'appuie dessus). On lève un 404 plutôt
     * qu'un 403 explicite : on ne révèle pas l'existence d'un dossier
     * auquel l'utilisateur n'a pas accès.
     */
    private void verifierAccesDemande(DemandeAccreditation demande) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        boolean estAgentOuAdmin = aRole(auth, ROLE_AGENT) || aRole(auth, ROLE_ADMIN);
        boolean estPromoteur = aRole(auth, ROLE_PROMOTEUR);
        boolean estCommissaire = aRole(auth, ROLE_COMMISSAIRE);

        boolean autorise;
        if (estPromoteur && !estAgentOuAdmin && !estCommissaire) {
            String email = emailCourant(auth);
            autorise = email != null && demande.getPromoteur() != null
                    && email.equalsIgnoreCase(demande.getPromoteur().getEmail());
        } else if (estCommissaire && !estAgentOuAdmin) {
            String email = emailCourant(auth);
            autorise = email != null && affectationsDuCommissaire(email).stream()
                    .anyMatch(a -> a.getDemandeAccreditation() != null
                            && demande.getIdDemandeAccreditation().equals(a.getDemandeAccreditation().getIdDemandeAccreditation()));
        } else {
            // Agent/Admin, ou requête non authentifiée (mode dev sans Keycloak) : accès ouvert.
            autorise = true;
        }

        if (!autorise) {
            throw new ResourceNotFoundException(
                    ErrorMessages.getResourceNotFoundMessage("Demande ", demande.getIdDemandeAccreditation()));
        }
    }

    /** Dossiers affectés au commissaire dont l'email JWT correspond au compte connecté. */
    private List<AffectationDossier> affectationsDuCommissaire(String email) {
        return userRepository.findByEmail(email)
                .map(user -> affectationDossierRepository.findByCommissaireExpertIdOrderByDateAffectationDesc(user.getId()))
                .orElse(Collections.emptyList());
    }

    /** Vrai si l'utilisateur courant porte l'autorité (rôle) demandée. */
    private boolean aRole(Authentication auth, String role) {
        if (auth == null) {
            return false;
        }
        return auth.getAuthorities().stream().anyMatch(a -> role.equals(a.getAuthority()));
    }

    /**
     * Email de l'utilisateur connecté, lu depuis le JWT (claim "email", sinon
     * "preferred_username"). Renvoie null si pas d'authentification exploitable.
     */
    private String emailCourant(Authentication auth) {
        if (auth == null) {
            return null;
        }
        Object principal = auth.getPrincipal();
        if (principal instanceof Jwt) {
            Jwt jwt = (Jwt) principal;
            String email = jwt.getClaimAsString("email");
            if (email != null && !email.isEmpty()) {
                return email;
            }
            return jwt.getClaimAsString("preferred_username");
        }
        String name = auth.getName();
        return (name == null || name.isEmpty()) ? null : name;
    }

    @Override
    @Transactional(readOnly = true)
    public DemandeAccreditationDTO findById(Long id) {
        DemandeAccreditation demandeAccreditation = demandeAccreditationRepository.findById(id).
                orElseThrow(() -> new ResourceNotFoundException(ErrorMessages.getResourceNotFoundMessage("Demande ", id)));
        verifierAccesDemande(demandeAccreditation);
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
