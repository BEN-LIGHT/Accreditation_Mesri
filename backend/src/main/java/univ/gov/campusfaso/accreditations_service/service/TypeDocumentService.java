package univ.gov.campusfaso.accreditations_service.service;

import univ.gov.campusfaso.accreditations_service.dto.TypeDocumentDTO;

import java.util.List;

public interface TypeDocumentService {
	List<TypeDocumentDTO> findAll();
	
	TypeDocumentDTO findById(Long id);
	
	TypeDocumentDTO create(TypeDocumentDTO typeDocumentDTO);
	
	TypeDocumentDTO update(Long id, TypeDocumentDTO typeDocumentDTO);
	
	TypeDocumentDTO findByLibelle(String libelle);
	
	void delete(Long id);
}
