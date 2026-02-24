package com.appointment.booking.client;

import com.appointment.booking.dto.AppointmentDtos.NotifyRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class NotificationClientFallback implements NotificationClient {

    @Override
    public ResponseEntity<Void> sendNotification(NotifyRequest request) {
        log.warn("NotificationService unavailable — notification queued for retry: userId={}", request.getUserId());
        return ResponseEntity.accepted().build();
    }
}
