package com.appointment.user.service;

import com.appointment.user.dto.AuthDtos.*;
import com.appointment.user.model.User;
import com.appointment.user.repository.UserRepository;
import com.appointment.user.security.JwtService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserService {

    private final UserRepository     userRepository;
    private final PasswordEncoder    passwordEncoder;
    private final JwtService         jwtService;
    private final AuthenticationManager authManager;

    // ── Register ────────────────────────────────────────────────────
    @Transactional
    public AuthResponse register(RegisterRequest req) {
        if (userRepository.existsByEmail(req.getEmail())) {
            throw new IllegalArgumentException("Email already registered: " + req.getEmail());
        }

        User user = User.builder()
                .name(req.getName())
                .email(req.getEmail())
                .password(passwordEncoder.encode(req.getPassword()))
                .phone(req.getPhone())
                .role(req.getRole())
                .build();

        User saved = userRepository.save(user);
        String token = jwtService.generateToken(saved);

        log.info("New user registered: {} [{}]", saved.getEmail(), saved.getRole());
        return buildAuthResponse(saved, token);
    }

    // ── Login ───────────────────────────────────────────────────────
    public AuthResponse login(LoginRequest req) {
        authManager.authenticate(
            new UsernamePasswordAuthenticationToken(req.getEmail(), req.getPassword()));

        User user  = findByEmail(req.getEmail());
        String token = jwtService.generateToken(user);

        log.info("User logged in: {}", user.getEmail());
        return buildAuthResponse(user, token);
    }

    // ── Get Profile (cached) ────────────────────────────────────────
    @Cacheable(value = "users", key = "#id")
    public UserProfile getUserById(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + id));
        return toProfile(user);
    }

    // ── Update Profile ──────────────────────────────────────────────
    @Transactional
    @CacheEvict(value = "users", key = "#id")
    public UserProfile updateProfile(Long id, UpdateProfileRequest req) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + id));

        if (req.getName()  != null) user.setName(req.getName());
        if (req.getPhone() != null) user.setPhone(req.getPhone());

        return toProfile(userRepository.save(user));
    }

    // ── Change Password ─────────────────────────────────────────────
    @Transactional
    public void changePassword(Long id, ChangePasswordRequest req) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + id));

        if (!passwordEncoder.matches(req.getCurrentPassword(), user.getPassword())) {
            throw new IllegalArgumentException("Current password is incorrect");
        }
        user.setPassword(passwordEncoder.encode(req.getNewPassword()));
        userRepository.save(user);
    }

    // ── Admin: list all users ───────────────────────────────────────
    @Cacheable(value = "allUsers")
    public List<UserProfile> getAllUsers() {
        return userRepository.findAll()
                .stream().map(this::toProfile)
                .collect(Collectors.toList());
    }

    // ── Helpers ─────────────────────────────────────────────────────
    private User findByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + email));
    }

    private AuthResponse buildAuthResponse(User user, String token) {
        return AuthResponse.builder()
                .accessToken(token)
                .tokenType("Bearer")
                .userId(user.getId())
                .name(user.getName())
                .email(user.getEmail())
                .role(user.getRole().name())
                .build();
    }

    private UserProfile toProfile(User u) {
        return UserProfile.builder()
                .id(u.getId())
                .name(u.getName())
                .email(u.getEmail())
                .phone(u.getPhone())
                .role(u.getRole().name())
                .build();
    }
}
