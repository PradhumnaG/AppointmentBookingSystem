package com.appointment.booking.service;

import com.appointment.booking.client.DoctorClient;
import com.appointment.booking.client.NotificationClient;
import com.appointment.booking.dto.AppointmentDtos.*;
import com.appointment.booking.model.Appointment;
import com.appointment.booking.repository.AppointmentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class AppointmentService {

    private final AppointmentRepository appointmentRepository;
    private final DoctorClient          doctorClient;
    private final NotificationClient    notificationClient;

    // ── Book Appointment ────────────────────────────────────────────
    @Transactional
    @CacheEvict(value = {"patientAppointments", "doctorAppointments"}, allEntries = true)
    public AppointmentResponse book(Long patientId, BookRequest req) {
        if (appointmentRepository.existsBySlotId(req.getSlotId())) {
            throw new IllegalStateException("Slot is already booked: " + req.getSlotId());
        }

        // 1. Reserve slot in doctor-service
        doctorClient.bookSlot(req.getSlotId());

        // 2. Persist appointment
        Appointment appt = Appointment.builder()
                .patientId(patientId)
                .doctorId(req.getDoctorId())
                .slotId(req.getSlotId())
                .reason(req.getReason())
                .status(Appointment.Status.CONFIRMED)
                .build();

        Appointment saved = appointmentRepository.save(appt);
        log.info("Appointment booked: id={} patient={} doctor={}", saved.getId(), patientId, req.getDoctorId());

        // 3. Notify patient asynchronously (best-effort)
        notificationClient.sendNotification(NotifyRequest.builder()
                .userId(patientId)
                .type("EMAIL")
                .subject("Appointment Confirmed")
                .message("Your appointment #" + saved.getId() + " is confirmed.")
                .build());

        return toResponse(saved);
    }

    // ── Get Patient Appointments (cached) ───────────────────────────
    @Cacheable(value = "patientAppointments", key = "#patientId")
    public List<AppointmentResponse> getPatientAppointments(Long patientId) {
        return appointmentRepository.findByPatientIdOrderByCreatedAtDesc(patientId)
                .stream().map(this::toResponse).collect(Collectors.toList());
    }

    // ── Get Doctor Appointments (cached) ────────────────────────────
    @Cacheable(value = "doctorAppointments", key = "#doctorId")
    public List<AppointmentResponse> getDoctorAppointments(Long doctorId) {
        return appointmentRepository.findByDoctorIdOrderByCreatedAtDesc(doctorId)
                .stream().map(this::toResponse).collect(Collectors.toList());
    }

    // ── Get by ID ────────────────────────────────────────────────────
    public AppointmentResponse getById(Long id) {
        return toResponse(findById(id));
    }

    // ── Update Status (confirm/complete/cancel) ──────────────────────
    @Transactional
    @CacheEvict(value = {"patientAppointments", "doctorAppointments"}, allEntries = true)
    public AppointmentResponse updateStatus(Long id, UpdateStatusRequest req, Long requesterId, String requesterRole) {
        Appointment appt = findById(id);

        // Only the patient can cancel their own, doctors/admins can confirm or complete
        if (req.getStatus() == Appointment.Status.CANCELLED) {
            if (!appt.getPatientId().equals(requesterId) && !requesterRole.equals("ADMIN")) {
                throw new SecurityException("Only the patient or admin can cancel an appointment");
            }
            // Release the slot back
            doctorClient.releaseSlot(appt.getSlotId());
        }

        appt.setStatus(req.getStatus());
        if (req.getNotes() != null) appt.setNotes(req.getNotes());

        Appointment updated = appointmentRepository.save(appt);

        // Notify patient of status change
        notificationClient.sendNotification(NotifyRequest.builder()
                .userId(appt.getPatientId())
                .type("EMAIL")
                .subject("Appointment Status Updated")
                .message("Your appointment #" + id + " is now " + req.getStatus())
                .build());

        return toResponse(updated);
    }

    // ── Admin: get all by status ────────────────────────────────────
    public List<AppointmentResponse> getByStatus(Appointment.Status status) {
        return appointmentRepository.findByStatus(status)
                .stream().map(this::toResponse).collect(Collectors.toList());
    }

    // ── Helpers ─────────────────────────────────────────────────────
    private Appointment findById(Long id) {
        return appointmentRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Appointment not found: " + id));
    }

    private AppointmentResponse toResponse(Appointment a) {
        return AppointmentResponse.builder()
                .id(a.getId()).patientId(a.getPatientId())
                .doctorId(a.getDoctorId()).slotId(a.getSlotId())
                .status(a.getStatus()).reason(a.getReason()).notes(a.getNotes())
                .createdAt(a.getCreatedAt()).updatedAt(a.getUpdatedAt())
                .build();
    }
}
