package com.docker.iam.controller;

import com.docker.common.dto.UserDTO;
import com.docker.common.dto.request.LoginRequest;
import com.docker.common.dto.request.RefreshTokenRequest;
import com.docker.common.dto.request.RegisterRequest;
import com.docker.common.dto.response.ApiResponse;
import com.docker.common.dto.response.TokenResponse;
import com.docker.common.util.ResponseBuilder;
import com.docker.iam.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Slf4j
public class AuthController {

    private final AuthService authService;

    /**
     * Register new user
     * POST /api/auth/register
     */
    @PostMapping("/register")
    public ResponseEntity<ApiResponse<UserDTO>> register(
            @Valid @RequestBody RegisterRequest request) {

        log.info("Registration request received for username: {}", request.getUsername());

        UserDTO user = authService.register(request);

        return ResponseBuilder.created(
                "User registered successfully. Please login to continue.",
                user
        );
    }


    @PostMapping("/login")
    public ResponseEntity<ApiResponse<TokenResponse>> login(
            @Valid @RequestBody LoginRequest request) {

        log.info("Login request received for username: {}", request.getUsername());

        TokenResponse tokens = authService.login(request);

        return ResponseBuilder.success("Login successful", tokens);
    }

    @PostMapping("/refresh")
    public ResponseEntity<ApiResponse<TokenResponse>> refreshToken(
            @Valid @RequestBody RefreshTokenRequest request) {

        log.info("Token refresh request received");

        TokenResponse tokens = authService.refreshToken(request);

        return ResponseBuilder.success("Token refreshed successfully", tokens);
    }

    @PostMapping("/logout")
    public ResponseEntity<ApiResponse<Void>> logout(
            @Valid @RequestBody RefreshTokenRequest request) {

        log.info("Logout request received");

        authService.logout(request.getRefreshToken());

        return ResponseBuilder.success("Logout successful", null);
    }
}
