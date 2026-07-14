package univ.gov.campusfaso.dgri_accreditation.service.impl;

import com.github.dozermapper.core.Mapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import univ.gov.campusfaso.dgri_accreditation.entities.Statut;
import univ.gov.campusfaso.dgri_accreditation.entities.TypeEquipe;
import univ.gov.campusfaso.dgri_accreditation.enums.EStatut;
import univ.gov.campusfaso.dgri_accreditation.repositories.TypeEquipeRepository;
import univ.gov.campusfaso.dgri_accreditation.repositories.TypeEtablissementRepository;
import univ.gov.campusfaso.dgri_accreditation.dto.TypeEquipeDTO;
import univ.gov.campusfaso.dgri_accreditation.exceptions.DtoNullException;
import univ.gov.campusfaso.dgri_accreditation.exceptions.ResourceNotFoundException;
import univ.gov.campusfaso.dgri_accreditation.service.TypeEquipeService;
import univ.gov.campusfaso.dgri_accreditation.utils.ErrorMessages;

import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
public class TypeEquipeServiceImpl implements TypeEquipeService {
    private static final String ENTITE_TYPE_EQUIPE = "Type equipe";

    private final TypeEquipeRepository typeEquipeRepository;
    private final TypeEtablissementRepository typeEtablissementRepository;
    private final Mapper mapper;

    @Override
    public List<TypeEquipeDTO> findAll() {
        return typeEquipeRepository.findAll()
                .stream()
                .map(this::mapToDTO)
                .toList();
    }

    @Override
    public List<TypeEquipeDTO> findByTypeEtablissement(Long idTypeEtablissement) {
        return typeEquipeRepository.findByTypeEtablissementIdTypeEtablissement(idTypeEtablissement)
                .stream()
                .map(this::mapToDTO)
                .toList();
    }

    @Override
    public TypeEquipeDTO findById(Long id) {
        TypeEquipe typeEquipe = typeEquipeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(ErrorMessages.getResourceNotFoundMessage(ENTITE_TYPE_EQUIPE, id)));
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
        if (createTypeEquipeDTO.getTypeEtablissement() == null
                || createTypeEquipeDTO.getTypeEtablissement().getIdTypeEtablissement() == null) {
            throw new IllegalArgumentException("Le type d'établissement (id) est obligatoire pour créer un type d'équipe");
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
            throw new ResourceNotFoundException(ErrorMessages.getResourceNotFoundMessage(ENTITE_TYPE_EQUIPE, id));
        }
        if (updateTypeEquipeDTO.getTypeEtablissement() == null
                || updateTypeEquipeDTO.getTypeEtablissement().getIdTypeEtablissement() == null) {
            throw new IllegalArgumentException("Le type d'établissement (id) est obligatoire pour modifier un type d'équipe");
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
                .orElseThrow(() -> new ResourceNotFoundException(ErrorMessages.getResourceNotFoundMessage(ENTITE_TYPE_EQUIPE, id)));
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
