package com.ayush.jwt_auth_project.exceptionHandler;

public class IncorrectPasswordException extends RuntimeException {
    public IncorrectPasswordException(String message) {
        super(message);
    }
}
