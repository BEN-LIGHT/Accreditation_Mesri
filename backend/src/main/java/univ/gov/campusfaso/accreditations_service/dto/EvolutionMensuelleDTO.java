package univ.gov.campusfaso.accreditations_service.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Un point de données pour le graphique d'évolution mensuelle.
 * Ex. : periode = "2025-11", total = 7
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class EvolutionMensuelleDTO {
    private String periode;
    private long total;
}
