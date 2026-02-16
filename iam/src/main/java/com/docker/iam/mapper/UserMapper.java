package com.docker.iam.mapper;

import com.docker.common.dto.UserDTO;
import com.docker.iam.entity.UserProfile;
import org.keycloak.representations.idm.UserRepresentation;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Collections;
import java.util.List;

@Component
public class UserMapper {

    public UserDTO toDTO(UserRepresentation keycloakUser) {
        if (keycloakUser == null) {
            return null;
        }

        return UserDTO.builder()
                .id(keycloakUser.getId())
                .username(keycloakUser.getUsername())
                .email(keycloakUser.getEmail())
                .firstName(keycloakUser.getFirstName())
                .lastName(keycloakUser.getLastName())
                .emailVerified(keycloakUser.isEmailVerified())
                .createdAt(convertTimestamp(keycloakUser.getCreatedTimestamp()))
                .build();
    }

    public UserDTO toDTO(UserProfile userProfile) {
        if (userProfile == null) {
            return null;
        }

        return UserDTO.builder()
                .id(userProfile.getKeycloakUserId())
                .username(userProfile.getUsername())
                .email(userProfile.getEmail())
                .firstName(userProfile.getFirstName())
                .lastName(userProfile.getLastName())
                .emailVerified(userProfile.isEmailVerified())
                .authProvider(userProfile.getAuthProvider())
                .createdAt(userProfile.getCreatedAt())
                .build();
    }

    public UserDTO toDTO(UserRepresentation keycloakUser, UserProfile userProfile) {
        UserDTO dto = toDTO(keycloakUser);

        if (userProfile != null) {
            dto.setPhoneNumber(userProfile.getPhoneNumber());
            dto.setAuthProvider(userProfile.getAuthProvider());
            dto.setCreatedAt(userProfile.getCreatedAt());
        }

        return dto;
    }

    public UserRepresentation toKeycloakUser(UserProfile userProfile) {
        if (userProfile == null) {
            return null;
        }

        UserRepresentation keycloakUser = new UserRepresentation();
        keycloakUser.setId(userProfile.getKeycloakUserId());
        keycloakUser.setUsername(userProfile.getUsername());
        keycloakUser.setEmail(userProfile.getEmail());
        keycloakUser.setFirstName(userProfile.getFirstName());
        keycloakUser.setLastName(userProfile.getLastName());
        keycloakUser.setEnabled(userProfile.isEnabled());
        keycloakUser.setEmailVerified(userProfile.isEmailVerified());

        return keycloakUser;
    }

    public List<UserDTO> toDTOList(List<UserRepresentation> keycloakUsers) {
        if (keycloakUsers == null) {
            return Collections.emptyList();
        }

        return keycloakUsers.stream()
                .map(this::toDTO)
                .toList();
    }



    private LocalDateTime convertTimestamp(Long timestamp) {
        if (timestamp == null) {
            return null;
        }

        return LocalDateTime.ofInstant(
                java.time.Instant.ofEpochMilli(timestamp),
                ZoneId.systemDefault()
        );
    }
}
