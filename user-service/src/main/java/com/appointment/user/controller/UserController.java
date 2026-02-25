package com.appointment.user.controller;

import com.appointment.user.dto.AuthDtos.*;
import com.appointment.user.model.User;
import com.appointment.user.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
@Tag(name = "Users", description = "User profile management")
@SecurityRequirement(name = "bearerAuth")
public class UserController {

    private final UserService userService;

    @GetMapping("/profile")
    @Operation(summary = "Get own profile")
    public ResponseEntity<UserProfile> getProfile(@AuthenticationPrincipal User user) {
        return ResponseEntity.ok(userService.getUserById(user.getId()));
    }

    @PutMapping("/profile")
    @Operation(summary = "Update own profile")
    public ResponseEntity<UserProfile> updateProfile(@AuthenticationPrincipal User user,
                                                     @RequestBody UpdateProfileRequest req) {
        return ResponseEntity.ok(userService.updateProfile(user.getId(), req));
    }

    @PutMapping("/profile/password")
    @Operation(summary = "Change password")
    public ResponseEntity<String> changePassword(@AuthenticationPrincipal User user,
                                                 @Valid @RequestBody ChangePasswordRequest req) {
        userService.changePassword(user.getId(), req);
        return ResponseEntity.ok("Password updated successfully");
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get user by ID (Admin or self)")
    public ResponseEntity<UserProfile> getUser(@PathVariable Long id,
                                               @AuthenticationPrincipal User caller) {
        // Allow self-access or admin
        if (!caller.getId().equals(id) && caller.getRole() != User.Role.ADMIN) {
            return ResponseEntity.status(403).build();
        }
        return ResponseEntity.ok(userService.getUserById(id));
    }

    @GetMapping("/admin/all")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Admin: list all users")
    public ResponseEntity<List<UserProfile>> getAllUsers() {
        return ResponseEntity.ok(userService.getAllUsers());
    }
}
