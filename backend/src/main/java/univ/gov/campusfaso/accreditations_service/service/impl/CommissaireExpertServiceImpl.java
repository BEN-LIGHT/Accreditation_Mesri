package univ.gov.campusfaso.accreditations_service.service.impl;

import com.github.dozermapper.core.Mapper;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import univ.gov.campusfaso.accreditations_service.dao.entity.CommissaireExpert;
import univ.gov.campusfaso.accreditations_service.dao.repository.CommissaireExpertRepository;
import univ.gov.campusfaso.accreditations_service.dto.CommissaireExpertDTO;
import univ.gov.campusfaso.accreditations_service.exception.ResourceNotFoundException;
import univ.gov.campusfaso.accreditations_service.service.CommissaireExpertService;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Implémentation du service CommissaireExpertService.
 * Gère les opérations CRUD et métier sur les commissaires experts.
 */
@Service
@AllArgsConstructor
@Transactional
public class CommissaireExpertServiceImpl implements CommissaireExpertService {

    private final CommissaireExpertRepository commissaireExpertRepository;
    private final Mapper mapper;

    @Override
    @Transactional(readOnly = true)
    public List<CommissaireExpertDTO> findAll() {
        return commissaireExpertRepository.findAll()
                .stream()
                .map(commissaire -> mapper.map(commissaire, CommissaireExpertDTO.class))
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public CommissaireExpertDTO findById(Long id) {
        return commissaireExpertRepository.findById(id)
                .map(commissaire -> mapper.map(commissaire, CommissaireExpertDTO.class))
                .orElse(null);
    }

    @Override
    @Transactional(readOnly = true)
    public List<CommissaireExpertDTO> findAllActifs() {
        return commissaireExpertRepository.findByActif(true)
                .stream()
                .map(commissaire -> mapper.map(commissaire, CommissaireExpertDTO.class))
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<CommissaireExpertDTO> findBySpecialite(String specialite) {
        return commissaireExpertRepository.findBySpecialite(specialite)
                .stream()
                .map(commissaire -> mapper.map(commissaire, CommissaireExpertDTO.class))
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<CommissaireExpertDTO> findBySpecialiteAndActif(String specialite) {
        return commissaireExpertRepository.findBySpecialiteAndActif(specialite, true)
                .stream()
                .map(commissaire -> mapper.map(commissaire, CommissaireExpertDTO.class))
                .collect(Collectors.toList());
    }

    @Override
    public CommissaireExpertDTO create(CommissaireExpertDTO commissaireExpertDTO) {
        CommissaireExpert commissaire = mapper.map(commissaireExpertDTO, CommissaireExpert.class);
        commissaire.setCreatedDate(LocalDate.now());
        commissaire.setLastModifiedDate(LocalDate.now());
        if (commissaire.getActif() == null) {
            commissaire.setActif(true);
        }
        CommissaireExpert saved = commissaireExpertRepository.save(commissaire);
        return mapper.map(saved, CommissaireExpertDTO.class);
    }

    @Override
    public CommissaireExpertDTO update(Long id, CommissaireExpertDTO commissaireExpertDTO) {
        CommissaireExpert commissaire = commissaireExpertRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Commissaire non trouvé avec l'ID: " + id));

        commissaire.setSpecialite(commissaireExpertDTO.getSpecialite());
        commissaire.setDiplomes(commissaireExpertDTO.getDiplomes());
        commissaire.setExperienceAnnees(commissaireExpertDTO.getExperienceAnnees());
        if (commissaireExpertDTO.getActif() != null) {
            commissaire.setActif(commissaireExpertDTO.getActif());
        }
        commissaire.setLastModifiedDate(LocalDate.now());

        CommissaireExpert updated = commissaireExpertRepository.save(commissaire);
        return mapper.map(updated, CommissaireExpertDTO.class);
    }

    @Override
    public CommissaireExpertDTO activate(Long id) {
        CommissaireExpert commissaire = commissaireExpertRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Commissaire non trouvé avec l'ID: " + id));
        commissaire.setActif(true);
        commissaire.setLastModifiedDate(LocalDate.now());
        CommissaireExpert updated = commissaireExpertRepository.save(commissaire);
        return mapper.map(updated, CommissaireExpertDTO.class);
    }

    @Override
    public CommissaireExpertDTO deactivate(Long id) {
        CommissaireExpert commissaire = commissaireExpertRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Commissaire non trouvé avec l'ID: " + id));
        commissaire.setActif(false);
        commissaire.setLastModifiedDate(LocalDate.now());
        CommissaireExpert updated = commissaireExpertRepository.save(commissaire);
        return mapper.map(updated, CommissaireExpertDTO.class);
    }

    @Override
    public void delete(Long id) {
        CommissaireExpert commissaire = commissaireExpertRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Commissaire non trouvé avec l'ID: " + id));
        commissaireExpertRepository.delete(commissaire);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean isActive(Long id) {
        return commissaireExpertRepository.isCommissaireActif(id);
    }

    @Override
    @Transactional(readOnly = true)
    public long countBySpecialite(String specialite) {
        return commissaireExpertRepository.countBySpecialite(specialite);
    }
}
