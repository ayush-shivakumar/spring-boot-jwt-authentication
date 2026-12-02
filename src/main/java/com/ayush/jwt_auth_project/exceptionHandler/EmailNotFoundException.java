package com.ayush.jwt_auth_project.exceptionHandler;

public class EmailNotFoundException extends RuntimeException{
    public EmailNotFoundException(String msg){
        super(msg);
    }
}
