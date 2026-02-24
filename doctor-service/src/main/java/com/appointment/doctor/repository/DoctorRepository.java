package com.appointment.doctor.repository;

import com.appointment.doctor.model.Doctor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DoctorRepository extends JpaRepository<Doctor, Long> {

    Optional<Doctor> findByUserId(Long userId);

    // Indexed query on specialization
    List<Doctor> findBySpecializationIgnoreCaseAndAvailableTrue(String specialization);

    List<Doctor> findByAvailableTrue();

    @Query("SELECT DISTINCT d.specialization FROM Doctor d WHERE d.available = true ORDER BY d.specialization")
    List<String> findAllSpecializations();

    boolean existsByUserId(Long userId);
}
