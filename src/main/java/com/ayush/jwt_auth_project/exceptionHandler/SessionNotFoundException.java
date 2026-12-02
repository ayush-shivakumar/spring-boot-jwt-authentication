package com.ayush.jwt_auth_project.exceptionHandler;

public class SessionNotFoundException extends JWTTokenException {
    public SessionNotFoundException(String message) {
        super(message);
    }
}
