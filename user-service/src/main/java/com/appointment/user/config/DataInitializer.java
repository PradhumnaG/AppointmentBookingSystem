package com.appointment.user.config;

import com.appointment.user.model.User;
import com.appointment.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * Seeds default users on first startup (idempotent — checks existence first).
 *
 * Default credentials:
 *   admin@clinic.com   / Admin@123
 *   doctor@clinic.com  / Doctor@123
 *   patient@clinic.com / Patient@123
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        seed("Admin",        "admin@clinic.com",   "Admin@123",   User.Role.ADMIN,   "9000000000");
        seed("Dr. Priya S.", "doctor@clinic.com",  "Doctor@123",  User.Role.DOCTOR,  "9111111111");
        seed("John Patient", "patient@clinic.com", "Patient@123", User.Role.PATIENT, "9222222222");
    }

    private void seed(String name, String email, String raw, User.Role role, String phone) {
        if (!userRepository.existsByEmail(email)) {
            userRepository.save(User.builder()
                    .name(name).email(email)
                    .password(passwordEncoder.encode(raw))
                    .role(role).phone(phone).build());
            log.info("Seeded: {} [{}]", email, role);
        }
    }
}
