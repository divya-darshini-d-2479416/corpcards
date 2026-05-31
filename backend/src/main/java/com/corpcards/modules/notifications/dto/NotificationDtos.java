package com.corpcards.modules.notifications.dto;

import com.corpcards.modules.notifications.entity.Notification;
import lombok.Data;

public class NotificationDtos {

    @Data
    public static class NotificationResponse {
        private Long notificationId;
        private Long userId;
        private String message;
        private String category;
        private String status;
        private String createdDate;
        private Long referenceId;
        private String referenceType;
    }

    @Data
    public static class UnreadCountResponse {
        private Long count;
        public UnreadCountResponse(Long count) { this.count = count; }
    }
}
