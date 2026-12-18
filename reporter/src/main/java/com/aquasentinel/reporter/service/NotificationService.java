
package com.aquasentinel.reporter.service;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.aquasentinel.reporter.entity.Notification;
import com.aquasentinel.reporter.entity.User;
import com.aquasentinel.reporter.repository.NotificationRepository;
import com.aquasentinel.reporter.repository.UserRepository;

@Service
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final UserRepository userRepository;

    public NotificationService(
            NotificationRepository notificationRepository,
            UserRepository userRepository) {

        this.notificationRepository = notificationRepository;
        this.userRepository = userRepository;
    }

    public List<Notification> getReporterNotifications(Long reporterId) {

        User reporter = userRepository.findById(reporterId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Reporter not found"));

        if (!"REPORTER".equalsIgnoreCase(reporter.getRole())) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN, "User is not a reporter");
        }

        return notificationRepository
                .findByUserIdOrderByCreatedAtDesc(reporterId);
    }

    @Transactional
    public Notification markAsRead(Long notificationId, Long reporterId) {

        User reporter = userRepository.findById(reporterId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Reporter not found"));

        if (!"REPORTER".equalsIgnoreCase(reporter.getRole())) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN, "User is not a reporter");
        }

        Notification notification = notificationRepository
                .findByIdAndUserId(notificationId, reporterId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Notification not found"));

        notification.setRead(true);

        return notificationRepository.save(notification);
    }
}
