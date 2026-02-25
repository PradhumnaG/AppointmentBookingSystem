package com.appointment.doctor.model;

import jakarta.persistence.*;
import lombok.*;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "doctors")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Doctor implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false, unique = true)
    private Long userId;

    // Denormalized for read performance (avoid cross-service join)
    private String name;
    private String email;
    private String phone;

    @Column(nullable = false)
    private String specialization;

    private String qualification;
    private int    experience;

    @Column(name = "consultation_fee")
    private BigDecimal consultationFee;

    @Builder.Default
    private boolean available = true;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() { createdAt = LocalDateTime.now(); }
}
