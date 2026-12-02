package com.ayush.jwt_auth_project.controller;

import com.ayush.jwt_auth_project.DTO.JWTDTO.TokenResponse;
import com.ayush.jwt_auth_project.DTO.authDTO.LoginRequest;
import com.ayush.jwt_auth_project.DTO.authDTO.PasswordChangeRequest;
import com.ayush.jwt_auth_project.DTO.authDTO.SignUpRequest;
import com.ayush.jwt_auth_project.exceptionHandler.TooManyRequestException;
import com.ayush.jwt_auth_project.securityConfig.JWTUtil;
import com.ayush.jwt_auth_project.service.AuthService;
import com.ayush.jwt_auth_project.redis.RedisTokenBucketService;
import com.ayush.jwt_auth_project.service.SignUpService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
public class AuthenticationController {

    private final com.ayush.jwt_auth_project.service.SignUpService signUpService;
    private final AuthService authService;
    private final JWTUtil jwtUtil;
    private final RedisTokenBucketService redisTokenBucketService;
    public AuthenticationController(SignUpService signUpService, AuthService loginService , JWTUtil jwtUtil
            , RedisTokenBucketService redisTokenBucketService){

        this.signUpService=signUpService;
        this.authService =loginService;
        this.jwtUtil=jwtUtil;
        this.redisTokenBucketService=redisTokenBucketService;
    }


    @PostMapping("/signUp")
    public ResponseEntity<String> signUp(@RequestBody @Valid SignUpRequest signUpRequest){
        return signUpService.signUp(signUpRequest);
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody @Valid LoginRequest loginRequest){

        if(!redisTokenBucketService.allowRequestLUA(loginRequest.email())){

            throw new TooManyRequestException("you have requested so many times, try after some minutes");
        }
        return authService.login(loginRequest);
    }

    @PutMapping("/pass")
    public ResponseEntity<String> changePass(@RequestBody @Valid PasswordChangeRequest passwordChangeRequest){
        return authService.changePassword(passwordChangeRequest);
    }

    @PostMapping("/logout")
    public ResponseEntity<String> logout(Authentication auth){

        return authService.logout((String) auth.getPrincipal());
    }

    @PostMapping("/refresh")
    public ResponseEntity<TokenResponse> refreshToken(Authentication auth){

        return jwtUtil.validateRefreshToken((String) auth.getPrincipal());
    }

}
