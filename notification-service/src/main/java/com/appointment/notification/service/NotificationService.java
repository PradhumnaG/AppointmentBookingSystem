package com.appointment.notification.service;

import com.appointment.notification.dto.NotificationDtos.*;
import com.appointment.notification.model.Notification;
import com.appointment.notification.repository.NotificationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final JavaMailSender         mailSender;

    // ── Send Notification ───────────────────────────────────────────
    @Transactional
    public NotificationResponse send(SendNotificationRequest req) {
        Notification.NotificationType type = Notification.NotificationType.valueOf(req.getType());

        Notification notification = Notification.builder()
                .userId(req.getUserId())
                .type(type)
                .subject(req.getSubject())
                .message(req.getMessage())
                .sent(false)
                .build();

        Notification saved = notificationRepository.save(notification);

        // Attempt delivery immediately
        if (type == Notification.NotificationType.EMAIL) {
            trySendEmail(saved);
        }
        // SMS / PUSH delivery would be handled by external provider (Twilio, FCM, etc.)

        return toResponse(notificationRepository.save(saved));
    }

    // ── Get by User ─────────────────────────────────────────────────
    public List<NotificationResponse> getUserNotifications(Long userId) {
        return notificationRepository.findByUserIdOrderByCreatedAtDesc(userId)
                .stream().map(this::toResponse).collect(Collectors.toList());
    }

    // ── Retry failed notifications every 5 minutes ──────────────────
    @Scheduled(fixedDelay = 300_000)
    @Transactional
    public void retryFailed() {
        List<Notification> pending = notificationRepository.findBySentFalseOrderByCreatedAtAsc();
        if (!pending.isEmpty()) {
            log.info("Retrying {} unsent notifications", pending.size());
            for (Notification n : pending) {
                if (n.getType() == Notification.NotificationType.EMAIL) {
                    trySendEmail(n);
                    notificationRepository.save(n);
                }
            }
        }
    }

    // ── Email delivery ───────────────────────────────────────────────
    private void trySendEmail(Notification n) {
        try {
            SimpleMailMessage msg = new SimpleMailMessage();
            msg.setTo("user-" + n.getUserId() + "@clinic.local"); // resolved by user-service in prod
            msg.setSubject(n.getSubject() != null ? n.getSubject() : "Appointment Notification");
            msg.setText(n.getMessage());
            mailSender.send(msg);

            n.setSent(true);
            n.setSentAt(LocalDateTime.now());
            log.info("Email sent: notificationId={} userId={}", n.getId(), n.getUserId());
        } catch (Exception e) {
            log.error("Email send failed: notificationId={} error={}", n.getId(), e.getMessage());
        }
    }

    private NotificationResponse toResponse(Notification n) {
        return NotificationResponse.builder()
                .id(n.getId()).userId(n.getUserId()).type(n.getType())
                .subject(n.getSubject()).message(n.getMessage())
                .sent(n.isSent()).sentAt(n.getSentAt()).createdAt(n.getCreatedAt())
                .build();
    }
}
