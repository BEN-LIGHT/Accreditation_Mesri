package univ.gov.campusfaso.accreditations_service.dto;

import lombok.*;


@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false, onlyExplicitlyIncluded = true)
public class TechTablesDto {

    @EqualsAndHashCode.Include
    private Integer idTable;

    private String nomTable;

    private Boolean actif;

}
