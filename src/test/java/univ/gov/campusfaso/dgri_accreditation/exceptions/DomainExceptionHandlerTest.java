package univ.gov.campusfaso.dgri_accreditation.exceptions;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import univ.gov.campusfaso.dgri_accreditation.enums.EStatutDemande;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class DomainExceptionHandlerTest {

    private final DomainExceptionHandler handler = new DomainExceptionHandler();

    @Test
    void handlePaiementRequis_returns402WithMessage() {
        ResponseEntity<Map<String, Object>> response =
                handler.handlePaiementRequis(new PaiementRequisException("Frais non regles"));

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.PAYMENT_REQUIRED);
        assertThat(response.getBody()).containsEntry("status", 402).containsEntry("message", "Frais non regles");
        assertThat(response.getBody()).containsKey("timestamp");
    }

    @Test
    void handleTransitionInterdite_returns409WithMessage() {
        ResponseEntity<Map<String, Object>> response = handler.handleTransitionInterdite(
                new TransitionInterditeException(EStatutDemande.BROUILLON, EStatutDemande.ACCREDITEE));

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
        assertThat(response.getBody())
                .containsEntry("status", 409)
                .containsEntry("message", "Transition interdite : BROUILLON -> ACCREDITEE");
    }

    @Test
    void handleCritereNonSatisfait_returns422WithCriteresManquants() {
        ResponseEntity<Map<String, Object>> response = handler.handleCritereNonSatisfait(
                new CritereNonSatisfaitException("Criteres manquants", List.of("Piece A", "Piece B")));

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.UNPROCESSABLE_ENTITY);
        assertThat(response.getBody()).containsEntry("status", 422).containsEntry("message", "Criteres manquants");
        assertThat(response.getBody()).containsEntry("criteresManquants", List.of("Piece A", "Piece B"));
    }

    @Test
    void handlePvRequis_returns422WithMessage() {
        ResponseEntity<Map<String, Object>> response =
                handler.handlePvRequis(new PvRequisException("PV manquant"));

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.UNPROCESSABLE_ENTITY);
        assertThat(response.getBody()).containsEntry("message", "PV manquant");
    }

    @Test
    void handleSessionIndisponible_returns422WithMessage() {
        ResponseEntity<Map<String, Object>> response =
                handler.handleSessionIndisponible(new SessionIndisponibleException("Aucune session ouverte"));

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.UNPROCESSABLE_ENTITY);
        assertThat(response.getBody()).containsEntry("message", "Aucune session ouverte");
    }

    @Test
    void handleDossierDejaTraite_returns409WithMessage() {
        ResponseEntity<Map<String, Object>> response =
                handler.handleDossierDejaTraite(new DossierDejaTraiteException("Deja traite"));

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
        assertThat(response.getBody()).containsEntry("message", "Deja traite");
    }

    @Test
    void handleDocumentIncomplet_returns422WithMessage() {
        ResponseEntity<Map<String, Object>> response =
                handler.handleDocumentIncomplet(new DocumentIncompletException("Dossier incomplet"));

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.UNPROCESSABLE_ENTITY);
        assertThat(response.getBody()).containsEntry("message", "Dossier incomplet");
    }

    @Test
    void handleFileNotSupported_returns400WithMessage() {
        ResponseEntity<Map<String, Object>> response =
                handler.handleFileNotSupported(new FileNotSupportedException("Extension refusee"));

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody()).containsEntry("message", "Extension refusee");
    }

    @Test
    void handleDtoNull_returns400WithMessage() {
        ResponseEntity<Map<String, Object>> response =
                handler.handleDtoNull(new DtoNullException("DTO requis"));

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody()).containsEntry("message", "DTO requis");
    }
}
