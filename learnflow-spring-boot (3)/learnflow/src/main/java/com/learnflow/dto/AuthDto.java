package com.learnflow.dto;

import com.learnflow.model.User;
import lombok.Data;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public class AuthDto {

    @Data
    public static class RegisterRequest {
        @NotBlank private String name;
        @Email @NotBlank private String email;
        @NotBlank private String password;
        private User.Role role = User.Role.STUDENT;
    }

    @Data
    public static class LoginRequest {
        @Email @NotBlank private String email;
        @NotBlank private String password;
    }

    @Data
    public static class AuthResponse {
        private Long id;
        private String name;
        private String email;
        private String role;

        public AuthResponse(User user) {
            this.id    = user.getId();
            this.name  = user.getName();
            this.email = user.getEmail();
            this.role  = user.getRole().name();
        }
    }
}
