package univ.gov.campusfaso.dgri_accreditation.security.aspect;

import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.core.annotation.AnnotationUtils;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import univ.gov.campusfaso.dgri_accreditation.security.annotation.RequireRole;
import univ.gov.campusfaso.dgri_accreditation.security.exception.AccessDeniedException;

import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.Collection;
import java.util.Set;
import java.util.stream.Collectors;

@Aspect
@Component
@Slf4j
public class RoleAuthorizationAspect {

    @Before("@annotation(univ.gov.campusfaso.dgri_accreditation.security.annotation.RequireRole) || " +
            "@within(univ.gov.campusfaso.dgri_accreditation.security.annotation.RequireRole)")
    public void checkRoleAuthorization(JoinPoint joinPoint) {
        RequireRole annotation = getRequireRoleAnnotation(joinPoint);
        if (annotation == null) {
            return;
        }

        String[] requiredRoles = annotation.value();
        if (requiredRoles == null || requiredRoles.length == 0) {
            return;
        }

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new AccessDeniedException("Authentification requise pour accéder à cette ressource", requiredRoles);
        }

        Collection<? extends GrantedAuthority> authorities = authentication.getAuthorities();
        Set<String> userRoles = authorities.stream()
                .map(GrantedAuthority::getAuthority)
                .collect(Collectors.toSet());

        Set<String> requiredRolesSet = Arrays.stream(requiredRoles).collect(Collectors.toSet());
        boolean hasRequiredRole = userRoles.stream().anyMatch(requiredRolesSet::contains);

        if (!hasRequiredRole) {
            log.warn("Accès refusé pour {} (rôles: {}) à {} (rôles requis: {})",
                    authentication.getName(), userRoles, joinPoint.getSignature(), requiredRolesSet);
            throw new AccessDeniedException(annotation.message(), requiredRolesSet.toArray(String[]::new), userRoles.toArray(String[]::new));
        }
    }

    private RequireRole getRequireRoleAnnotation(JoinPoint joinPoint) {
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        Method method = signature.getMethod();
        RequireRole methodAnnotation = AnnotationUtils.findAnnotation(method, RequireRole.class);
        if (methodAnnotation != null) {
            return methodAnnotation;
        }
        return AnnotationUtils.findAnnotation(joinPoint.getTarget().getClass(), RequireRole.class);
    }
}
