package com.docker.common.util;

import org.springframework.security.oauth2.jwt.Jwt;

import java.util.*;

public class JwtUtils {

    public static String getUserId(Jwt jwt) {
        return jwt.getSubject();
    }

    public static String getUsername(Jwt jwt) {
        String username = jwt.getClaim("preferred_username");
        return username != null ? username : jwt.getSubject();
    }

    public static String getEmail(Jwt jwt) {
        return jwt.getClaim("email");
    }

    public static String getFirstName(Jwt jwt) {
        return jwt.getClaim("given_name");
    }

    public static String getLastName(Jwt jwt) {
        return jwt.getClaim("family_name");
    }

    public static String getFullName(Jwt jwt) {
        return jwt.getClaim("name");
    }

    @SuppressWarnings("unchecked")
    public static List<String> getRealmRoles(Jwt jwt) {
        Map<String, Object> realmAccess = jwt.getClaim("realm_access");
        if (realmAccess != null && realmAccess.containsKey("roles")) {
            return new ArrayList<>((Collection<String>) realmAccess.get("roles"));
        }
        return Collections.emptyList();
    }

    @SuppressWarnings("unchecked")
    public static List<String> getClientRoles(Jwt jwt, String clientId) {
        Map<String, Object> resourceAccess = jwt.getClaim("resource_access");
        if (resourceAccess != null && resourceAccess.containsKey(clientId)) {
            Map<String, Object> client = (Map<String, Object>) resourceAccess.get(clientId);
            if (client.containsKey("roles")) {
                return new ArrayList<>((Collection<String>) client.get("roles"));
            }
        }
        return Collections.emptyList();
    }

    public static boolean hasRealmRole(Jwt jwt, String role) {
        return getRealmRoles(jwt).contains(role);
    }

    public static boolean hasClientRole(Jwt jwt, String clientId, String role) {
        return getClientRoles(jwt, clientId).contains(role);
    }

    public static String getIdentityProvider(Jwt jwt) {
        String provider = jwt.getClaim("identity_provider");
        return provider != null ? provider : "local";
    }

    public static boolean isEmailVerified(Jwt jwt) {
        Boolean verified = jwt.getClaim("email_verified");
        return verified != null && verified;
    }

    public static Date getExpirationTime(Jwt jwt) {
        return Date.from(jwt.getExpiresAt());
    }

    public static boolean isExpired(Jwt jwt) {
        return jwt.getExpiresAt().isBefore(java.time.Instant.now());
    }

    public static Map<String, Object> getAllClaims(Jwt jwt) {
        return jwt.getClaims();
    }
}
