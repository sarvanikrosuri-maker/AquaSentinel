package com.aquasentinel.reporter.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.aquasentinel.reporter.entity.Feedback;

public interface FeedbackRepository extends JpaRepository<Feedback, Long> {

    boolean existsByWorkOrderId(Long workOrderId);

    List<Feedback> findByReporterId(Long reporterId);

    List<Feedback> findAllByOrderByCreatedAtDesc();
}