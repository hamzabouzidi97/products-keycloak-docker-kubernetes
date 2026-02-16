package com.docker.iam.service;


import com.docker.common.dto.UserDTO;
import com.docker.common.dto.request.RegisterRequest;
import com.docker.common.exception.BusinessException;
import com.docker.common.exception.ResourceNotFoundException;
import com.docker.iam.mapper.UserMapper;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.core.Response;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.keycloak.admin.client.resource.RealmResource;
import org.keycloak.admin.client.resource.UserResource;
import org.keycloak.representations.idm.CredentialRepresentation;
import org.keycloak.representations.idm.UserRepresentation;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class KeycloakUserService {

    private final RealmResource realmResource;
    private final UserMapper userMapper;

    public UserDTO createUser(RegisterRequest request) {
        log.info("Creating user in Keycloak: {}", request.getUsername());

        // Check if username already exists
        List<UserRepresentation> existingUsers =
                realmResource.users().search(request.getUsername(), true);

        if (!existingUsers.isEmpty()) {
            throw new BusinessException("Username already exists: " + request.getUsername());
        }

        // Create user representation
        UserRepresentation user = new UserRepresentation();
        user.setUsername(request.getUsername());
        user.setEmail(request.getEmail());
        user.setFirstName(request.getFirstName());
        user.setLastName(request.getLastName());
        user.setEnabled(true);
        user.setEmailVerified(false);

        // Create user in Keycloak
        Response response = realmResource.users().create(user);

        if (response.getStatus() != 201) {
            String errorMessage = response.getStatusInfo().getReasonPhrase();
            log.error("Failed to create user in Keycloak: {}", errorMessage);
            throw new BusinessException("Failed to create user: " + errorMessage);
        }

        // Extract user ID from Location header
        String userId = extractUserIdFromLocation(response.getLocation().getPath());
        log.info("User created in Keycloak with ID: {}", userId);

        // Set password
        setPassword(userId, request.getPassword(), false);

        // Get created user
        UserRepresentation createdUser = getKeycloakUser(userId);

        return userMapper.toDTO(createdUser);
    }


    /**
     * Get user by ID from Keycloak
     */
    public UserDTO getUserById(String userId) {
        log.debug("Fetching user from Keycloak: {}", userId);

        UserRepresentation user = getKeycloakUser(userId);
        return userMapper.toDTO(user);
    }

    /**
     * Get user by username from Keycloak
     */
    public UserDTO getUserByUsername(String username) {
        log.debug("Fetching user by username from Keycloak: {}", username);

        List<UserRepresentation> users = realmResource.users().search(username, true);

        if (users.isEmpty()) {
            throw new ResourceNotFoundException("User", username);
        }

        return userMapper.toDTO(users.get(0));
    }

    /**
     * Update user in Keycloak
     */
    public UserDTO updateUser(String userId, UserRepresentation userUpdate) {
        log.info("Updating user in Keycloak: {}", userId);

        UserResource userResource = realmResource.users().get(userId);

        try {
            userResource.update(userUpdate);
            log.info("User updated successfully in Keycloak: {}", userId);

            UserRepresentation updatedUser = userResource.toRepresentation();
            return userMapper.toDTO(updatedUser);

        } catch (NotFoundException e) {
            throw new ResourceNotFoundException("User", userId);
        } catch (Exception e) {
            log.error("Failed to update user in Keycloak: {}", userId, e);
            throw new BusinessException("Failed to update user", e);
        }
    }

    /**
     * Delete user from Keycloak
     */
    public void deleteUser(String userId) {
        log.info("Deleting user from Keycloak: {}", userId);

        try {
            realmResource.users().delete(userId);
            log.info("User deleted successfully from Keycloak: {}", userId);

        } catch (NotFoundException e) {
            throw new ResourceNotFoundException("User", userId);
        } catch (Exception e) {
            log.error("Failed to delete user from Keycloak: {}", userId, e);
            throw new BusinessException("Failed to delete user", e);
        }
    }


    /**
     * Set/reset user password
     */
    public void setPassword(String userId, String newPassword, boolean temporary) {
        log.info("Setting password for user: {}", userId);

        CredentialRepresentation credential = new CredentialRepresentation();
        credential.setType(CredentialRepresentation.PASSWORD);
        credential.setValue(newPassword);
        credential.setTemporary(temporary);

        try {
            realmResource.users().get(userId).resetPassword(credential);
            log.info("Password set successfully for user: {}", userId);

        } catch (NotFoundException e) {
            throw new ResourceNotFoundException("User", userId);
        } catch (Exception e) {
            log.error("Failed to set password for user: {}", userId, e);
            throw new BusinessException("Failed to set password", e);
        }
    }

    /**
     * Enable/disable user
     */
    public void setUserEnabled(String userId, boolean enabled) {
        log.info("Setting user enabled status to {} for user: {}", enabled, userId);

        UserRepresentation user = getKeycloakUser(userId);
        user.setEnabled(enabled);

        updateUser(userId, user);
    }

    /**
     * Verify user email
     */
    public void verifyEmail(String userId) {
        log.info("Verifying email for user: {}", userId);

        UserRepresentation user = getKeycloakUser(userId);
        user.setEmailVerified(true);

        updateUser(userId, user);
    }

    /**
     * Get all users (paginated)
     */
    public List<UserDTO> getAllUsers(int first, int max) {
        log.debug("Fetching users from Keycloak: first={}, max={}", first, max);

        List<UserRepresentation> users = realmResource.users().list(first, max);
        return userMapper.toDTOList(users);
    }

    /**
     * Search users by query
     */
    public List<UserDTO> searchUsers(String query, int first, int max) {
        log.debug("Searching users in Keycloak: query={}", query);

        List<UserRepresentation> users = realmResource.users().search(query, first, max);
        return userMapper.toDTOList(users);
    }

    private UserRepresentation getKeycloakUser(String userId) {
        try {
            return realmResource.users().get(userId).toRepresentation();
        } catch (NotFoundException e) {
            throw new ResourceNotFoundException("User", userId);
        }
    }

    private String extractUserIdFromLocation(String path) {
        return path.substring(path.lastIndexOf('/') + 1);
    }
}
