package univ.gov.campusfaso.dgri_accreditation.exceptions;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.LocalDateTime;

@AllArgsConstructor
@Getter
public class DataNotFoundException extends RuntimeException {

    private String message;
    private String description;
    private int code;
    private LocalDateTime date;
}
