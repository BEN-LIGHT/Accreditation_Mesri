package univ.gov.campusfaso.dgri_accreditation.service;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.mockito.Mock;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.util.ReflectionTestUtils;
import univ.gov.campusfaso.dgri_accreditation.entities.DemandeAccreditation;
import univ.gov.campusfaso.dgri_accreditation.enums.EStatutDemande;
import univ.gov.campusfaso.dgri_accreditation.repositories.AnneeRepository;
import univ.gov.campusfaso.dgri_accreditation.repositories.CommissaireExpertRepository;
import univ.gov.campusfaso.dgri_accreditation.repositories.CritereEligibiliteRepository;
import univ.gov.campusfaso.dgri_accreditation.repositories.DemandeAccreditationRepository;
import univ.gov.campusfaso.dgri_accreditation.repositories.DocumentRepository;
import univ.gov.campusfaso.dgri_accreditation.repositories.DonneeDynamiqueTemplateRepository;
import univ.gov.campusfaso.dgri_accreditation.repositories.DonneeDynamiqueValeurRepository;
import univ.gov.campusfaso.dgri_accreditation.repositories.EtablissementRepository;
import univ.gov.campusfaso.dgri_accreditation.repositories.HistoriqueStatutDemandeRepository;
import univ.gov.campusfaso.dgri_accreditation.repositories.NotificationRepository;
import univ.gov.campusfaso.dgri_accreditation.repositories.PaiementRepository;
import univ.gov.campusfaso.dgri_accreditation.repositories.PromoteurRepository;
import univ.gov.campusfaso.dgri_accreditation.repositories.ResultatDeliberationRepository;
import univ.gov.campusfaso.dgri_accreditation.repositories.SessionAccreditationRepository;
import univ.gov.campusfaso.dgri_accreditation.repositories.TypeDemandeRepository;
import univ.gov.campusfaso.dgri_accreditation.repositories.TypeEtablissementRepository;
import univ.gov.campusfaso.dgri_accreditation.repositories.TypeNotificationRepository;
import univ.gov.campusfaso.dgri_accreditation.repositories.TypeRechercheRepository;

/**
 * Socle commun des classes de test de DemandeWorkflowService : la classe la
 * plus volumineuse du projet est scindee en plusieurs classes de test par
 * sous-domaine (brouillon, soumission/instruction, complements/commission,
 * resultats/finalisation), toutes partageant les memes mocks et la meme
 * construction de service pour eviter la duplication.
 */
abstract class DemandeWorkflowServiceTestBase {

    @Mock
    protected DemandeAccreditationRepository demandeRepository;
    @Mock
    protected ArreteService arreteService;
    @Mock
    protected EmailService emailService;
    @Mock
    protected AuditService auditService;
    @Mock
    protected PromoteurRepository promoteurRepository;
    @Mock
    protected EtablissementRepository etablissementRepository;
    @Mock
    protected SessionAccreditationRepository sessionRepository;
    @Mock
    protected TypeDemandeRepository typeDemandeRepository;
    @Mock
    protected TypeEtablissementRepository typeEtablissementRepository;
    @Mock
    protected TypeRechercheRepository typeRechercheRepository;
    @Mock
    protected AnneeRepository anneeRepository;
    @Mock
    protected NotificationRepository notificationRepository;
    @Mock
    protected TypeNotificationRepository typeNotificationRepository;
    @Mock
    protected NotificationSseService notificationSseService;
    @Mock
    protected PaiementRepository paiementRepository;
    @Mock
    protected CritereEligibiliteRepository critereRepository;
    @Mock
    protected DocumentRepository documentRepository;
    @Mock
    protected HistoriqueStatutDemandeRepository historiqueStatutDemandeRepository;
    @Mock
    protected ResultatDeliberationRepository resultatDeliberationRepository;
    @Mock
    protected DonneeDynamiqueTemplateRepository donneeDynamiqueTemplateRepository;
    @Mock
    protected DonneeDynamiqueValeurRepository donneeDynamiqueValeurRepository;
    @Mock
    protected CommissaireExpertRepository commissaireExpertRepository;
    @Mock
    protected AffectationDossierService affectationDossierService;

    protected DemandeWorkflowService service;

    @BeforeEach
    void construireService() {
        service = new DemandeWorkflowService(demandeRepository, arreteService, emailService, auditService,
                promoteurRepository, etablissementRepository, sessionRepository, typeDemandeRepository,
                typeEtablissementRepository, typeRechercheRepository, anneeRepository, notificationRepository,
                typeNotificationRepository, notificationSseService, paiementRepository, critereRepository,
                documentRepository, historiqueStatutDemandeRepository, resultatDeliberationRepository,
                donneeDynamiqueTemplateRepository, donneeDynamiqueValeurRepository, commissaireExpertRepository,
                affectationDossierService);
        ReflectionTestUtils.setField(service, "emailDgri", "agents-dgri@mesri.gov.bf");
    }

    @AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }

    protected DemandeAccreditation demande(Long id, EStatutDemande statut) {
        DemandeAccreditation d = new DemandeAccreditation();
        d.setIdDemandeAccreditation(id);
        d.setLibelleDemande("Creation ISIG");
        d.setStatutDemande(statut);
        return d;
    }
}
