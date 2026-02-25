package com.appointment.booking.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;

/**
 * Feign client for doctor-service — marks/releases slots.
 * Service name must match spring.application.name in doctor-service.
 */
@FeignClient(name = "doctor-service", fallback = DoctorClientFallback.class)
public interface DoctorClient {

    @PutMapping("/api/doctors/slots/{slotId}/book")
    ResponseEntity<Void> bookSlot(@PathVariable Long slotId);

    @PutMapping("/api/doctors/slots/{slotId}/release")
    ResponseEntity<Void> releaseSlot(@PathVariable Long slotId);
}
