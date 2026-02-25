package com.appointment.user.dto;

import com.appointment.user.model.User;
import jakarta.validation.constraints.*;
import lombok.*;

public class AuthDtos {

    // ── Register ────────────────────────────────────────────────────
    @Data
    public static class RegisterRequest {
        @NotBlank(message = "Name is required")
        private String name;

        @Email(message = "Valid email required")
        @NotBlank
        private String email;

        @NotBlank
        @Size(min = 8, message = "Password must be at least 8 characters")
        private String password;

        private String phone;

        @NotNull
        private User.Role role;
    }

    // ── Login ───────────────────────────────────────────────────────
    @Data
    public static class LoginRequest {
        @Email @NotBlank private String email;
        @NotBlank          private String password;
    }

    // ── Auth Response ───────────────────────────────────────────────
    @Data @Builder @AllArgsConstructor @NoArgsConstructor
    public static class AuthResponse {
        private String accessToken;
        private String tokenType;
        private Long   userId;
        private String name;
        private String email;
        private String role;
    }

    // ── User Profile ────────────────────────────────────────────────
    @Data @Builder @AllArgsConstructor @NoArgsConstructor
    public static class UserProfile {
        private Long   id;
        private String name;
        private String email;
        private String phone;
        private String role;
    }

    // ── Update Profile ──────────────────────────────────────────────
    @Data
    public static class UpdateProfileRequest {
        private String name;
        private String phone;
    }

    // ── Change Password ─────────────────────────────────────────────
    @Data
    public static class ChangePasswordRequest {
        @NotBlank private String currentPassword;
        @NotBlank @Size(min = 8) private String newPassword;
    }
}
