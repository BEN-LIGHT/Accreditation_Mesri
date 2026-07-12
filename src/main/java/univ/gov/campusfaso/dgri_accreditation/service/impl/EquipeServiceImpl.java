package univ.gov.campusfaso.dgri_accreditation.service.impl;

import com.github.dozermapper.core.Mapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import univ.gov.campusfaso.dgri_accreditation.entities.Equipe;
import univ.gov.campusfaso.dgri_accreditation.entities.Statut;
import univ.gov.campusfaso.dgri_accreditation.enums.EStatut;
import univ.gov.campusfaso.dgri_accreditation.repositories.EquipeRepository;
import univ.gov.campusfaso.dgri_accreditation.repositories.PromoteurRepository;
import univ.gov.campusfaso.dgri_accreditation.repositories.TypeEquipeRepository;
import univ.gov.campusfaso.dgri_accreditation.dto.EquipeDTO;
import univ.gov.campusfaso.dgri_accreditation.exceptions.DtoNullException;
import univ.gov.campusfaso.dgri_accreditation.exceptions.ResourceNotFoundException;
import univ.gov.campusfaso.dgri_accreditation.service.EquipeService;
import univ.gov.campusfaso.dgri_accreditation.utils.ErrorMessages;

import java.time.Instant;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class EquipeServiceImpl implements EquipeService {
    private final EquipeRepository equipeRepository;
    private final TypeEquipeRepository typeEquipeRepository;
    private final PromoteurRepository promoteurRepository;
    private final Mapper mapper;

    @Override
    public List<EquipeDTO> findAll() {
        return equipeRepository.findAll()
                .stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<EquipeDTO> findByPromoteur(Long idPromoteur) {
        return equipeRepository.findByPromoteurIdPromoteur(idPromoteur)
                .stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public EquipeDTO findById(Long id) {
        Equipe equipe = equipeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(ErrorMessages.getResourceNotFoundMessage("Equipe", id)));
        return mapToDTO(equipe);
    }

    @Override
    public EquipeDTO create(EquipeDTO createEquipeDTO) {
        if (createEquipeDTO == null) {
            throw new DtoNullException(ErrorMessages.getDtoNullMessage());
        }
        if (createEquipeDTO.getIdEquipe() != null) {
            throw new IllegalArgumentException("Pas de id requis");
        }
        if (createEquipeDTO.getTypeEquipe() == null || createEquipeDTO.getTypeEquipe().getIdTypeEquipe() == null) {
            throw new IllegalArgumentException("Le type d'équipe (id) est obligatoire pour créer une équipe");
        }
        if (createEquipeDTO.getPromoteur() == null || createEquipeDTO.getPromoteur().getIdPromoteur() == null) {
            throw new IllegalArgumentException("Le promoteur (id) est obligatoire pour créer une équipe");
        }
        Long idTypeEquipe = createEquipeDTO.getTypeEquipe().getIdTypeEquipe();
        Long idPromoteur = createEquipeDTO.getPromoteur().getIdPromoteur();
        typeEquipeRepository.findById(idTypeEquipe)
                .orElseThrow(() -> new ResourceNotFoundException(ErrorMessages.getResourceNotFoundMessage("Type equipe", idTypeEquipe)));
        promoteurRepository.findById(idPromoteur)
                .orElseThrow(() -> new ResourceNotFoundException(ErrorMessages.getResourceNotFoundMessage("Promoteur", idPromoteur)));

        Equipe equipe = mapper.map(createEquipeDTO, Equipe.class);
        equipe = equipeRepository.save(equipe);
        return mapToDTO(equipe);
    }

    @Override
    public EquipeDTO update(Long id, EquipeDTO updateEquipeDTO) {
        if (!equipeRepository.existsById(id) || !updateEquipeDTO.getIdEquipe().equals(id)) {
            throw new ResourceNotFoundException(ErrorMessages.getResourceNotFoundMessage("Equipe", id));
        }
        Equipe equipe = mapper.map(updateEquipeDTO, Equipe.class);
        equipe = equipeRepository.save(equipe);
        return mapToDTO(equipe);
    }

    @Override
    public void delete(Long id) {
        Equipe equipe = equipeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(ErrorMessages.getResourceNotFoundMessage("Equipe", id)));
        equipe.setStatut(new Statut(EStatut.INACTIF));
        equipe.setLastModifiedDate(Instant.now());
        equipeRepository.save(equipe);
    }

    private EquipeDTO mapToDTO(Equipe equipe) {
        EquipeDTO dto = new EquipeDTO();
        if (equipe != null) {
            dto = mapper.map(equipe, EquipeDTO.class);
        }
        return dto;
    }
}
