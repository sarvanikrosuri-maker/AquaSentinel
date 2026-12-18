
package com.aquasentinel.reporter.controller;

import java.util.List;

import org.springframework.web.bind.annotation.*;

import com.aquasentinel.reporter.entity.Notification;
import com.aquasentinel.reporter.service.NotificationService;

@RestController
@RequestMapping("/api/reporter/notifications")
@CrossOrigin(origins = "*")
public class NotificationController {

    private final NotificationService notificationService;

    public NotificationController(
            NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @GetMapping("/{reporterId}")
    public List<Notification> getNotifications(
            @PathVariable Long reporterId) {

        return notificationService.getReporterNotifications(reporterId);
    }

    @PatchMapping("/{notificationId}/read")
    public Notification markAsRead(
            @PathVariable Long notificationId,
            @RequestParam Long reporterId) {

        return notificationService.markAsRead(notificationId, reporterId);
    }
}
