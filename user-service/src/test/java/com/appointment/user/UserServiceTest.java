package com.appointment.user;

import com.appointment.user.dto.AuthDtos.*;
import com.appointment.user.model.User;
import com.appointment.user.repository.UserRepository;
import com.appointment.user.security.JwtService;
import com.appointment.user.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock UserRepository     userRepository;
    @Mock PasswordEncoder    passwordEncoder;
    @Mock JwtService         jwtService;
    @Mock AuthenticationManager authManager;

    @InjectMocks UserService userService;

    private User sampleUser;

    @BeforeEach
    void setUp() {
        sampleUser = User.builder()
                .id(1L)
                .name("Test User")
                .email("test@example.com")
                .password("encoded-pass")
                .role(User.Role.PATIENT)
                .build();
    }

    @Test
    void register_success() {
        RegisterRequest req = new RegisterRequest();
        req.setName("Test User");
        req.setEmail("test@example.com");
        req.setPassword("password123");
        req.setRole(User.Role.PATIENT);

        when(userRepository.existsByEmail(anyString())).thenReturn(false);
        when(passwordEncoder.encode(anyString())).thenReturn("encoded-pass");
        when(userRepository.save(any())).thenReturn(sampleUser);
        when(jwtService.generateToken(any())).thenReturn("jwt-token");

        AuthResponse response = userService.register(req);

        assertThat(response.getEmail()).isEqualTo("test@example.com");
        assertThat(response.getAccessToken()).isEqualTo("jwt-token");
        assertThat(response.getRole()).isEqualTo("PATIENT");
        verify(userRepository).save(any(User.class));
    }

    @Test
    void register_duplicateEmail_throwsException() {
        RegisterRequest req = new RegisterRequest();
        req.setEmail("existing@example.com");

        when(userRepository.existsByEmail("existing@example.com")).thenReturn(true);

        assertThatThrownBy(() -> userService.register(req))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Email already registered");
    }

    @Test
    void getUserById_cached_returnsProfile() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(sampleUser));

        UserProfile profile = userService.getUserById(1L);

        assertThat(profile.getId()).isEqualTo(1L);
        assertThat(profile.getName()).isEqualTo("Test User");
        assertThat(profile.getRole()).isEqualTo("PATIENT");
    }

    @Test
    void changePassword_incorrectCurrent_throwsException() {
        ChangePasswordRequest req = new ChangePasswordRequest();
        req.setCurrentPassword("wrongPassword");
        req.setNewPassword("newPassword123");

        when(userRepository.findById(1L)).thenReturn(Optional.of(sampleUser));
        when(passwordEncoder.matches("wrongPassword", "encoded-pass")).thenReturn(false);

        assertThatThrownBy(() -> userService.changePassword(1L, req))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Current password is incorrect");
    }
}
