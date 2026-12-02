package com.ayush.jwt_auth_project.exceptionHandler;

public class DbException extends RuntimeException {
    public DbException(String message) {
        super(message);
    }
}
