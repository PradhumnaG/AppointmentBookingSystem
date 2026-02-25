package com.appointment.doctor.dto;

import jakarta.validation.constraints.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public class DoctorDtos {

    @Data
    public static class CreateDoctorRequest {
        @NotNull  private Long      userId;
        @NotBlank private String    name;
        @NotBlank private String    email;
        private String    phone;
        @NotBlank private String    specialization;
        private String    qualification;
        @Min(0)   private int       experience;
        @DecimalMin("0.0") private BigDecimal consultationFee;
    }

    @Data
    public static class UpdateDoctorRequest {
        private String     specialization;
        private String     qualification;
        private int        experience;
        private BigDecimal consultationFee;
        private Boolean    available;
    }

    @Data @Builder @AllArgsConstructor @NoArgsConstructor
    public static class DoctorResponse {
        private Long       id;
        private Long       userId;
        private String     name;
        private String     email;
        private String     phone;
        private String     specialization;
        private String     qualification;
        private int        experience;
        private BigDecimal consultationFee;
        private boolean    available;
    }

    @Data
    public static class CreateSlotRequest {
        @NotNull private Long      doctorId;
        @NotNull private LocalDate slotDate;
        @NotNull private LocalTime startTime;
        @NotNull private LocalTime endTime;
    }

    @Data
    public static class CreateSlotsRangeRequest {
        @NotNull private Long      doctorId;
        @NotNull private LocalDate fromDate;
        @NotNull private LocalDate toDate;
        @NotNull private LocalTime startTime;
        @NotNull private LocalTime endTime;
        @Min(15)  private int      slotDurationMinutes;
    }

    @Data @Builder @AllArgsConstructor @NoArgsConstructor
    public static class SlotResponse {
        private Long      id;
        private Long      doctorId;
        private LocalDate slotDate;
        private LocalTime startTime;
        private LocalTime endTime;
        private boolean   booked;
    }

    @Data @Builder @AllArgsConstructor @NoArgsConstructor
    public static class DoctorWithSlotsResponse {
        private DoctorResponse     doctor;
        private List<SlotResponse> availableSlots;
    }
}
