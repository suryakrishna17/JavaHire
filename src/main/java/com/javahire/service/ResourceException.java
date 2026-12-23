package com.javahire.service;

import org.springframework.http.HttpStatus;

public class ResourceException extends RuntimeException {

    private final HttpStatus status;

    public ResourceException(HttpStatus status, String message) {
        super(message);
        this.status = status;
    }

    public HttpStatus getStatus() {
        return status;
    }

    public static ResourceException notFound(String message) {
        return new ResourceException(HttpStatus.NOT_FOUND, message);
    }

    public static ResourceException badRequest(String message) {
        return new ResourceException(HttpStatus.BAD_REQUEST, message);
    }

    public static ResourceException conflict(String message) {
        return new ResourceException(HttpStatus.CONFLICT, message);
    }

    public static ResourceException forbidden(String message) {
        return new ResourceException(HttpStatus.FORBIDDEN, message);
    }
}
