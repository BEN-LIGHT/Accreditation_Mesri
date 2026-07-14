package univ.gov.campusfaso.dgri_accreditation.service.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import univ.gov.campusfaso.dgri_accreditation.entities.AffectationDossier;
import univ.gov.campusfaso.dgri_accreditation.entities.CommissaireExpert;
import univ.gov.campusfaso.dgri_accreditation.entities.DemandeAccreditation;
import univ.gov.campusfaso.dgri_accreditation.enums.EAvis;
import univ.gov.campusfaso.dgri_accreditation.enums.EStatutAffectation;
import univ.gov.campusfaso.dgri_accreditation.repositories.AffectationDossierRepository;
import univ.gov.campusfaso.dgri_accreditation.repositories.CommissaireExpertRepository;
import univ.gov.campusfaso.dgri_accreditation.repositories.DemandeAccreditationRepository;
import univ.gov.campusfaso.dgri_accreditation.repositories.UserRepository;
import univ.gov.campusfaso.dgri_accreditation.dto.AffectationDossierDTO;
import univ.gov.campusfaso.dgri_accreditation.dto.DemandeResumeDTO;
import univ.gov.campusfaso.dgri_accreditation.exceptions.ResourceNotFoundException;
import univ.gov.campusfaso.dgri_accreditation.service.AffectationDossierService;
import univ.gov.campusfaso.dgri_accreditation.service.AuditService;
import univ.gov.campusfaso.dgri_accreditation.utils.DateFormatter;

import java.time.Instant;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

@Service
@Transactional
public class AffectationDossierServiceImpl implements AffectationDossierService {

    private final AffectationDossierRepository affectationDossierRepository;
    private final CommissaireExpertRepository commissaireExpertRepository;
    private final DemandeAccreditationRepository demandeAccreditationRepository;
    private final UserRepository userRepository;
    private final AuditService auditService;
    private final DateFormatter dateFormatter;

    // Auto-injection paresseuse : permet d'appeler findByCommissaire() via le proxy
    // Spring (self.findByCommissaire(...)) plutôt que par auto-invocation directe
    // (this), qui contournerait le proxy AOP et perdrait son @Transactional(readOnly).
    // @Lazy sur le paramètre casse le cycle de création du bean (le proxy n'existe
    // pas encore au moment de la construction de l'instance qu'il proxifie) tout en
    // passant par le constructeur plutôt que par field injection.
    private final AffectationDossierService self;

    @Autowired
    public AffectationDossierServiceImpl(AffectationDossierRepository affectationDossierRepository,
                                          CommissaireExpertRepository commissaireExpertRepository,
                                          DemandeAccreditationRepository demandeAccreditationRepository,
                                          UserRepository userRepository,
                                          AuditService auditService,
                                          DateFormatter dateFormatter,
                                          @Lazy AffectationDossierService self) {
        this.affectationDossierRepository = affectationDossierRepository;
        this.commissaireExpertRepository = commissaireExpertRepository;
        this.demandeAccreditationRepository = demandeAccreditationRepository;
        this.userRepository = userRepository;
        this.auditService = auditService;
        this.dateFormatter = dateFormatter;
        this.self = self;
    }

    @Override
    public AffectationDossierDTO affecter(Long idCommissaire, Long idDemande) {
        CommissaireExpert commissaire = commissaireExpertRepository.findById(idCommissaire)
                .orElseThrow(() -> new ResourceNotFoundException("Commissaire non trouvé avec l'ID: " + idCommissaire));
        DemandeAccreditation demande = demandeAccreditationRepository.findById(idDemande)
                .orElseThrow(() -> new ResourceNotFoundException("Demande non trouvée avec l'ID: " + idDemande));

        AffectationDossier affectation = new AffectationDossier();
        affectation.setCommissaireExpert(commissaire);
        affectation.setDemandeAccreditation(demande);
        affectation.setDateAffectation(Instant.now());
        affectation.setStatutAffectation(EStatutAffectation.EN_ATTENTE);
        affectation = affectationDossierRepository.save(affectation);

        auditService.tracer("DOSSIER_AFFECTE_COMMISSAIRE", "AffectationDossier",
                affectation.getIdAffectation(), "commissaire=" + idCommissaire + ", demande=" + idDemande);
        return toDTO(affectation);
    }

    @Override
    @Transactional(readOnly = true)
    public List<AffectationDossierDTO> findByCommissaire(Long idCommissaire) {
        return affectationDossierRepository.findByCommissaireExpertIdOrderByDateAffectationDesc(idCommissaire)
                .stream()
                .map(this::toDTO)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<AffectationDossierDTO> findMesAffectations(String emailCommissaire) {
        if (emailCommissaire == null || emailCommissaire.isEmpty()) {
            // Mode dev (profil sans 'keycloak') : aucun JWT n'est décodé, donc
            // on ne peut pas identifier le commissaire connecté. Plutôt que de
            // renvoyer une liste vide (le commissaire ne verrait JAMAIS ses
            // dossiers), on bascule sur TOUTES les affectations — même logique
            // de repli que TableauDeBordServiceImpl qui montre alors toute la
            // file. En production (profil 'keycloak'), l'email est toujours
            // présent : cette branche n'est jamais empruntée.
            return affectationDossierRepository.findAll()
                    .stream()
                    .map(this::toDTO)
                    .toList();
        }
        return userRepository.findByEmail(emailCommissaire)
                .map(user -> self.findByCommissaire(user.getId()))
                .orElse(Collections.emptyList());
    }

    @Override
    public AffectationDossierDTO evaluer(Long idAffectation, EAvis avis, String commentaire) {
        Objects.requireNonNull(avis, "L'avis est obligatoire");
        AffectationDossier affectation = affectationDossierRepository.findById(idAffectation)
                .orElseThrow(() -> new ResourceNotFoundException("Affectation non trouvée avec l'ID: " + idAffectation));

        affectation.setAvis(avis);
        affectation.setCommentaire(commentaire);
        affectation.setDateEvaluation(Instant.now());
        affectation.setStatutAffectation(EStatutAffectation.EVALUEE);
        affectation = affectationDossierRepository.save(affectation);

        auditService.tracer("ANALYSE_COMMISSAIRE_SOUMISE", "AffectationDossier", idAffectation,
                "avis=" + avis);
        return toDTO(affectation);
    }

    private AffectationDossierDTO toDTO(AffectationDossier affectation) {
        DemandeAccreditation demande = affectation.getDemandeAccreditation();
        DemandeResumeDTO demandeResume = new DemandeResumeDTO();
        demandeResume.setIdDemande(demande.getIdDemandeAccreditation());
        demandeResume.setLibelle(demande.getLibelleDemande());
        if (demande.getTypeDemande() != null) {
            demandeResume.setType(demande.getTypeDemande().getLibelleTypeDemande());
        }
        demandeResume.setDateDepot(dateFormatter.getInstantDateString(demande.getDateSoumission()));
        demandeResume.setStatut(demande.getStatutDemande());
        if (demande.getSessionAccreditation() != null) {
            demandeResume.setSession(new univ.gov.campusfaso.dgri_accreditation.dto.SessionResumeDTO(
                    demande.getSessionAccreditation().getIdSession(),
                    demande.getSessionAccreditation().getLibelleSession()));
        }

        AffectationDossierDTO dto = new AffectationDossierDTO();
        dto.setIdAffectation(affectation.getIdAffectation());
        dto.setIdCommissaire(affectation.getCommissaireExpert().getId());
        dto.setSpecialiteCommissaire(affectation.getCommissaireExpert().getSpecialite());
        dto.setDemande(demandeResume);
        dto.setDateAffectation(affectation.getDateAffectation());
        dto.setStatutAffectation(affectation.getStatutAffectation());
        dto.setAvis(affectation.getAvis());
        dto.setCommentaire(affectation.getCommentaire());
        dto.setDateEvaluation(affectation.getDateEvaluation());
        return dto;
    }
}
