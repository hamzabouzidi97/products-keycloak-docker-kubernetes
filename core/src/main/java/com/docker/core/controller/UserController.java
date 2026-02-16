package com.docker.core.controller;


import com.docker.common.dto.UserDTO;
import com.docker.common.dto.request.RegisterRequest;
import com.docker.common.dto.response.ApiResponse;
import com.docker.core.client.IamServiceClient;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
@Slf4j
public class UserController {

    private final IamServiceClient iamServiceClient;


    @PostMapping("/register")
    public ResponseEntity<ApiResponse<Map<String, Object>>> registerUser(
            @Valid @RequestBody RegisterRequest request) {

        log.info("Core received registration request for username: {}", request.getUsername());

        try {
            // Step 1: Core calls IAM service
            log.info("Core calling IAM service to register user...");
            ApiResponse<UserDTO> iamResponse = iamServiceClient.registerUser(request);

            // Step 2: IAM calls Keycloak (happens inside IAM service)
            // Step 3: Response flows back

            log.info("User registered successfully via service chain");

            // Build response showing the flow
            Map<String, Object> result = new HashMap<>();
            result.put("flow", "Core → IAM → Keycloak");
            result.put("step1", "Core received request");
            result.put("step2", "Core called IAM service");
            result.put("step3", "IAM called Keycloak");
            result.put("step4", "User created in Keycloak");
            result.put("user", iamResponse.getData());

            return ResponseEntity
                    .status(HttpStatus.CREATED)
                    .body(ApiResponse.success("User registered via service chain", result));

        } catch (Exception e) {
            log.error("Registration failed in service chain", e);

            Map<String, Object> error = new HashMap<>();
            error.put("flow", "Core → IAM → Keycloak");
            error.put("failed_at", "Service communication");
            error.put("error", e.getMessage());

            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Registration failed: " + e.getMessage()));
        }
    }

}
