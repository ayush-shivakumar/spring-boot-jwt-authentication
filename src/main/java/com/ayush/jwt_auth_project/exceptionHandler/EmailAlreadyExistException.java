package com.ayush.jwt_auth_project.exceptionHandler;

public class EmailAlreadyExistException extends RuntimeException{
    public EmailAlreadyExistException(String msg){
        super(msg);
    }
}
