package com.ayush.jwt_auth_project.exceptionHandler;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalException  {


    @ExceptionHandler(EmailAlreadyExistException.class)
    public ResponseEntity<String> userNameAlreadyExist(EmailAlreadyExistException ex){
        return new ResponseEntity<>(ex.getMessage(),HttpStatus.NOT_ACCEPTABLE);
    }

    @ExceptionHandler(EmailNotFoundException.class)
    public ResponseEntity<String> userNameNotFoundException(EmailNotFoundException ex){
        return new ResponseEntity<>(ex.getMessage(),HttpStatus.NOT_ACCEPTABLE);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String,String>> MethodArgumentNotValidException(MethodArgumentNotValidException ex){

        Map<String,String> errors=new HashMap<>();

        ex.getBindingResult()
                .getFieldErrors()
                .forEach(error ->
                    errors.put(error.getField(),error.getDefaultMessage())
                );

        return new ResponseEntity<>(errors,HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(JWTTokenException.class)
    public ResponseEntity<String> tokenExpiredException(JWTTokenException ex){
        return new ResponseEntity<>(ex.getMessage(),HttpStatus.FORBIDDEN);
    }


    @ExceptionHandler(RedisException.class)
    public ResponseEntity redisException(RedisException ex){
        String message = ex.getMessage();

        // If the message came from a Lua script validation failure -> 400 Bad Request
        boolean isClientError = message != null && (
                message.contains("session expired") ||
                        message.contains("already used") ||
                        message.contains("revoked") ||
                        message.contains("no longer exists")
        );

        HttpStatus status = isClientError ? HttpStatus.BAD_REQUEST : HttpStatus.INTERNAL_SERVER_ERROR;

        Map<String, Object> body = Map.of(
                "timestamp", Instant.now(),
                "status", status.value(),
                "error", isClientError ? "Bad Request" : "Internal Server Error",
                "message", message
        );

        return ResponseEntity.status(status).body(body);
    }

    @ExceptionHandler(SessionNotFoundException.class)
    public ResponseEntity<String> sessionNotFound(SessionNotFoundException ex) {
        return new ResponseEntity<>(ex.getMessage(), HttpStatus.UNAUTHORIZED);
    }

    @ExceptionHandler(TooManyRequestException.class)
    public ResponseEntity<String> tooManyRequest(TooManyRequestException ex) {
        return new ResponseEntity<>(ex.getMessage(), HttpStatus.TOO_MANY_REQUESTS);
    }

    @ExceptionHandler(IncorrectPasswordException.class)
    public ResponseEntity<String> IncorrectPasswordException(IncorrectPasswordException ex){
        return new ResponseEntity<>(ex.getMessage(),HttpStatus.BAD_REQUEST);
    }
}

