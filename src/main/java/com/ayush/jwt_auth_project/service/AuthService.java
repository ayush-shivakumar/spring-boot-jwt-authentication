package com.ayush.jwt_auth_project.service;

import com.ayush.jwt_auth_project.DTO.authDTO.LoginRequest;
import com.ayush.jwt_auth_project.DTO.authDTO.PasswordChangeRequest;
import com.ayush.jwt_auth_project.DTO.authDTO.UserProjection;
import com.ayush.jwt_auth_project.exceptionHandler.DbException;
import com.ayush.jwt_auth_project.exceptionHandler.EmailNotFoundException;
import com.ayush.jwt_auth_project.exceptionHandler.IncorrectPasswordException;
import com.ayush.jwt_auth_project.exceptionHandler.RedisException;
import com.ayush.jwt_auth_project.repository.UserRepository;
import com.ayush.jwt_auth_project.securityConfig.JWTUtil;
import io.jsonwebtoken.Claims;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;


@Service
@Slf4j
public class AuthService {

    private final UserRepository repo;
    private final PasswordEncoder encoder;
    private final JWTUtil jwtUtil;
    private StringRedisTemplate redisTemplate;
    public AuthService(UserRepository repo, @Qualifier("Encoder") PasswordEncoder encoder, JWTUtil jwtUtil, StringRedisTemplate redisTemplate){
        this.repo=repo;
        this.encoder=encoder;
        this.jwtUtil=jwtUtil;
        this.redisTemplate=redisTemplate;
    }

    public ResponseEntity<?> login(LoginRequest loginRequest) {

        UserProjection user;

        try {
            user = repo.findByEmail(loginRequest.email());
            if(user==null){
                throw new EmailNotFoundException("email not found");
            }
        } catch (DbException ex) {
            log.error("Database failure while retrieving email during login.", ex);
            throw ex;
        }

        boolean matches = encoder.matches(
                loginRequest.password(),
                user.getPassword()
        );

        if (!matches) {
            return ResponseEntity
                    .status(HttpStatus.UNAUTHORIZED)
                    .body("Invalid password");
        }

        return jwtUtil.generateAccessTokenAndRefreshToken(
                loginRequest,
                user.getId()
        );
    }

    public ResponseEntity<String > logout(String accessToken) {
        Claims claims=jwtUtil.extractClaims(accessToken);


       try{
           if(redisTemplate.delete((String) claims.get("sessionId"))) {
               return new ResponseEntity<>("logout successfully", HttpStatus.OK);
           }
       }catch (RedisException ex){
           throw new RedisException(ex.getCause());
       }

       return new ResponseEntity<>("some thing went wrong",HttpStatus.INTERNAL_SERVER_ERROR);
    }

    public ResponseEntity<String> changePassword(PasswordChangeRequest passwordChangeRequest) {
        UserProjection user=repo.findByEmail(passwordChangeRequest.email());

        if(user==null){
            throw new EmailNotFoundException("email not found");
        }

        if(!encoder.matches(passwordChangeRequest.password(),user.getPassword())){
            throw new IncorrectPasswordException("in-correct password");
        }

        if(repo.updatePassword(passwordChangeRequest.email(),encoder.encode(passwordChangeRequest.newPassword()))==1){
            return new ResponseEntity<>("password updated",HttpStatus.OK);
        }


        return new ResponseEntity<>("something went wrong",HttpStatus.INTERNAL_SERVER_ERROR);

    }
}
