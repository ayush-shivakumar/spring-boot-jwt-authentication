package com.ayush.jwt_auth_project.DTO.JWTDTO;

public record TokenResponse(
   String access,
   String refresh
) {}
