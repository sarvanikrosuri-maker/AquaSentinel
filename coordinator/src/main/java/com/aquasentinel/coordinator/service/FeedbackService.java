package com.aquasentinel.coordinator.service;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import org.springframework.web.server.ResponseStatusException;

import com.aquasentinel.coordinator.entity.Feedback;
import com.aquasentinel.coordinator.entity.WorkOrder;
import com.aquasentinel.coordinator.entity.WaterIssue;

import com.aquasentinel.coordinator.repository.FeedbackRepository;
import com.aquasentinel.coordinator.repository.WorkOrderRepository;
import com.aquasentinel.coordinator.repository.WaterIssueRepository;

@Service
public class FeedbackService {

    private final FeedbackRepository feedbackRepository;
    private final WorkOrderRepository workOrderRepository;
    private final WaterIssueRepository waterIssueRepository;

    public FeedbackService(
            FeedbackRepository feedbackRepository,
            WorkOrderRepository workOrderRepository,
            WaterIssueRepository waterIssueRepository) {

        this.feedbackRepository = feedbackRepository;
        this.workOrderRepository = workOrderRepository;
        this.waterIssueRepository = waterIssueRepository;
    }

    public Feedback submitFeedback(Feedback feedback) {

        if (feedback.getRating() == null ||
                feedback.getRating() < 1 ||
                feedback.getRating() > 5) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Rating must be between 1 and 5");
        }

        if (feedback.getWorkOrderId() == null ||
                feedback.getReporterId() == null) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Work order ID and reporter ID are required");
        }

        WorkOrder workOrder = workOrderRepository
                .findById(feedback.getWorkOrderId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Work order not found"));

        if (!"RESOLVED".equalsIgnoreCase(workOrder.getStatus())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Feedback can only be submitted after work is resolved");
        }

        WaterIssue issue = waterIssueRepository
                .findById(workOrder.getIssueId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Issue not found"));

        if (!feedback.getReporterId().equals(issue.getReporterId())) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Only the original reporter can submit feedback");
        }
        feedback.setIssueId(issue.getId());

        if (feedbackRepository.existsByWorkOrderId(feedback.getWorkOrderId())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Feedback already submitted for this work order");
        }

        return feedbackRepository.save(feedback);
    }

    public List<Feedback> getAllFeedback() {
        return feedbackRepository.findAllByOrderByCreatedAtDesc();
    }

    public List<Feedback> getReporterFeedback(Long reporterId) {
        return feedbackRepository.findByReporterId(reporterId);
    }
}