package univ.gov.campusfaso.dgri_accreditation.controller;

import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import univ.gov.campusfaso.dgri_accreditation.config.ApiEndpoints;
import univ.gov.campusfaso.dgri_accreditation.dto.response.CurrentUserResponseDTO;
import univ.gov.campusfaso.dgri_accreditation.security.Roles;
import univ.gov.campusfaso.dgri_accreditation.security.annotation.RequireRole;
import univ.gov.campusfaso.dgri_accreditation.service.util.JwtTokenService;

@RestController
@RequestMapping(ApiEndpoints.CURRENT_USER)
@RequiredArgsConstructor
@RequireRole({ Roles.ADMIN, Roles.AGENT, Roles.CANDIDAT, Roles.ETUDIANT })
@Tag(name = "Authentification", description = "Profil utilisateur connecté")
public class CurrentUserController {

    private final JwtTokenService jwtTokenService;

    @GetMapping
    public ResponseEntity<CurrentUserResponseDTO> getCurrentUser() {
        CurrentUserResponseDTO response = CurrentUserResponseDTO.builder()
                .userId(jwtTokenService.getUserId())
                .email(jwtTokenService.getEmail())
                .familyName(jwtTokenService.getFamilyName())
                .givenName(jwtTokenService.getGivenName())
                .preferredUsername(jwtTokenService.getPreferredUsername())
                .roles(jwtTokenService.getRoles())
                .claims(jwtTokenService.getAllTokenClaims())
                .build();
        return ResponseEntity.ok(response);
    }
}
