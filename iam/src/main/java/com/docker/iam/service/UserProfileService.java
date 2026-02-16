package com.docker.iam.service;

import com.docker.common.dto.UserDTO;
import com.docker.common.exception.ResourceNotFoundException;
import com.docker.iam.entity.UserProfile;
import com.docker.iam.mapper.UserMapper;
import com.docker.iam.repository.UserProfileRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserProfileService {

    private final UserProfileRepository userProfileRepository;
    private final UserMapper userMapper;


    /**
     * Create user profile in local database
     */
    @Transactional
    public UserProfile createProfile(UserDTO userDTO, String authProvider) {
        log.info("Creating user profile for Keycloak user: {}", userDTO.getId());

        UserProfile profile = UserProfile.builder()
                .keycloakUserId(userDTO.getId())
                .username(userDTO.getUsername())
                .email(userDTO.getEmail())
                .firstName(userDTO.getFirstName())
                .lastName(userDTO.getLastName())
                .authProvider(authProvider)
                .emailVerified(userDTO.isEmailVerified())
                .build();

        UserProfile saved = userProfileRepository.save(profile);
        log.info("User profile created with ID: {}", saved.getId());

        return saved;
    }

    /**
     * Get user profile by Keycloak user ID
     */
    public UserProfile getProfileByKeycloakId(String keycloakUserId) {
        return userProfileRepository.findByKeycloakUserId(keycloakUserId)
                .orElseThrow(() -> new ResourceNotFoundException("UserProfile", keycloakUserId));
    }

    @Transactional
    public UserProfile updateProfile(String keycloakUserId, UserProfile updates) {
        log.info("Updating user profile for Keycloak user: {}", keycloakUserId);

        UserProfile existing = getProfileByKeycloakId(keycloakUserId);

        // Update fields
        if (updates.getUsername() != null) {
            existing.setUsername(updates.getUsername());
        }
        if (updates.getEmail() != null) {
            existing.setEmail(updates.getEmail());
        }
        if (updates.getFirstName() != null) {
            existing.setFirstName(updates.getFirstName());
        }
        if (updates.getLastName() != null) {
            existing.setLastName(updates.getLastName());
        }
        if (updates.getPhoneNumber() != null) {
            existing.setPhoneNumber(updates.getPhoneNumber());
        }
        if (updates.getProfilePictureUrl() != null) {
            existing.setProfilePictureUrl(updates.getProfilePictureUrl());
        }

        UserProfile saved = userProfileRepository.save(existing);
        log.info("User profile updated for: {}", keycloakUserId);

        return saved;
    }

    @Transactional
    public void deleteProfile(String keycloakUserId) {
        log.info("Deleting user profile for Keycloak user: {}", keycloakUserId);

        UserProfile profile = getProfileByKeycloakId(keycloakUserId);
        userProfileRepository.delete(profile);

        log.info("User profile deleted for: {}", keycloakUserId);
    }
}
