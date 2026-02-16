package com.docker.iam.service;


import com.docker.common.dto.UserDTO;
import com.docker.common.dto.request.LoginRequest;
import com.docker.common.dto.request.RefreshTokenRequest;
import com.docker.common.dto.request.RegisterRequest;
import com.docker.common.dto.response.TokenResponse;
import com.docker.common.exception.BusinessException;
import com.docker.iam.config.KeycloakProperties;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuthService {

    private final KeycloakUserService keycloakUserService;
    private final UserProfileService userProfileService;
    private final KeycloakProperties keycloakProperties;
    private final RestTemplate restTemplate = new RestTemplate();


    public UserDTO register(RegisterRequest request) {
        log.info("Registering new user: {}", request.getUsername());

        // Create user in Keycloak
        UserDTO userDTO = keycloakUserService.createUser(request);

        // Create local profile
        userProfileService.createProfile(userDTO, "local");

        log.info("User registered successfully: {}", userDTO.getUsername());

        return userDTO;
    }


    public TokenResponse login(LoginRequest request) {
        log.info("Login attempt for user: {}", request.getUsername());

        String tokenUrl = String.format("%s/realms/%s/protocol/openid-connect/token",
                keycloakProperties.getServerUrl(),
                keycloakProperties.getRealm());

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);

        MultiValueMap<String, String> body = new LinkedMultiValueMap<>();
        body.add("grant_type", "password");
        body.add("client_id", keycloakProperties.getTokenClientId());
        body.add("client_secret", keycloakProperties.getTokenClientSecret());
        body.add("username", request.getUsername());
        body.add("password", request.getPassword());
        body.add("scope", "openid profile email");

        HttpEntity<MultiValueMap<String, String>> entity = new HttpEntity<>(body, headers);

        try {
            ResponseEntity<TokenResponse> response = restTemplate.exchange(
                    tokenUrl,
                    HttpMethod.POST,
                    entity,
                    TokenResponse.class
            );

            log.info("Login successful for user: {}", request.getUsername());
            return response.getBody();

        } catch (HttpClientErrorException e) {
            log.error("Login failed for user: {}", request.getUsername(), e);

            if (e.getStatusCode() == HttpStatus.UNAUTHORIZED) {
                throw new BusinessException("Invalid username or password");
            }

            throw new BusinessException("Login failed: " + e.getMessage());
        }
    }


    public TokenResponse refreshToken(RefreshTokenRequest request) {
        log.info("Refreshing access token");

        String tokenUrl = String.format("%s/realms/%s/protocol/openid-connect/token",
                keycloakProperties.getServerUrl(),
                keycloakProperties.getRealm());

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);

        MultiValueMap<String, String> body = new LinkedMultiValueMap<>();
        body.add("grant_type", "refresh_token");
        body.add("client_id", keycloakProperties.getTokenClientId());
        body.add("client_secret", keycloakProperties.getTokenClientSecret());
        body.add("refresh_token", request.getRefreshToken());

        HttpEntity<MultiValueMap<String, String>> entity = new HttpEntity<>(body, headers);

        try {
            ResponseEntity<TokenResponse> response = restTemplate.exchange(
                    tokenUrl,
                    HttpMethod.POST,
                    entity,
                    TokenResponse.class
            );

            log.info("Token refreshed successfully");
            return response.getBody();

        } catch (HttpClientErrorException e) {
            log.error("Token refresh failed", e);
            throw new BusinessException("Invalid or expired refresh token");
        }
    }


    public void logout(String refreshToken) {
        log.info("Logging out user");

        String logoutUrl = String.format("%s/realms/%s/protocol/openid-connect/logout",
                keycloakProperties.getServerUrl(),
                keycloakProperties.getRealm());

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);

        MultiValueMap<String, String> body = new LinkedMultiValueMap<>();
        body.add("client_id", keycloakProperties.getTokenClientId());
        body.add("client_secret", keycloakProperties.getTokenClientSecret());
        body.add("refresh_token", refreshToken);

        HttpEntity<MultiValueMap<String, String>> entity = new HttpEntity<>(body, headers);

        try {
            restTemplate.exchange(
                    logoutUrl,
                    HttpMethod.POST,
                    entity,
                    Void.class
            );

            log.info("Logout successful");

        } catch (Exception e) {
            log.error("Logout failed", e);
            // Don't throw exception on logout failure
        }
    }
}
