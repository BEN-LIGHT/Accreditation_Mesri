package univ.gov.campusfaso.dgri_accreditation.service.impl;

import com.github.dozermapper.core.Mapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import univ.gov.campusfaso.dgri_accreditation.dto.UserDTO;
import univ.gov.campusfaso.dgri_accreditation.entities.User;
import univ.gov.campusfaso.dgri_accreditation.enums.ERole;
import univ.gov.campusfaso.dgri_accreditation.repositories.UserRepository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserServiceImplTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private Mapper mapper;

    @InjectMocks
    private UserServiceImpl userService;

    @Test
    void create_validDto_mapsSavesAndReturnsMappedDto() {
        UserDTO createDto = new UserDTO();
        createDto.setNom("Ouedraogo");
        createDto.setEmail("ben.saad@mesri.bf");
        createDto.setRole(ERole.PROMOTEUR);

        User entityToSave = new User();
        entityToSave.setNom("Ouedraogo");
        User savedEntity = new User();
        savedEntity.setId(1L);
        savedEntity.setNom("Ouedraogo");

        UserDTO resultDto = new UserDTO();
        resultDto.setId(1L);
        resultDto.setNom("Ouedraogo");

        when(mapper.map(createDto, User.class)).thenReturn(entityToSave);
        when(userRepository.save(entityToSave)).thenReturn(savedEntity);
        when(mapper.map(savedEntity, UserDTO.class)).thenReturn(resultDto);

        UserDTO result = userService.create(createDto);

        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getNom()).isEqualTo("Ouedraogo");
        verify(userRepository).save(entityToSave);
        verifyNoMoreInteractions(userRepository);
    }
}
