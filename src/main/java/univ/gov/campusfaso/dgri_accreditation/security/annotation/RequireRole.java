package univ.gov.campusfaso.dgri_accreditation.security.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target({ ElementType.TYPE, ElementType.METHOD })
@Retention(RetentionPolicy.RUNTIME)
public @interface RequireRole {

    String[] value();

    String message() default "Accès non autorisé pour cette opération.";
}
