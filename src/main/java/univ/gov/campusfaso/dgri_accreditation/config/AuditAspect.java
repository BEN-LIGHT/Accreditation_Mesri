package univ.gov.campusfaso.dgri_accreditation.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.core.annotation.Order;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import univ.gov.campusfaso.dgri_accreditation.entities.AuditLog;
import univ.gov.campusfaso.dgri_accreditation.enums.HttpMethodAudit;
import univ.gov.campusfaso.dgri_accreditation.security.Roles;
import univ.gov.campusfaso.dgri_accreditation.security.annotation.RequireRole;
import univ.gov.campusfaso.dgri_accreditation.service.AuditLogService;

import java.lang.reflect.Method;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Aspect
@Component
@RequiredArgsConstructor
@Slf4j
@Order(1)
public class AuditAspect {

    private final AuditLogService auditLogService;
    private final ObjectMapper objectMapper;

    @Around("execution(* univ.gov.campusfaso.dgri_accreditation.controller..*(..)) && " +
            "(@annotation(org.springframework.web.bind.annotation.PostMapping) || " +
            "@annotation(org.springframework.web.bind.annotation.PutMapping) || " +
            "@annotation(org.springframework.web.bind.annotation.PatchMapping) || " +
            "@annotation(org.springframework.web.bind.annotation.DeleteMapping))")
    public Object auditMethod(ProceedingJoinPoint joinPoint) throws Throwable {
        long startTime = System.currentTimeMillis();
        Object result = null;
        Integer httpStatus = null;
        String responseBody = null;
        String errorMessage = null;

        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        Method method = signature.getMethod();
        boolean shouldAudit = requiresAdminRole(method, joinPoint.getTarget().getClass());

        try {
            result = joinPoint.proceed();
            if (result instanceof ResponseEntity<?> responseEntity) {
                httpStatus = responseEntity.getStatusCode().value();
                Object responseObj = responseEntity.getBody();
                if (responseObj != null) {
                    responseBody = serializeResponseBody(responseObj);
                }
            }
        } catch (Exception e) {
            errorMessage = e.getMessage();
            httpStatus = 500;
            throw e;
        } finally {
            if (shouldAudit) {
                try {
                    createAuditLog(joinPoint, httpStatus, responseBody, errorMessage, System.currentTimeMillis() - startTime);
                } catch (Exception e) {
                    log.error("Erreur création log d'audit: {}", e.getMessage(), e);
                }
            }
        }

        return result;
    }

    private String serializeResponseBody(Object responseObj) {
        try {
            return objectMapper.writeValueAsString(responseObj);
        } catch (Exception e) {
            return responseObj.toString();
        }
    }

    private void createAuditLog(
            ProceedingJoinPoint joinPoint,
            Integer httpStatus,
            String responseBody,
            String errorMessage,
            long executionTime) {

        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attributes == null) {
            return;
        }

        HttpServletRequest request = attributes.getRequest();
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        Method method = signature.getMethod();

        HttpMethodAudit httpMethod = determineHttpMethod(method);
        if (httpMethod == null) {
            return;
        }

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String entityType = extractEntityType(joinPoint.getTarget().getClass().getSimpleName());

        AuditLog auditLog = AuditLog.builder()
                .userId(getCurrentUserId(authentication))
                .userName(getCurrentUserName(authentication))
                .userRoles(getCurrentUserRoles(authentication))
                .ipAddress(getClientIpAddress(request))
                .httpMethod(httpMethod)
                .operationType(buildOperationType(httpMethod))
                .endpoint(buildEndpoint(request))
                .entityType(entityType)
                .entityId(extractEntityId(joinPoint.getArgs(), method))
                .requestBody(truncateString(extractRequestBody(joinPoint.getArgs()), 5000))
                .responseBody(truncateString(responseBody, 5000))
                .httpStatus(httpStatus)
                .errorMessage(truncateString(errorMessage, 2000))
                .executionTimeMs(executionTime)
                .userAgent(request.getHeader("User-Agent"))
                .createdAt(LocalDateTime.now())
                .description(buildDescription(httpMethod, entityType, extractEntityId(joinPoint.getArgs(), method)))
                .build();

        auditLogService.save(auditLog);
    }

    private HttpMethodAudit determineHttpMethod(Method method) {
        if (method.isAnnotationPresent(PostMapping.class)) {
            return HttpMethodAudit.POST;
        }
        if (method.isAnnotationPresent(PutMapping.class)) {
            return HttpMethodAudit.PUT;
        }
        if (method.isAnnotationPresent(PatchMapping.class)) {
            return HttpMethodAudit.PATCH;
        }
        if (method.isAnnotationPresent(DeleteMapping.class)) {
            return HttpMethodAudit.DELETE;
        }
        return null;
    }

    private boolean requiresAdminRole(Method method, Class<?> controllerClass) {
        if (method.isAnnotationPresent(RequireRole.class)) {
            return Arrays.asList(method.getAnnotation(RequireRole.class).value()).contains(Roles.ADMIN);
        }
        if (controllerClass.isAnnotationPresent(RequireRole.class)) {
            return Arrays.asList(controllerClass.getAnnotation(RequireRole.class).value()).contains(Roles.ADMIN);
        }
        return false;
    }

    private String getCurrentUserId(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return "anonymous";
        }
        try {
            return ((Jwt) authentication.getPrincipal()).getSubject();
        } catch (Exception e) {
            return "unknown";
        }
    }

    private String getCurrentUserName(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return "anonymous";
        }
        try {
            Jwt jwt = (Jwt) authentication.getPrincipal();
            String familyName = jwt.getClaimAsString("family_name");
            String givenName = jwt.getClaimAsString("given_name");
            if (familyName != null && givenName != null) {
                return familyName + " " + givenName;
            }
            String preferredUsername = jwt.getClaimAsString("preferred_username");
            if (preferredUsername != null) {
                return preferredUsername;
            }
            return jwt.getClaimAsString("email");
        } catch (Exception e) {
            return authentication.getName();
        }
    }

    private String getCurrentUserRoles(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return "ANONYMOUS";
        }
        try {
            Jwt jwt = (Jwt) authentication.getPrincipal();
            Object realmAccess = jwt.getClaim("realm_access");
            if (realmAccess instanceof Map<?, ?> realmMap) {
                Object roles = realmMap.get("roles");
                if (roles instanceof List<?> rolesList) {
                    return rolesList.stream()
                            .map(Object::toString)
                            .filter(role -> !role.startsWith("default-roles-") && !role.equals("offline_access") && !role.equals("uma_authorization"))
                            .collect(Collectors.joining(", "));
                }
            }
            return authentication.getAuthorities().stream()
                    .map(Object::toString)
                    .collect(Collectors.joining(", "));
        } catch (Exception e) {
            return "USER";
        }
    }

    private String buildEndpoint(HttpServletRequest request) {
        String queryString = request.getQueryString();
        return queryString == null || queryString.isEmpty()
                ? request.getRequestURI()
                : request.getRequestURI() + "?" + queryString;
    }

    private String extractEntityType(String controllerName) {
        return controllerName.endsWith("Controller")
                ? controllerName.substring(0, controllerName.length() - "Controller".length())
                : controllerName;
    }

    private Long extractEntityId(Object[] args, Method method) {
        if (args == null) {
            return null;
        }
        var parameters = method.getParameters();
        for (int i = 0; i < parameters.length; i++) {
            if (parameters[i].isAnnotationPresent(PathVariable.class) && args[i] instanceof Long id) {
                return id;
            }
        }
        for (Object arg : args) {
            if (arg instanceof Long id) {
                return id;
            }
        }
        return null;
    }

    private String extractRequestBody(Object[] args) {
        if (args == null) {
            return null;
        }
        for (Object arg : args) {
            if (arg != null && !(arg instanceof Long)) {
                try {
                    return objectMapper.writeValueAsString(arg);
                } catch (Exception e) {
                    return arg.toString();
                }
            }
        }
        return null;
    }

    private String buildOperationType(HttpMethodAudit httpMethod) {
        return switch (httpMethod) {
            case POST -> "POST - CREATION";
            case PUT -> "PUT - MODIFICATION";
            case PATCH -> "PATCH - MISE A JOUR";
            case DELETE -> "DELETE - SUPPRESSION";
        };
    }

    private String buildDescription(HttpMethodAudit httpMethod, String entityType, Long entityId) {
        String operation = switch (httpMethod) {
            case POST -> "Création";
            case PUT -> "Modification";
            case PATCH -> "Mise à jour";
            case DELETE -> "Suppression";
        };
        StringBuilder desc = new StringBuilder(operation).append(" de ").append(entityType != null ? entityType : "entité");
        if (entityId != null) {
            desc.append(" (ID: ").append(entityId).append(")");
        }
        return desc.toString();
    }

    private String getClientIpAddress(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isBlank() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        if (ip != null && ip.contains(",")) {
            ip = ip.split(",")[0].trim();
        }
        return ip;
    }

    private String truncateString(String str, int maxLength) {
        if (str == null || str.length() <= maxLength) {
            return str;
        }
        return str.substring(0, maxLength) + "... (truncated)";
    }
}
