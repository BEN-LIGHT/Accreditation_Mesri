package univ.gov.campusfaso.dgri_accreditation.service;

import univ.gov.campusfaso.dgri_accreditation.entities.SessionAccreditation;
import univ.gov.campusfaso.dgri_accreditation.dto.SessionAccreditationDTO;

import java.util.List;

public interface SessionAccreditationService {
	List<SessionAccreditationDTO> findAll();
	
	SessionAccreditationDTO findById(Long id);
	
	SessionAccreditationDTO create(SessionAccreditationDTO anneeDTO);
	
	SessionAccreditationDTO update(Long id, SessionAccreditationDTO updateSessionAccreditationDTO);
	
	void delete(Long id);
	
	SessionAccreditationDTO getLatestSession();
}
