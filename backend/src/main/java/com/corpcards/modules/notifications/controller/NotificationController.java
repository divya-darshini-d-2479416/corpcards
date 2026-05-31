package com.corpcards.modules.notifications.controller;

import com.corpcards.common.response.ApiResponse;
import com.corpcards.common.response.PagedResponse;
import com.corpcards.modules.notifications.dto.NotificationDtos;
import com.corpcards.modules.notifications.service.NotificationService;
import com.corpcards.security.CustomUserDetails;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/notifications")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "11. Notifications & Alerts", description = "In-app notifications for card events, approvals, policy breaches")
public class NotificationController {

    private final NotificationService notificationService;

    @GetMapping
    @Operation(summary = "Get my notifications")
    public ResponseEntity<ApiResponse<PagedResponse<NotificationDtos.NotificationResponse>>> getAll(
            @AuthenticationPrincipal CustomUserDetails user,
            @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(ApiResponse.success(
                PagedResponse.from(notificationService.getForUser(user.getUserId(),
                        PageRequest.of(page, size, Sort.by("createdDate").descending())))));
    }

    @GetMapping("/unread")
    @Operation(summary = "Get my unread notifications")
    public ResponseEntity<ApiResponse<PagedResponse<NotificationDtos.NotificationResponse>>> getUnread(
            @AuthenticationPrincipal CustomUserDetails user,
            @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(ApiResponse.success(
                PagedResponse.from(notificationService.getUnreadForUser(user.getUserId(),
                        PageRequest.of(page, size, Sort.by("createdDate").descending())))));
    }

    @GetMapping("/unread/count")
    @Operation(summary = "Get unread notification count")
    public ResponseEntity<ApiResponse<NotificationDtos.UnreadCountResponse>> count(
            @AuthenticationPrincipal CustomUserDetails user) {
        return ResponseEntity.ok(ApiResponse.success(notificationService.getUnreadCount(user.getUserId())));
    }

    @PutMapping("/{id}/read")
    @Operation(summary = "Mark notification as read")
    public ResponseEntity<ApiResponse<Void>> markRead(
            @PathVariable Long id, @AuthenticationPrincipal CustomUserDetails user) {
        notificationService.markRead(id, user.getUserId());
        return ResponseEntity.ok(ApiResponse.success("Marked as read", null));
    }

    @PutMapping("/read-all")
    @Operation(summary = "Mark all notifications as read")
    public ResponseEntity<ApiResponse<Void>> markAllRead(@AuthenticationPrincipal CustomUserDetails user) {
        notificationService.markAllRead(user.getUserId());
        return ResponseEntity.ok(ApiResponse.success("All marked as read", null));
    }
}
