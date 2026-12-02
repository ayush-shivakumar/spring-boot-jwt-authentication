package com.ayush.jwt_auth_project.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Table(name = "users")

public class Users {

    public Users(String userName,String email,String userPassword,LocalDateTime createdAt,LocalDateTime updatedAt,Boolean isActive){
        this.userName=userName;
        this.email=email;
        this.userPassword=userPassword;
        this.createdAt=createdAt;
        this.updatedAt=updatedAt;
        this.isActive=isActive;
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "user_name", nullable = false)
    private String userName;

    @Column( nullable = false,unique = true)
    private String email;

    @Column(name = "user_password",nullable = false)
    private String userPassword;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @Column(name = "is_active", nullable = false)
    private Boolean isActive;

}
