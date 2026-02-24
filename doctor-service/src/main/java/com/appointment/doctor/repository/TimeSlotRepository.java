package com.appointment.doctor.repository;

import com.appointment.doctor.model.TimeSlot;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface TimeSlotRepository extends JpaRepository<TimeSlot, Long> {

    // Covered by composite index (doctor_id, slot_date)
    List<TimeSlot> findByDoctorIdAndSlotDateAndBookedFalseOrderByStartTime(
            Long doctorId, LocalDate slotDate);

    List<TimeSlot> findByDoctorIdAndSlotDateGreaterThanEqualAndBookedFalseOrderBySlotDateAscStartTimeAsc(
            Long doctorId, LocalDate fromDate);

    @Modifying
    @Query("UPDATE TimeSlot t SET t.booked = true WHERE t.id = :slotId")
    int markAsBooked(Long slotId);

    @Modifying
    @Query("UPDATE TimeSlot t SET t.booked = false WHERE t.id = :slotId")
    int markAsAvailable(Long slotId);
}
