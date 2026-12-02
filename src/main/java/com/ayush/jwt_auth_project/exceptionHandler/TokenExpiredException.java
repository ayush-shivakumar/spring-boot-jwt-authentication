package com.ayush.jwt_auth_project.exceptionHandler;

public class TokenExpiredException extends JWTTokenException {

    public TokenExpiredException(String message){
        super(message);
    }


}
