package com.docker.iam.controller;


import com.docker.common.dto.UserDTO;
import com.docker.common.dto.auth.AuthenticatedUser;
import com.docker.common.dto.response.ApiResponse;
import com.docker.common.util.JwtUtils;
import com.docker.common.util.ResponseBuilder;
import com.docker.iam.service.KeycloakUserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;


@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
@Slf4j
public class UserController {

    private final KeycloakUserService keycloakUserService;

    @GetMapping("/me")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<AuthenticatedUser>> getCurrentUser(
            @AuthenticationPrincipal Jwt jwt) {

        log.info("Fetching current user profile");

        AuthenticatedUser user = AuthenticatedUser.builder()
                .userId(JwtUtils.getUserId(jwt))
                .username(JwtUtils.getUsername(jwt))
                .email(JwtUtils.getEmail(jwt))
                .firstName(JwtUtils.getFirstName(jwt))
                .lastName(JwtUtils.getLastName(jwt))
                .fullName(JwtUtils.getFullName(jwt))
                .roles(JwtUtils.getRealmRoles(jwt))
                .authProvider(JwtUtils.getIdentityProvider(jwt))
                .emailVerified(JwtUtils.isEmailVerified(jwt))
                .build();

        return ResponseBuilder.success(user);
    }

    @GetMapping("/{userId}")
    @PreAuthorize("hasRole('ADMIN') or #userId == authentication.principal.subject")
    public ResponseEntity<ApiResponse<UserDTO>> getUserById(
            @PathVariable String userId) {

        log.info("Fetching user by ID: {}", userId);

        UserDTO user = keycloakUserService.getUserById(userId);

        return ResponseBuilder.success(user);
    }


    @GetMapping("/admin/search")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<List<UserDTO>>> searchUsers(
            @RequestParam(required = false) String query,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        log.info("Searching users: query={}, page={}, size={}", query, page, size);

        int first = page * size;
        List<UserDTO> users;

        if (query != null && !query.isBlank()) {
            users = keycloakUserService.searchUsers(query, first, size);
        } else {
            users = keycloakUserService.getAllUsers(first, size);
        }

        return ResponseBuilder.success(users);
    }

    @PutMapping("/admin/{userId}/enabled")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Void>> setUserEnabled(
            @PathVariable String userId,
            @RequestParam boolean enabled) {

        log.info("Setting user enabled status: userId={}, enabled={}", userId, enabled);

        keycloakUserService.setUserEnabled(userId, enabled);

        String message = enabled ? "User enabled successfully" : "User disabled successfully";
        return ResponseBuilder.success(message, null);
    }

    @PutMapping("/admin/{userId}/password")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Void>> resetPassword(
            @PathVariable String userId,
            @RequestParam String newPassword,
            @RequestParam(defaultValue = "false") boolean temporary) {

        log.info("Resetting password for user: {}", userId);

        keycloakUserService.setPassword(userId, newPassword, temporary);

        return ResponseBuilder.success("Password reset successfully", null);
    }

    @DeleteMapping("/admin/{userId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Void>> deleteUser(
            @PathVariable String userId) {

        log.info("Deleting user: {}", userId);

        keycloakUserService.deleteUser(userId);

        return ResponseBuilder.success("User deleted successfully", null);
    }
}
