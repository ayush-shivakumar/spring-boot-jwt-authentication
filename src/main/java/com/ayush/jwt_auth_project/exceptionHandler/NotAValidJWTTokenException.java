package com.ayush.jwt_auth_project.exceptionHandler;

public class NotAValidJWTTokenException extends JWTTokenException {
    public NotAValidJWTTokenException(String message) {
        super(message);
    }
}
