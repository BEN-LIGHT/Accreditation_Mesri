package univ.gov.campusfaso.dgri_accreditation.service;

import jakarta.persistence.EntityManager;
import jakarta.persistence.Query;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Year;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class NumeroAccreditationServiceTest {

    @Mock
    private EntityManager entityManager;

    @Mock
    private Query query;

    @InjectMocks
    private NumeroAccreditationService numeroAccreditationService;

    @Test
    void genererProchainNumero_formatsNumberWithCurrentYearAndPaddedSequence() {
        when(entityManager.createNativeQuery(anyString())).thenReturn(query);
        when(query.getSingleResult()).thenReturn(42L);

        String numero = numeroAccreditationService.genererProchainNumero();

        int anneeCourante = Year.now().getValue();
        assertThat(numero).isEqualTo("BUR-RES-" + anneeCourante + "-0042");
        verify(entityManager).createNativeQuery("SELECT nextval('seq_arrete_numero')");
        verify(query).getSingleResult();
        verifyNoMoreInteractions(entityManager, query);
    }

    @Test
    void genererProchainNumero_smallSequence_isZeroPaddedToFourDigits() {
        when(entityManager.createNativeQuery(anyString())).thenReturn(query);
        when(query.getSingleResult()).thenReturn(7);

        String numero = numeroAccreditationService.genererProchainNumero();

        int anneeCourante = Year.now().getValue();
        assertThat(numero).isEqualTo("BUR-RES-" + anneeCourante + "-0007");
    }

    @Test
    void genererProchainNumero_largeSequence_isNotTruncated() {
        when(entityManager.createNativeQuery(anyString())).thenReturn(query);
        when(query.getSingleResult()).thenReturn(123456);

        String numero = numeroAccreditationService.genererProchainNumero();

        int anneeCourante = Year.now().getValue();
        assertThat(numero).isEqualTo("BUR-RES-" + anneeCourante + "-123456");
    }
}
