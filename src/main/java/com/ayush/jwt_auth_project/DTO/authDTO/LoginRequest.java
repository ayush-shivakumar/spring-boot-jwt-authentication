package com.ayush.jwt_auth_project.DTO.authDTO;


import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record LoginRequest(

        @NotBlank(message = "Email is required")
        @Email(message = "Please provide a valid email address")
        String email,

        @NotBlank(message = "password can't be blank")
        @Size(min = 6,max =15,message = "password must be b/w 6 to 15 letters")

        @Pattern(
                regexp = "^(?=.*[0-9])(?=.*[!@#$%^&*()_+=\\-{}\\[\\]:;\"'<>,.?/]).+$",
                message = "Password must contain at least one number and one special character"
        )
        String password

) { }
