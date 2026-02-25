package com.appointment.booking.repository;

import com.appointment.booking.model.Appointment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AppointmentRepository extends JpaRepository<Appointment, Long> {

    // idx_patient covers this
    List<Appointment> findByPatientIdOrderByCreatedAtDesc(Long patientId);

    // idx_doctor covers this
    List<Appointment> findByDoctorIdOrderByCreatedAtDesc(Long doctorId);

    // idx_status covers this
    List<Appointment> findByStatus(Appointment.Status status);

    List<Appointment> findByPatientIdAndStatus(Long patientId, Appointment.Status status);

    boolean existsBySlotId(Long slotId);
}
