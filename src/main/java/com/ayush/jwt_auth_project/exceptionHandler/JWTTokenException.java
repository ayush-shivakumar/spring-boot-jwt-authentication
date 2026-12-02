package com.ayush.jwt_auth_project.exceptionHandler;

public class JWTTokenException extends RuntimeException{

    public JWTTokenException(String message) {
        super(message);
    }
}
