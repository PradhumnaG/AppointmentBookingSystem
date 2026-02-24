package com.appointment.doctor.controller;

import com.appointment.doctor.dto.DoctorDtos.*;
import com.appointment.doctor.service.DoctorService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/doctors")
@RequiredArgsConstructor
@Tag(name = "Doctors", description = "Doctor profile and slot management")
public class DoctorController {

    private final DoctorService doctorService;

    // ── Public endpoints ────────────────────────────────────────────

    @GetMapping("/public/available")
    @Operation(summary = "List all available doctors")
    public ResponseEntity<List<DoctorResponse>> getAvailable() {
        return ResponseEntity.ok(doctorService.getAvailableDoctors());
    }

    @GetMapping("/public/specializations")
    @Operation(summary = "List all specializations")
    public ResponseEntity<List<String>> getSpecializations() {
        return ResponseEntity.ok(doctorService.getSpecializations());
    }

    @GetMapping("/public/by-specialization")
    @Operation(summary = "Find doctors by specialization")
    public ResponseEntity<List<DoctorResponse>> bySpecialization(@RequestParam String specialization) {
        return ResponseEntity.ok(doctorService.getDoctorsBySpecialization(specialization));
    }

    @GetMapping("/public/{id}")
    @Operation(summary = "Get doctor by ID")
    public ResponseEntity<DoctorResponse> getDoctor(@PathVariable Long id) {
        return ResponseEntity.ok(doctorService.getDoctorById(id));
    }

    @GetMapping("/public/{doctorId}/slots")
    @Operation(summary = "Get available slots for a doctor on a date")
    public ResponseEntity<List<SlotResponse>> getSlots(
            @PathVariable Long doctorId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return ResponseEntity.ok(doctorService.getAvailableSlots(doctorId, date));
    }

    // ── Protected endpoints (require JWT from gateway) ──────────────

    @PostMapping
    @Operation(summary = "Create a doctor profile (Admin)")
    public ResponseEntity<DoctorResponse> createDoctor(@Valid @RequestBody CreateDoctorRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(doctorService.createDoctor(req));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update doctor profile")
    public ResponseEntity<DoctorResponse> updateDoctor(@PathVariable Long id,
                                                        @RequestBody UpdateDoctorRequest req) {
        return ResponseEntity.ok(doctorService.updateDoctor(id, req));
    }

    @PostMapping("/slots")
    @Operation(summary = "Create a single time slot")
    public ResponseEntity<SlotResponse> createSlot(@Valid @RequestBody CreateSlotRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(doctorService.createSlot(req));
    }

    @PostMapping("/slots/bulk")
    @Operation(summary = "Bulk generate time slots over a date range")
    public ResponseEntity<List<SlotResponse>> generateSlots(@Valid @RequestBody CreateSlotsRangeRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(doctorService.generateSlots(req));
    }

    // ── Internal endpoint called by appointment-service ─────────────
    @PutMapping("/slots/{slotId}/book")
    @Operation(summary = "Mark slot as booked (internal)")
    public ResponseEntity<Void> bookSlot(@PathVariable Long slotId) {
        doctorService.markSlotBooked(slotId);
        return ResponseEntity.ok().build();
    }

    @PutMapping("/slots/{slotId}/release")
    @Operation(summary = "Release a booked slot (internal)")
    public ResponseEntity<Void> releaseSlot(@PathVariable Long slotId) {
        doctorService.releaseSlot(slotId);
        return ResponseEntity.ok().build();
    }
}
