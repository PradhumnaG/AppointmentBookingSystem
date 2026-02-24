package com.appointment.notification.dto;

import com.appointment.notification.model.Notification;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.time.LocalDateTime;

public class NotificationDtos {

    @Data
    public static class SendNotificationRequest {
        @NotNull  private Long   userId;
        @NotBlank private String type;
        private String subject;
        @NotBlank private String message;
    }

    @Data @Builder @AllArgsConstructor @NoArgsConstructor
    public static class NotificationResponse {
        private Long                         id;
        private Long                         userId;
        private Notification.NotificationType type;
        private String                       subject;
        private String                       message;
        private boolean                      sent;
        private LocalDateTime                sentAt;
        private LocalDateTime                createdAt;
    }
}
