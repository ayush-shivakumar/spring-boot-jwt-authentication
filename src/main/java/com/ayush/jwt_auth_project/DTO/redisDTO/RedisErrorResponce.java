package com.ayush.jwt_auth_project.DTO.redisDTO;

public record RedisErrorResponce(
        String message,
        Throwable cause
){}
