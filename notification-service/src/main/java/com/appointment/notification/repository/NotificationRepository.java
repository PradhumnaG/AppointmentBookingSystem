package com.appointment.notification.repository;

import com.appointment.notification.model.Notification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface NotificationRepository extends JpaRepository<Notification, Long> {
    // idx_user_sent covers this query
    List<Notification> findByUserIdOrderByCreatedAtDesc(Long userId);
    List<Notification> findBySentFalseOrderByCreatedAtAsc();
}
