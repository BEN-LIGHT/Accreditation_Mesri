package univ.gov.campusfaso.accreditations_service.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import univ.gov.campusfaso.accreditations_service.dao.entity.CommissaireExpert;
import univ.gov.campusfaso.accreditations_service.dao.repository.CommissaireExpertRepository;
import univ.gov.campusfaso.accreditations_service.dto.CommissaireExpertDTO;
import univ.gov.campusfaso.accreditations_service.service.impl.CommissaireExpertServiceImpl;

import com.github.dozermapper.core.Mapper;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CommissaireExpertServiceTest {

    @Mock
    private CommissaireExpertRepository commissaireExpertRepository;

    @Mock
    private Mapper mapper;

    @InjectMocks
    private CommissaireExpertServiceImpl commissaireExpertService;

    @Test
    void shouldFindActiveCommissairesBySpecialite() {
        CommissaireExpert commissaire = new CommissaireExpert();
        commissaire.setId(1L);
        commissaire.setSpecialite("Informatique");
        commissaire.setActif(true);

        CommissaireExpertDTO dto = new CommissaireExpertDTO();
        dto.setId(1L);
        dto.setSpecialite("Informatique");
        dto.setActif(true);

        when(commissaireExpertRepository.findBySpecialiteAndActif("Informatique", true)).thenReturn(List.of(commissaire));
        when(mapper.map(commissaire, CommissaireExpertDTO.class)).thenReturn(dto);

        List<CommissaireExpertDTO> result = commissaireExpertService.findBySpecialiteAndActif("Informatique");

        assertEquals(1, result.size());
        assertTrue(result.get(0).getActif());
        assertEquals("Informatique", result.get(0).getSpecialite());
    }

    @Test
    void shouldActivateExistingCommissaire() {
        CommissaireExpert commissaire = new CommissaireExpert();
        commissaire.setId(2L);
        commissaire.setActif(false);

        CommissaireExpertDTO dto = new CommissaireExpertDTO();
        dto.setId(2L);
        dto.setActif(true);

        when(commissaireExpertRepository.findById(2L)).thenReturn(Optional.of(commissaire));
        when(commissaireExpertRepository.save(commissaire)).thenReturn(commissaire);
        when(mapper.map(commissaire, CommissaireExpertDTO.class)).thenReturn(dto);

        CommissaireExpertDTO result = commissaireExpertService.activate(2L);

        assertTrue(result.getActif());
        assertEquals(2L, result.getId());
    }
}
