package univ.gov.campusfaso.accreditations_service.service;


import org.springframework.web.multipart.MultipartFile;
import univ.gov.campusfaso.accreditations_service.dto.CreateDemandeDTO;
import univ.gov.campusfaso.accreditations_service.dto.DemandeAccreditationDTO;
import univ.gov.campusfaso.accreditations_service.dto.DemandeResumeDTO;
import univ.gov.campusfaso.accreditations_service.exception.DocumentIncompletException;

import javax.servlet.http.HttpServletRequest;
import java.io.IOException;
import java.util.List;
import java.util.Map;

public interface DemandeAccreditationService {
    List<DemandeAccreditationDTO> findAll();

    DemandeAccreditationDTO findById(Long id);

    DemandeAccreditationDTO createSimple(DemandeAccreditationDTO DemandeAccreditationDTO);

    DemandeAccreditationDTO update(Long id, DemandeAccreditationDTO updateDemandeAccreditationDTO);

    String createDemandeAccreditation(CreateDemandeDTO createDemandeDTO, MultipartFile[] documentJoints, Map<String, String> metadata, HttpServletRequest request) throws IOException, DocumentIncompletException;

    void delete(Long id);

    /**
     * Les autres dossiers du même promoteur que la demande {@code id}
     * (portefeuille promoteur, utile pour un renouvellement/historique).
     */
    List<DemandeResumeDTO> findAutresDossiersDuPromoteur(Long id);
}
