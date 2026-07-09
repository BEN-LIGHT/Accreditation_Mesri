package univ.gov.campusfaso.accreditations_service.service;

import univ.gov.campusfaso.accreditations_service.dao.entity.SessionAccreditation;
import univ.gov.campusfaso.accreditations_service.dto.SessionAccreditationDTO;

import java.util.List;

public interface SessionAccreditationService {
	List<SessionAccreditationDTO> findAll();
	
	SessionAccreditationDTO findById(Long id);
	
	SessionAccreditationDTO create(SessionAccreditationDTO anneeDTO);
	
	SessionAccreditationDTO update(Long id, SessionAccreditationDTO updateSessionAccreditationDTO);
	
	void delete(Long id);
	
	SessionAccreditationDTO getLatestSession();
}
