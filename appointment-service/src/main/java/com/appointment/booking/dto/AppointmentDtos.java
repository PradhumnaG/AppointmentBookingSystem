package com.appointment.booking.dto;

import com.appointment.booking.model.Appointment;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.time.LocalDateTime;

public class AppointmentDtos {

    @Data
    public static class BookRequest {
        @NotNull private Long   doctorId;
        @NotNull private Long   slotId;
        private String reason;
    }

    @Data @Builder @AllArgsConstructor @NoArgsConstructor
    public static class AppointmentResponse {
        private Long                id;
        private Long                patientId;
        private Long                doctorId;
        private Long                slotId;
        private Appointment.Status  status;
        private String              reason;
        private String              notes;
        private LocalDateTime       createdAt;
        private LocalDateTime       updatedAt;
    }

    @Data
    public static class UpdateStatusRequest {
        @NotNull private Appointment.Status status;
        private String notes;
    }

    @Data @Builder @AllArgsConstructor @NoArgsConstructor
    public static class NotifyRequest {
        private Long   userId;
        private String type;       // EMAIL / SMS
        private String subject;
        private String message;
    }
}
