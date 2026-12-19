package com.aquasentinel.technician.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.aquasentinel.technician.entity.Notification;

public interface NotificationRepository extends JpaRepository<Notification, Long> {

}