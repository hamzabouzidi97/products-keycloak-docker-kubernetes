package com.docker.iam.config;


import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@Data
@Validated
@ConfigurationProperties(prefix = "keycloak")
public class KeycloakProperties {

    @NotBlank(message = "Keycloak server URL is required")
    private String serverUrl;

    @NotBlank(message = "Keycloak realm is required")
    private String realm;

    @NotBlank(message = "Keycloak admin client ID is required")
    private String adminClientId;

    @NotBlank(message = "Keycloak admin client secret is required")
    private String adminClientSecret;

    // For token endpoint (login)
    private String tokenClientId;
    private String tokenClientSecret;
}
