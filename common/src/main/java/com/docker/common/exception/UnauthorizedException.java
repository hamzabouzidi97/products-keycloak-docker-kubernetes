package com.docker.common.exception;

public class UnauthorizedException extends BusinessException{

    public UnauthorizedException(String message) {
        super("UNAUTHORIZED", message);
    }

    public UnauthorizedException() {
        super("UNAUTHORIZED", "You are not authorized to access this resource");
    }
}
