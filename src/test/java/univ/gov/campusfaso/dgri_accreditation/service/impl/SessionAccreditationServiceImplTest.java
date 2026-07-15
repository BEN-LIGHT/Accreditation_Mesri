package univ.gov.campusfaso.dgri_accreditation.service.impl;

import com.github.dozermapper.core.Mapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import univ.gov.campusfaso.dgri_accreditation.dto.AnneeDTO;
import univ.gov.campusfaso.dgri_accreditation.dto.SessionAccreditationDTO;
import univ.gov.campusfaso.dgri_accreditation.dto.TypeDemandeDTO;
import univ.gov.campusfaso.dgri_accreditation.entities.Annee;
import univ.gov.campusfaso.dgri_accreditation.entities.SessionAccreditation;
import univ.gov.campusfaso.dgri_accreditation.entities.Statut;
import univ.gov.campusfaso.dgri_accreditation.entities.TypeDemande;
import univ.gov.campusfaso.dgri_accreditation.enums.EEtatSession;
import univ.gov.campusfaso.dgri_accreditation.enums.EStatut;
import univ.gov.campusfaso.dgri_accreditation.exceptions.DtoNullException;
import univ.gov.campusfaso.dgri_accreditation.exceptions.ResourceNotFoundException;
import univ.gov.campusfaso.dgri_accreditation.exceptions.SessionIndisponibleException;
import univ.gov.campusfaso.dgri_accreditation.repositories.AnneeRepository;
import univ.gov.campusfaso.dgri_accreditation.repositories.SessionAccreditationRepository;
import univ.gov.campusfaso.dgri_accreditation.repositories.TypeDemandeRepository;
import univ.gov.campusfaso.dgri_accreditation.utils.DateFormatter;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SessionAccreditationServiceImplTest {

    @Mock
    private SessionAccreditationRepository sessionAccreditationRepository;

    @Mock
    private AnneeRepository anneeRepository;

    @Mock
    private TypeDemandeRepository typeDemandeRepository;

    @Mock
    private Mapper mapper;

    @Mock
    private DateFormatter dateFormatter;

    @InjectMocks
    private SessionAccreditationServiceImpl sessionAccreditationService;

    @Test
    void findAll_repositoryReturnsEntities_returnsMappedDtoList() {
        SessionAccreditation entity = new SessionAccreditation();
        entity.setIdSession(1L);
        SessionAccreditationDTO dto = new SessionAccreditationDTO();
        when(sessionAccreditationRepository.findAll()).thenReturn(List.of(entity));
        when(mapper.map(entity, SessionAccreditationDTO.class)).thenReturn(dto);
        when(dateFormatter.getLocalDateString(any())).thenReturn(null);

        assertThat(sessionAccreditationService.findAll()).hasSize(1);
    }

    @Test
    void findAll_repositoryReturnsEmptyList_returnsEmptyList() {
        when(sessionAccreditationRepository.findAll()).thenReturn(List.of());

        assertThat(sessionAccreditationService.findAll()).isEmpty();
    }

    @Test
    void findById_existingId_returnsMappedDtoWithFormattedDates() {
        SessionAccreditation entity = new SessionAccreditation();
        entity.setIdSession(1L);
        SessionAccreditationDTO dto = new SessionAccreditationDTO();
        when(sessionAccreditationRepository.findById(1L)).thenReturn(Optional.of(entity));
        when(mapper.map(entity, SessionAccreditationDTO.class)).thenReturn(dto);
        when(dateFormatter.getLocalDateString(any())).thenReturn("01/01/2026");

        SessionAccreditationDTO result = sessionAccreditationService.findById(1L);

        assertThat(result.getDateFermetureString()).isEqualTo("01/01/2026");
        assertThat(result.getDateOuvertureString()).isEqualTo("01/01/2026");
    }

    @Test
    void findById_unknownId_throwsResourceNotFoundException() {
        when(sessionAccreditationRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> sessionAccreditationService.findById(99L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void create_nullDto_throwsDtoNullException() {
        assertThatThrownBy(() -> sessionAccreditationService.create(null))
                .isInstanceOf(DtoNullException.class);
    }

    @Test
    void create_dtoWithIdAlreadySet_throwsIllegalArgumentException() {
        SessionAccreditationDTO dto = new SessionAccreditationDTO();
        dto.setIdSession(1L);

        assertThatThrownBy(() -> sessionAccreditationService.create(dto))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void create_missingAnnee_throwsIllegalArgumentException() {
        SessionAccreditationDTO dto = new SessionAccreditationDTO();

        assertThatThrownBy(() -> sessionAccreditationService.create(dto))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("année");
    }

    @Test
    void create_unknownAnnee_throwsResourceNotFoundException() {
        SessionAccreditationDTO dto = dtoAvecAnnee();
        when(anneeRepository.findById(5L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> sessionAccreditationService.create(dto))
                .isInstanceOf(ResourceNotFoundException.class);
        verify(sessionAccreditationRepository, never()).save(any());
    }

    @Test
    void create_typeDemandeCouvertAvecIdNull_throwsResourceNotFoundException() {
        SessionAccreditationDTO dto = dtoAvecAnnee();
        TypeDemandeDTO type = new TypeDemandeDTO();
        dto.setTypesDemandeCouverts(List.of(type));
        when(anneeRepository.findById(5L)).thenReturn(Optional.of(new Annee()));

        assertThatThrownBy(() -> sessionAccreditationService.create(dto))
                .isInstanceOf(ResourceNotFoundException.class);
        verify(sessionAccreditationRepository, never()).save(any());
    }

    @Test
    void create_typeDemandeCouvertInconnu_throwsResourceNotFoundException() {
        SessionAccreditationDTO dto = dtoAvecAnnee();
        TypeDemandeDTO type = new TypeDemandeDTO();
        type.setIdTypeDemande(9L);
        dto.setTypesDemandeCouverts(List.of(type));
        when(anneeRepository.findById(5L)).thenReturn(Optional.of(new Annee()));
        when(typeDemandeRepository.existsById(9L)).thenReturn(false);

        assertThatThrownBy(() -> sessionAccreditationService.create(dto))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void create_etatSessionNullAfterMapping_defaultsToOuvert() {
        SessionAccreditationDTO dto = dtoAvecAnnee();
        SessionAccreditation mapped = new SessionAccreditation();
        mapped.setEtatSession(null);
        SessionAccreditation saved = new SessionAccreditation();
        saved.setIdSession(4L);
        SessionAccreditationDTO resultDto = new SessionAccreditationDTO();

        when(anneeRepository.findById(5L)).thenReturn(Optional.of(new Annee()));
        when(mapper.map(dto, SessionAccreditation.class)).thenReturn(mapped);
        when(sessionAccreditationRepository.save(mapped)).thenReturn(saved);
        when(mapper.map(saved, SessionAccreditationDTO.class)).thenReturn(resultDto);
        when(dateFormatter.getLocalDateString(any())).thenReturn(null);

        sessionAccreditationService.create(dto);

        assertThat(mapped.getEtatSession()).isEqualTo(EEtatSession.OUVERT);
    }

    @Test
    void create_etatSessionExplicitlyProvided_isKeptAsIs() {
        SessionAccreditationDTO dto = dtoAvecAnnee();
        SessionAccreditation mapped = new SessionAccreditation();
        mapped.setEtatSession(EEtatSession.FERME);
        SessionAccreditation saved = new SessionAccreditation();
        SessionAccreditationDTO resultDto = new SessionAccreditationDTO();

        when(anneeRepository.findById(5L)).thenReturn(Optional.of(new Annee()));
        when(mapper.map(dto, SessionAccreditation.class)).thenReturn(mapped);
        when(sessionAccreditationRepository.save(mapped)).thenReturn(saved);
        when(mapper.map(saved, SessionAccreditationDTO.class)).thenReturn(resultDto);
        when(dateFormatter.getLocalDateString(any())).thenReturn(null);

        sessionAccreditationService.create(dto);

        assertThat(mapped.getEtatSession()).isEqualTo(EEtatSession.FERME);
    }

    @Test
    void create_typesDemandeCouvertsNull_isSkippedByValidation() {
        SessionAccreditationDTO dto = dtoAvecAnnee();
        dto.setTypesDemandeCouverts(null);
        SessionAccreditation mapped = new SessionAccreditation();
        SessionAccreditation saved = new SessionAccreditation();
        SessionAccreditationDTO resultDto = new SessionAccreditationDTO();

        when(anneeRepository.findById(5L)).thenReturn(Optional.of(new Annee()));
        when(mapper.map(dto, SessionAccreditation.class)).thenReturn(mapped);
        when(sessionAccreditationRepository.save(mapped)).thenReturn(saved);
        when(mapper.map(saved, SessionAccreditationDTO.class)).thenReturn(resultDto);
        when(dateFormatter.getLocalDateString(any())).thenReturn(null);

        sessionAccreditationService.create(dto);

        verify(typeDemandeRepository, never()).existsById(any());
    }

    private SessionAccreditationDTO dtoAvecAnnee() {
        SessionAccreditationDTO dto = new SessionAccreditationDTO();
        AnneeDTO annee = new AnneeDTO();
        annee.setIdAnnee(5L);
        dto.setAnnee(annee);
        return dto;
    }

    @Test
    void update_unknownId_throwsResourceNotFoundException() {
        when(sessionAccreditationRepository.findById(1L)).thenReturn(Optional.empty());
        SessionAccreditationDTO dto = new SessionAccreditationDTO();

        assertThatThrownBy(() -> sessionAccreditationService.update(1L, dto))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void update_idMismatch_throwsResourceNotFoundException() {
        SessionAccreditation existante = new SessionAccreditation();
        existante.setIdSession(1L);
        SessionAccreditationDTO dto = new SessionAccreditationDTO();
        dto.setIdSession(2L);
        when(sessionAccreditationRepository.findById(1L)).thenReturn(Optional.of(existante));

        assertThatThrownBy(() -> sessionAccreditationService.update(1L, dto))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void update_missingAnnee_throwsIllegalArgumentException() {
        SessionAccreditation existante = new SessionAccreditation();
        existante.setIdSession(1L);
        SessionAccreditationDTO dto = new SessionAccreditationDTO();
        dto.setIdSession(1L);
        when(sessionAccreditationRepository.findById(1L)).thenReturn(Optional.of(existante));

        assertThatThrownBy(() -> sessionAccreditationService.update(1L, dto))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("année");
    }

    @Test
    void update_unknownAnnee_throwsResourceNotFoundException() {
        SessionAccreditation existante = new SessionAccreditation();
        existante.setIdSession(1L);
        SessionAccreditationDTO dto = dtoAvecAnnee();
        dto.setIdSession(1L);
        when(sessionAccreditationRepository.findById(1L)).thenReturn(Optional.of(existante));
        when(anneeRepository.findById(5L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> sessionAccreditationService.update(1L, dto))
                .isInstanceOf(ResourceNotFoundException.class);
        verify(sessionAccreditationRepository, never()).save(any());
    }

    @Test
    void update_etatSessionNullAfterMapping_keepsExistingEtatSession() {
        SessionAccreditation existante = new SessionAccreditation();
        existante.setIdSession(1L);
        existante.setEtatSession(EEtatSession.FERME);
        SessionAccreditationDTO dto = dtoAvecAnnee();
        dto.setIdSession(1L);
        SessionAccreditation mapped = new SessionAccreditation();
        mapped.setEtatSession(null);
        SessionAccreditationDTO resultDto = new SessionAccreditationDTO();

        when(sessionAccreditationRepository.findById(1L)).thenReturn(Optional.of(existante));
        when(anneeRepository.findById(5L)).thenReturn(Optional.of(new Annee()));
        when(mapper.map(dto, SessionAccreditation.class)).thenReturn(mapped);
        when(sessionAccreditationRepository.save(mapped)).thenReturn(mapped);
        when(mapper.map(mapped, SessionAccreditationDTO.class)).thenReturn(resultDto);
        when(dateFormatter.getLocalDateString(any())).thenReturn(null);

        sessionAccreditationService.update(1L, dto);

        assertThat(mapped.getEtatSession()).isEqualTo(EEtatSession.FERME);
    }

    @Test
    void update_typesDemandeCouvertsNull_keepsExistingList() {
        TypeDemande typeExistant = new TypeDemande();
        typeExistant.setIdTypeDemande(7L);
        SessionAccreditation existante = new SessionAccreditation();
        existante.setIdSession(1L);
        existante.setTypesDemandeCouverts(List.of(typeExistant));
        SessionAccreditationDTO dto = dtoAvecAnnee();
        dto.setIdSession(1L);
        dto.setTypesDemandeCouverts(null);
        SessionAccreditation mapped = new SessionAccreditation();
        SessionAccreditationDTO resultDto = new SessionAccreditationDTO();

        when(sessionAccreditationRepository.findById(1L)).thenReturn(Optional.of(existante));
        when(anneeRepository.findById(5L)).thenReturn(Optional.of(new Annee()));
        when(mapper.map(dto, SessionAccreditation.class)).thenReturn(mapped);
        when(sessionAccreditationRepository.save(mapped)).thenReturn(mapped);
        when(mapper.map(mapped, SessionAccreditationDTO.class)).thenReturn(resultDto);
        when(dateFormatter.getLocalDateString(any())).thenReturn(null);

        sessionAccreditationService.update(1L, dto);

        assertThat(mapped.getTypesDemandeCouverts()).containsExactly(typeExistant);
    }

    @Test
    void update_typesDemandeCouvertsProvided_isNotOverwritten() {
        SessionAccreditation existante = new SessionAccreditation();
        existante.setIdSession(1L);
        SessionAccreditationDTO dto = dtoAvecAnnee();
        dto.setIdSession(1L);
        TypeDemandeDTO type = new TypeDemandeDTO();
        type.setIdTypeDemande(7L);
        dto.setTypesDemandeCouverts(List.of(type));
        SessionAccreditation mapped = new SessionAccreditation();
        TypeDemande mappedType = new TypeDemande();
        mappedType.setIdTypeDemande(7L);
        mapped.setTypesDemandeCouverts(List.of(mappedType));
        SessionAccreditationDTO resultDto = new SessionAccreditationDTO();

        when(sessionAccreditationRepository.findById(1L)).thenReturn(Optional.of(existante));
        when(anneeRepository.findById(5L)).thenReturn(Optional.of(new Annee()));
        when(typeDemandeRepository.existsById(7L)).thenReturn(true);
        when(mapper.map(dto, SessionAccreditation.class)).thenReturn(mapped);
        when(sessionAccreditationRepository.save(mapped)).thenReturn(mapped);
        when(mapper.map(mapped, SessionAccreditationDTO.class)).thenReturn(resultDto);
        when(dateFormatter.getLocalDateString(any())).thenReturn(null);

        sessionAccreditationService.update(1L, dto);

        assertThat(mapped.getTypesDemandeCouverts()).extracting(TypeDemande::getIdTypeDemande).containsExactly(7L);
    }

    @Test
    void delete_unknownId_throwsResourceNotFoundException() {
        when(sessionAccreditationRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> sessionAccreditationService.delete(1L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void delete_existingId_setsInactiveStatusAndPersists() {
        SessionAccreditation entity = new SessionAccreditation();
        entity.setIdSession(1L);
        entity.setStatut(new Statut(EStatut.ACTIF));
        when(sessionAccreditationRepository.findById(1L)).thenReturn(Optional.of(entity));
        when(sessionAccreditationRepository.save(entity)).thenReturn(entity);

        sessionAccreditationService.delete(1L);

        assertThat(entity.getStatut().getIdStatut()).isEqualTo(EStatut.INACTIF);
        assertThat(entity.getLastModifiedDate()).isNotNull();
    }

    @Test
    void getLatestSession_sessionOuverte_returnsMappedDto() {
        SessionAccreditation entity = new SessionAccreditation();
        entity.setIdSession(1L);
        SessionAccreditationDTO dto = new SessionAccreditationDTO();
        when(sessionAccreditationRepository.findFirstByEtatSessionAndStatut_LibStatutOrderByIdSessionDesc(
                EEtatSession.OUVERT, "ACTIF")).thenReturn(Optional.of(entity));
        when(mapper.map(entity, SessionAccreditationDTO.class)).thenReturn(dto);
        when(dateFormatter.getLocalDateString(any())).thenReturn(null);

        assertThat(sessionAccreditationService.getLatestSession()).isNotNull();
    }

    @Test
    void getLatestSession_noOpenSession_throwsSessionIndisponibleException() {
        when(sessionAccreditationRepository.findFirstByEtatSessionAndStatut_LibStatutOrderByIdSessionDesc(
                EEtatSession.OUVERT, "ACTIF")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> sessionAccreditationService.getLatestSession())
                .isInstanceOf(SessionIndisponibleException.class);
    }
}
