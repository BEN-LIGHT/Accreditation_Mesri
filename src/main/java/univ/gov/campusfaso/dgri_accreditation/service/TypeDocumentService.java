package univ.gov.campusfaso.dgri_accreditation.service;

import univ.gov.campusfaso.dgri_accreditation.dto.TypeDocumentDTO;

import java.util.List;

public interface TypeDocumentService {
	List<TypeDocumentDTO> findAll();
	
	TypeDocumentDTO findById(Long id);
	
	TypeDocumentDTO create(TypeDocumentDTO typeDocumentDTO);
	
	TypeDocumentDTO update(Long id, TypeDocumentDTO typeDocumentDTO);
	
	TypeDocumentDTO findByLibelle(String libelle);
	
	void delete(Long id);
}
