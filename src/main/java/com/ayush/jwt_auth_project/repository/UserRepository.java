package com.ayush.jwt_auth_project.repository;

import com.ayush.jwt_auth_project.DTO.authDTO.UserProjection;
import com.ayush.jwt_auth_project.model.Users;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.transaction.annotation.Transactional;



public interface UserRepository extends JpaRepository<Users,Long> {

    boolean existsByEmail(String email);

    @Query(value = """
            SELECT u.id AS id,
                   u.email AS email,
                   u.user_password AS password
            FROM users u
            WHERE u.email= :email 
""",nativeQuery = true)
    UserProjection findByEmail(String email);

    @Transactional
    @Modifying
    @Query(value = """
        UPDATE users u
        SET user_password= :newPassword
        WHERE u.email= :email
""",nativeQuery = true)
    int updatePassword(String email, String newPassword);
}
