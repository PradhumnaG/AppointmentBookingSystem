package com.appointment.booking.controller;

import com.appointment.booking.dto.AppointmentDtos.*;
import com.appointment.booking.model.Appointment;
import com.appointment.booking.service.AppointmentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/appointments")
@RequiredArgsConstructor
@Tag(name = "Appointments", description = "Book and manage appointments")
public class AppointmentController {

    private final AppointmentService appointmentService;

    @PostMapping
    @Operation(summary = "Book an appointment")
    public ResponseEntity<AppointmentResponse> book(
            @RequestHeader("X-Auth-UserId") Long patientId,
            @Valid @RequestBody BookRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(appointmentService.book(patientId, req));
    }

    @GetMapping("/my")
    @Operation(summary = "Get logged-in patient's appointments")
    public ResponseEntity<List<AppointmentResponse>> myAppointments(
            @RequestHeader("X-Auth-UserId") Long patientId) {
        return ResponseEntity.ok(appointmentService.getPatientAppointments(patientId));
    }

    @GetMapping("/doctor/{doctorId}")
    @Operation(summary = "Get all appointments for a doctor")
    public ResponseEntity<List<AppointmentResponse>> doctorAppointments(@PathVariable Long doctorId) {
        return ResponseEntity.ok(appointmentService.getDoctorAppointments(doctorId));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get appointment by ID")
    public ResponseEntity<AppointmentResponse> getById(@PathVariable Long id) {
        return ResponseEntity.ok(appointmentService.getById(id));
    }

    @PutMapping("/{id}/status")
    @Operation(summary = "Update appointment status")
    public ResponseEntity<AppointmentResponse> updateStatus(
            @PathVariable Long id,
            @Valid @RequestBody UpdateStatusRequest req,
            @RequestHeader("X-Auth-UserId") Long userId,
            @RequestHeader("X-Auth-Role")   String role) {
        return ResponseEntity.ok(appointmentService.updateStatus(id, req, userId, role));
    }

    @GetMapping("/status/{status}")
    @Operation(summary = "Admin: get appointments by status")
    public ResponseEntity<List<AppointmentResponse>> byStatus(
            @PathVariable Appointment.Status status) {
        return ResponseEntity.ok(appointmentService.getByStatus(status));
    }
}
