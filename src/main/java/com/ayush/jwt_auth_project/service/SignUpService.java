package com.ayush.jwt_auth_project.service;

import com.ayush.jwt_auth_project.DTO.authDTO.SignUpRequest;
import com.ayush.jwt_auth_project.exceptionHandler.EmailAlreadyExistException;
import com.ayush.jwt_auth_project.model.Users;
import com.ayush.jwt_auth_project.repository.UserRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Slf4j
@Service
public class SignUpService {

    private final UserRepository repo;
    private final BCryptPasswordEncoder encoder;
    public SignUpService(UserRepository repo, @Qualifier("Encoder") BCryptPasswordEncoder encoder){
        this.encoder=encoder;
        this.repo=repo;
    }

    public ResponseEntity<String> signUp(SignUpRequest signUpRequest) {

        if (repo.existsByEmail(signUpRequest.email())) {
            throw new EmailAlreadyExistException("email already exists");
        }

        Users user = new Users(signUpRequest.userName(),
                signUpRequest.email(),
                encoder.encode(signUpRequest.password()),
                LocalDateTime.now(),
                LocalDateTime.now(),
                true
                );

        Users saved = repo.save(user);


        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(saved.getUserName() + " saved successfully!");
    }


}
