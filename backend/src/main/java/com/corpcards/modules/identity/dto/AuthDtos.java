package com.corpcards.modules.identity.dto;

import com.corpcards.modules.identity.entity.User;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

public class AuthDtos {

    @Data
    public static class LoginRequest {
        @Email @NotBlank
        private String email;
        @NotBlank @Size(min = 6)
        private String password;
    }

    @Data
    public static class RegisterRequest {
        @NotBlank @Size(max = 150)
        private String name;
        @Email @NotBlank
        private String email;
        @NotBlank @Size(min = 6, max = 100)
        private String password;
        @Size(max = 20)
        private String phone;
        private User.UserRole role;
    }

    @Data
    public static class AuthResponse {
        private String accessToken;
        private String refreshToken;
        private String tokenType = "Bearer";
        private Long userId;
        private String name;
        private String email;
        private String role;

        public AuthResponse(String accessToken, String refreshToken, Long userId, String name, String email, String role) {
            this.accessToken = accessToken;
            this.refreshToken = refreshToken;
            this.userId = userId;
            this.name = name;
            this.email = email;
            this.role = role;
        }
    }

    @Data
    public static class UserResponse {
        private Long userId;
        private String name;
        private String email;
        private String phone;
        private String role;
        private String status;
        private String createdAt;
        private String updatedAt;
    }

    @Data
    public static class UpdateUserRequest {
        @Size(max = 150)
        private String name;
        @Size(max = 20)
        private String phone;
        private User.UserStatus status;
    }

    @Data
    public static class ChangePasswordRequest {
        @NotBlank
        private String currentPassword;
        @NotBlank @Size(min = 6)
        private String newPassword;
    }
}
