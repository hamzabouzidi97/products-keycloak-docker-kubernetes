package com.docker.common.exception;

import lombok.Getter;

import java.util.Map;

@Getter
public class ValidationException extends BusinessException{

    private final Map<String, String> validationErrors;

    public ValidationException(String message, Map<String, String> validationErrors) {
        super("VALIDATION_ERROR", message);
        this.validationErrors = validationErrors;
    }

    public ValidationException(Map<String, String> validationErrors) {
        super("VALIDATION_ERROR", "Validation failed");
        this.validationErrors = validationErrors;
    }
}
