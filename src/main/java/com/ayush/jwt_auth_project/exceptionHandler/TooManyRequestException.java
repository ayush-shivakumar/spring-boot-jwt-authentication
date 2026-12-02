package com.ayush.jwt_auth_project.exceptionHandler;

public class TooManyRequestException extends RuntimeException {

    public TooManyRequestException(String msg){
        super(msg);
    }
}
