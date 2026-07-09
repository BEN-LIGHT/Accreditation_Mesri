package univ.gov.campusfaso.accreditations_service.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import univ.gov.campusfaso.accreditations_service.dao.entity.AffectationDossier;
import univ.gov.campusfaso.accreditations_service.dao.entity.CommissaireExpert;
import univ.gov.campusfaso.accreditations_service.dao.entity.DemandeAccreditation;
import univ.gov.campusfaso.accreditations_service.dao.entity.enums.EAvis;
import univ.gov.campusfaso.accreditations_service.dao.entity.enums.EStatutAffectation;
import univ.gov.campusfaso.accreditations_service.dao.repository.AffectationDossierRepository;
import univ.gov.campusfaso.accreditations_service.dao.repository.CommissaireExpertRepository;
import univ.gov.campusfaso.accreditations_service.dao.repository.DemandeAccreditationRepository;
import univ.gov.campusfaso.accreditations_service.dao.repository.UserRepository;
import univ.gov.campusfaso.accreditations_service.dto.AffectationDossierDTO;
import univ.gov.campusfaso.accreditations_service.dto.DemandeResumeDTO;
import univ.gov.campusfaso.accreditations_service.exception.ResourceNotFoundException;
import univ.gov.campusfaso.accreditations_service.service.AffectationDossierService;
import univ.gov.campusfaso.accreditations_service.service.AuditService;
import univ.gov.campusfaso.accreditations_service.utils.DateFormatter;

import java.time.Instant;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class AffectationDossierServiceImpl implements AffectationDossierService {

    private final AffectationDossierRepository affectationDossierRepository;
    private final CommissaireExpertRepository commissaireExpertRepository;
    private final DemandeAccreditationRepository demandeAccreditationRepository;
    private final UserRepository userRepository;
    private final AuditService auditService;
    private final DateFormatter dateFormatter;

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
                .collect(Collectors.toList());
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
                    .collect(Collectors.toList());
        }
        return userRepository.findByEmail(emailCommissaire)
                .map(user -> findByCommissaire(user.getId()))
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
            demandeResume.setSession(new univ.gov.campusfaso.accreditations_service.dto.SessionResumeDTO(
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
