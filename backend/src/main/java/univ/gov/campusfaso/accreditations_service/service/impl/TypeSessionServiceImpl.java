package univ.gov.campusfaso.accreditations_service.service.impl;

import com.github.dozermapper.core.Mapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import univ.gov.campusfaso.accreditations_service.dao.entity.Statut;
import univ.gov.campusfaso.accreditations_service.dao.entity.TypeSession;
import univ.gov.campusfaso.accreditations_service.dao.entity.enums.EStatut;
import univ.gov.campusfaso.accreditations_service.dao.repository.TypeSessionRepository;
import univ.gov.campusfaso.accreditations_service.dto.TypeSessionDTO;
import univ.gov.campusfaso.accreditations_service.exception.DtoNullException;
import univ.gov.campusfaso.accreditations_service.exception.ResourceNotFoundException;
import univ.gov.campusfaso.accreditations_service.service.TypeSessionService;
import univ.gov.campusfaso.accreditations_service.utils.ErrorMessages;

import java.time.Instant;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TypeSessionServiceImpl implements TypeSessionService {
    private final TypeSessionRepository typeSessionRepository;
    private final Mapper mapper;

    @Override
    public List<TypeSessionDTO> findAll() {
        return typeSessionRepository.findAll()
                .stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public TypeSessionDTO findById(Long id) {
        TypeSession typeSession = typeSessionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(ErrorMessages.getResourceNotFoundMessage("Type session", id)));
        return mapToDTO(typeSession);
    }

    @Override
    public TypeSessionDTO create(TypeSessionDTO createTypeSessionDTO) {
        if (createTypeSessionDTO == null) {
            throw new DtoNullException(ErrorMessages.getDtoNullMessage());
        }
        if (createTypeSessionDTO.getIdTypeSession() != null) {
            throw new IllegalArgumentException("Pas de id requis");
        }
        TypeSession typeSession = mapper.map(createTypeSessionDTO, TypeSession.class);
        typeSession = typeSessionRepository.save(typeSession);
        return mapToDTO(typeSession);
    }

    @Override
    public TypeSessionDTO update(Long id, TypeSessionDTO updateTypeSessionDTO) {
        if (!typeSessionRepository.existsById(id) || !updateTypeSessionDTO.getIdTypeSession().equals(id)) {
            throw new ResourceNotFoundException(ErrorMessages.getResourceNotFoundMessage("Type session", id));
        }
        TypeSession typeSession = mapper.map(updateTypeSessionDTO, TypeSession.class);
        typeSession = typeSessionRepository.save(typeSession);
        return mapToDTO(typeSession);
    }

    @Override
    public void delete(Long id) {
        TypeSession typeSession = typeSessionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(ErrorMessages.getResourceNotFoundMessage("Type session", id)));
        typeSession.setStatut(new Statut(EStatut.INACTIF));
        typeSession.setLastModifiedDate(Instant.now());
        typeSessionRepository.save(typeSession);
    }

    private TypeSessionDTO mapToDTO(TypeSession typeSession) {
        TypeSessionDTO dto = new TypeSessionDTO();
        if (typeSession != null) {
            dto = mapper.map(typeSession, TypeSessionDTO.class);
        }
        return dto;
    }
}
