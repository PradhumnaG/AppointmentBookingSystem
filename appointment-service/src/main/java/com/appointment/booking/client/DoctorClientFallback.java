package com.appointment.booking.client;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class DoctorClientFallback implements DoctorClient {

    @Override
    public ResponseEntity<Void> bookSlot(Long slotId) {
        log.error("DoctorService unavailable — could not book slot {}", slotId);
        throw new RuntimeException("Doctor service is currently unavailable. Please try again later.");
    }

    @Override
    public ResponseEntity<Void> releaseSlot(Long slotId) {
        log.error("DoctorService unavailable — could not release slot {}", slotId);
        // Best-effort: silent fail on release
        return ResponseEntity.ok().build();
    }
}
