package com.corpcards.modules.notifications.service;

import com.corpcards.modules.notifications.dto.NotificationDtos;
import com.corpcards.modules.notifications.entity.Notification;
import com.corpcards.modules.notifications.repository.NotificationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class NotificationService {

    private final NotificationRepository notifRepo;

    @Async
    public void send(Long userId, String message, Notification.NotificationCategory category,
                     Long referenceId, String referenceType) {
        try {
            Notification n = Notification.builder()
                    .userId(userId).message(message).category(category)
                    .referenceId(referenceId).referenceType(referenceType).build();
            notifRepo.save(n);
            log.debug("Notification sent to user {}: {}", userId, message);
        } catch (Exception e) {
            log.error("Failed to send notification: {}", e.getMessage());
        }
    }

    @Transactional(readOnly = true)
    public Page<NotificationDtos.NotificationResponse> getForUser(Long userId, Pageable pageable) {
        return notifRepo.findByUserIdAndDeletedFalse(userId, pageable).map(this::toResponse);
    }

    @Transactional(readOnly = true)
    public Page<NotificationDtos.NotificationResponse> getUnreadForUser(Long userId, Pageable pageable) {
        return notifRepo.findByUserIdAndStatusAndDeletedFalse(userId, Notification.NotificationStatus.UNREAD, pageable)
                .map(this::toResponse);
    }

    @Transactional(readOnly = true)
    public NotificationDtos.UnreadCountResponse getUnreadCount(Long userId) {
        return new NotificationDtos.UnreadCountResponse(
                notifRepo.countByUserIdAndStatusAndDeletedFalse(userId, Notification.NotificationStatus.UNREAD));
    }

    @Transactional
    public void markRead(Long notifId, Long userId) {
        notifRepo.findById(notifId).ifPresent(n -> {
            if (n.getUserId().equals(userId)) {
                n.setStatus(Notification.NotificationStatus.READ);
                notifRepo.save(n);
            }
        });
    }

    @Transactional
    public void markAllRead(Long userId) {
        notifRepo.findByUserIdAndStatusAndDeletedFalse(userId, Notification.NotificationStatus.UNREAD,
                Pageable.unpaged()).forEach(n -> {
            n.setStatus(Notification.NotificationStatus.READ);
            notifRepo.save(n);
        });
    }

    private NotificationDtos.NotificationResponse toResponse(Notification n) {
        NotificationDtos.NotificationResponse r = new NotificationDtos.NotificationResponse();
        r.setNotificationId(n.getNotificationId());
        r.setUserId(n.getUserId());
        r.setMessage(n.getMessage());
        r.setCategory(n.getCategory().name());
        r.setStatus(n.getStatus().name());
        r.setCreatedDate(n.getCreatedDate() != null ? n.getCreatedDate().toString() : null);
        r.setReferenceId(n.getReferenceId());
        r.setReferenceType(n.getReferenceType());
        return r;
    }
}
