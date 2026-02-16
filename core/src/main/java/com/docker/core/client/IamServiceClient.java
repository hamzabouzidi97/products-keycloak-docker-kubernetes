package com.docker.core.client;

import com.docker.common.dto.UserDTO;
import com.docker.common.dto.request.RegisterRequest;
import com.docker.common.dto.response.ApiResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(
        name = "iam-service",
        url = "${iam.service.url}")
public interface IamServiceClient {

    @PostMapping("/api/auth/register")
    ApiResponse<UserDTO> registerUser(@RequestBody RegisterRequest registerRequest);
}
