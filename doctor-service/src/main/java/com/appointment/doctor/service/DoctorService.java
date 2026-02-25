package com.appointment.doctor.service;

import com.appointment.doctor.dto.DoctorDtos.*;
import com.appointment.doctor.model.Doctor;
import com.appointment.doctor.model.TimeSlot;
import com.appointment.doctor.repository.DoctorRepository;
import com.appointment.doctor.repository.TimeSlotRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class DoctorService {

    private final DoctorRepository   doctorRepository;
    private final TimeSlotRepository timeSlotRepository;

    // ── Create Doctor Profile ───────────────────────────────────────
    @Transactional
    @CacheEvict(value = {"doctors", "availableDoctors", "specializations"}, allEntries = true)
    public DoctorResponse createDoctor(CreateDoctorRequest req) {
        if (doctorRepository.existsByUserId(req.getUserId())) {
            throw new IllegalArgumentException("Doctor profile already exists for user: " + req.getUserId());
        }
        Doctor doctor = Doctor.builder()
                .userId(req.getUserId())
                .name(req.getName())
                .email(req.getEmail())
                .phone(req.getPhone())
                .specialization(req.getSpecialization())
                .qualification(req.getQualification())
                .experience(req.getExperience())
                .consultationFee(req.getConsultationFee())
                .available(true)
                .build();
        return toResponse(doctorRepository.save(doctor));
    }

    // ── Get Doctor (cached 10min via Redis) ─────────────────────────
    @Cacheable(value = "doctors", key = "#id")
    public DoctorResponse getDoctorById(Long id) {
        return toResponse(findById(id));
    }

    // ── Get All Available Doctors (cached) ──────────────────────────
    @Cacheable(value = "availableDoctors")
    public List<DoctorResponse> getAvailableDoctors() {
        return doctorRepository.findByAvailableTrue()
                .stream().map(this::toResponse).collect(Collectors.toList());
    }

    // ── Filter by Specialization (cached) ───────────────────────────
    @Cacheable(value = "doctorsBySpec", key = "#specialization")
    public List<DoctorResponse> getDoctorsBySpecialization(String specialization) {
        return doctorRepository.findBySpecializationIgnoreCaseAndAvailableTrue(specialization)
                .stream().map(this::toResponse).collect(Collectors.toList());
    }

    // ── All specializations (cached) ────────────────────────────────
    @Cacheable(value = "specializations")
    public List<String> getSpecializations() {
        return doctorRepository.findAllSpecializations();
    }

    // ── Update Doctor ────────────────────────────────────────────────
    @Transactional
    @CacheEvict(value = {"doctors", "availableDoctors", "doctorsBySpec", "specializations"}, allEntries = true)
    public DoctorResponse updateDoctor(Long id, UpdateDoctorRequest req) {
        Doctor doctor = findById(id);
        if (req.getSpecialization()  != null) doctor.setSpecialization(req.getSpecialization());
        if (req.getQualification()   != null) doctor.setQualification(req.getQualification());
        if (req.getConsultationFee() != null) doctor.setConsultationFee(req.getConsultationFee());
        if (req.getAvailable()       != null) doctor.setAvailable(req.getAvailable());
        if (req.getExperience()      > 0)     doctor.setExperience(req.getExperience());
        return toResponse(doctorRepository.save(doctor));
    }

    // ── Create Single Slot ──────────────────────────────────────────
    @Transactional
    @CacheEvict(value = "slots", key = "#req.doctorId")
    public SlotResponse createSlot(CreateSlotRequest req) {
        TimeSlot slot = TimeSlot.builder()
                .doctorId(req.getDoctorId())
                .slotDate(req.getSlotDate())
                .startTime(req.getStartTime())
                .endTime(req.getEndTime())
                .booked(false)
                .build();
        return toSlotResponse(timeSlotRepository.save(slot));
    }

    // ── Bulk generate slots for date range ──────────────────────────
    @Transactional
    @CacheEvict(value = "slots", key = "#req.doctorId")
    public List<SlotResponse> generateSlots(CreateSlotsRangeRequest req) {
        List<TimeSlot> slots = new ArrayList<>();
        LocalDate date = req.getFromDate();
        while (!date.isAfter(req.getToDate())) {
            LocalTime start = req.getStartTime();
            while (start.plusMinutes(req.getSlotDurationMinutes()).compareTo(req.getEndTime()) <= 0) {
                LocalTime end = start.plusMinutes(req.getSlotDurationMinutes());
                slots.add(TimeSlot.builder()
                        .doctorId(req.getDoctorId())
                        .slotDate(date)
                        .startTime(start)
                        .endTime(end)
                        .booked(false)
                        .build());
                start = end;
            }
            date = date.plusDays(1);
        }
        return timeSlotRepository.saveAll(slots)
                .stream().map(this::toSlotResponse).collect(Collectors.toList());
    }

    // ── Get Available Slots for a date (cached) ─────────────────────
    @Cacheable(value = "slots", key = "#doctorId + '_' + #date")
    public List<SlotResponse> getAvailableSlots(Long doctorId, LocalDate date) {
        return timeSlotRepository
                .findByDoctorIdAndSlotDateAndBookedFalseOrderByStartTime(doctorId, date)
                .stream().map(this::toSlotResponse).collect(Collectors.toList());
    }

    // ── Mark slot booked (called by appointment-service) ────────────
    @Transactional
    @CacheEvict(value = "slots", allEntries = true)
    public void markSlotBooked(Long slotId) {
        if (timeSlotRepository.markAsBooked(slotId) == 0) {
            throw new NoSuchElementException("Slot not found: " + slotId);
        }
    }

    // ── Release slot (on appointment cancel) ────────────────────────
    @Transactional
    @CacheEvict(value = "slots", allEntries = true)
    public void releaseSlot(Long slotId) {
        timeSlotRepository.markAsAvailable(slotId);
    }

    // ── Helpers ─────────────────────────────────────────────────────
    private Doctor findById(Long id) {
        return doctorRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Doctor not found: " + id));
    }

    private DoctorResponse toResponse(Doctor d) {
        return DoctorResponse.builder()
                .id(d.getId()).userId(d.getUserId())
                .name(d.getName()).email(d.getEmail()).phone(d.getPhone())
                .specialization(d.getSpecialization()).qualification(d.getQualification())
                .experience(d.getExperience()).consultationFee(d.getConsultationFee())
                .available(d.isAvailable())
                .build();
    }

    private SlotResponse toSlotResponse(TimeSlot s) {
        return SlotResponse.builder()
                .id(s.getId()).doctorId(s.getDoctorId())
                .slotDate(s.getSlotDate()).startTime(s.getStartTime()).endTime(s.getEndTime())
                .booked(s.isBooked())
                .build();
    }
}
