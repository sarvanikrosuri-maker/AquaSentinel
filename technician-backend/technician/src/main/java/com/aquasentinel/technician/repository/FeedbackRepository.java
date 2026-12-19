package com.aquasentinel.technician.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.aquasentinel.technician.entity.Feedback;

public interface FeedbackRepository extends JpaRepository<Feedback, Long> {

    List<Feedback> findByWorkOrderId(Long workOrderId);

    List<Feedback> findByWorkOrderIdIn(List<Long> workOrderIds);
}