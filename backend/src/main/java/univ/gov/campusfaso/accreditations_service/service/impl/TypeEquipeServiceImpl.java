package univ.gov.campusfaso.accreditations_service.service.impl;

import com.github.dozermapper.core.Mapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import univ.gov.campusfaso.accreditations_service.dao.entity.Statut;
import univ.gov.campusfaso.accreditations_service.dao.entity.TypeEquipe;
import univ.gov.campusfaso.accreditations_service.dao.entity.enums.EStatut;
import univ.gov.campusfaso.accreditations_service.dao.repository.TypeEquipeRepository;
import univ.gov.campusfaso.accreditations_service.dao.repository.TypeEtablissementRepository;
import univ.gov.campusfaso.accreditations_service.dto.TypeEquipeDTO;
import univ.gov.campusfaso.accreditations_service.exception.DtoNullException;
import univ.gov.campusfaso.accreditations_service.exception.ResourceNotFoundException;
import univ.gov.campusfaso.accreditations_service.service.TypeEquipeService;
import univ.gov.campusfaso.accreditations_service.utils.ErrorMessages;

import java.time.Instant;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TypeEquipeServiceImpl implements TypeEquipeService {
    private final TypeEquipeRepository typeEquipeRepository;
    private final TypeEtablissementRepository typeEtablissementRepository;
    private final Mapper mapper;

    @Override
    public List<TypeEquipeDTO> findAll() {
        return typeEquipeRepository.findAll()
                .stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<TypeEquipeDTO> findByTypeEtablissement(Long idTypeEtablissement) {
        return typeEquipeRepository.findByTypeEtablissementIdTypeEtablissement(idTypeEtablissement)
                .stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public TypeEquipeDTO findById(Long id) {
        TypeEquipe typeEquipe = typeEquipeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(ErrorMessages.getResourceNotFoundMessage("Type equipe", id)));
        return mapToDTO(typeEquipe);
    }

    @Override
    public TypeEquipeDTO create(TypeEquipeDTO createTypeEquipeDTO) {
        if (createTypeEquipeDTO == null) {
            throw new DtoNullException(ErrorMessages.getDtoNullMessage());
        }
        if (createTypeEquipeDTO.getIdTypeEquipe() != null) {
            throw new IllegalArgumentException("Pas de id requis");
        }
        Long idTypeEtablissement = createTypeEquipeDTO.getTypeEtablissement().getIdTypeEtablissement();
        typeEtablissementRepository.findById(idTypeEtablissement)
                .orElseThrow(() -> new ResourceNotFoundException(ErrorMessages.getResourceNotFoundMessage("Type etablissement", idTypeEtablissement)));

        TypeEquipe typeEquipe = mapper.map(createTypeEquipeDTO, TypeEquipe.class);
        typeEquipe = typeEquipeRepository.save(typeEquipe);
        return mapToDTO(typeEquipe);
    }

    @Override
    public TypeEquipeDTO update(Long id, TypeEquipeDTO updateTypeEquipeDTO) {
        if (!typeEquipeRepository.existsById(id) || !updateTypeEquipeDTO.getIdTypeEquipe().equals(id)) {
            throw new ResourceNotFoundException(ErrorMessages.getResourceNotFoundMessage("Type equipe", id));
        }
        Long idTypeEtablissement = updateTypeEquipeDTO.getTypeEtablissement().getIdTypeEtablissement();
        typeEtablissementRepository.findById(idTypeEtablissement)
                .orElseThrow(() -> new ResourceNotFoundException(ErrorMessages.getResourceNotFoundMessage("Type etablissement", idTypeEtablissement)));

        TypeEquipe typeEquipe = mapper.map(updateTypeEquipeDTO, TypeEquipe.class);
        typeEquipe = typeEquipeRepository.save(typeEquipe);
        return mapToDTO(typeEquipe);
    }

    @Override
    public void delete(Long id) {
        TypeEquipe typeEquipe = typeEquipeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(ErrorMessages.getResourceNotFoundMessage("Type equipe", id)));
        typeEquipe.setStatut(new Statut(EStatut.INACTIF));
        typeEquipe.setLastModifiedDate(Instant.now());
        typeEquipeRepository.save(typeEquipe);
    }

    private TypeEquipeDTO mapToDTO(TypeEquipe typeEquipe) {
        TypeEquipeDTO dto = new TypeEquipeDTO();
        if (typeEquipe != null) {
            dto = mapper.map(typeEquipe, TypeEquipeDTO.class);
        }
        return dto;
    }
}
