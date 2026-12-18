package com.aquasentinel.reporter.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.aquasentinel.reporter.dto.FeedbackRequest;
import com.aquasentinel.reporter.entity.Feedback;
import com.aquasentinel.reporter.entity.User;
import com.aquasentinel.reporter.entity.WaterIssue;
import com.aquasentinel.reporter.entity.WorkOrder;
import com.aquasentinel.reporter.repository.FeedbackRepository;
import com.aquasentinel.reporter.repository.UserRepository;
import com.aquasentinel.reporter.repository.WaterIssueRepository;
import com.aquasentinel.reporter.repository.WorkOrderRepository;

@Service
public class FeedbackService {

    private final FeedbackRepository feedbackRepository;
    private final WorkOrderRepository workOrderRepository;
    private final WaterIssueRepository issueRepository;
    private final UserRepository userRepository;

    public FeedbackService(
            FeedbackRepository feedbackRepository,
            WorkOrderRepository workOrderRepository,
            WaterIssueRepository issueRepository,
            UserRepository userRepository) {

        this.feedbackRepository = feedbackRepository;
        this.workOrderRepository = workOrderRepository;
        this.issueRepository = issueRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public Feedback submitFeedback(FeedbackRequest request) {

        if (request.getRating() == null
                || request.getRating() < 1
                || request.getRating() > 5) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Rating must be between 1 and 5");
        }

        User reporter = userRepository.findById(request.getReporterId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Reporter not found"));

        if (!"REPORTER".equalsIgnoreCase(reporter.getRole())) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN, "Only reporters can submit feedback");
        }

        WorkOrder workOrder = workOrderRepository.findById(request.getWorkOrderId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Work order not found"));

        if (!"RESOLVED".equalsIgnoreCase(workOrder.getStatus())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Feedback can only be submitted for resolved complaints");
        }

        WaterIssue issue = issueRepository.findById(workOrder.getIssueId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Complaint not found"));

        if (!issue.getReporterId().equals(request.getReporterId())) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You cannot submit feedback for another reporter's complaint");
        }

        if (feedbackRepository.existsByWorkOrderId(request.getWorkOrderId())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Feedback has already been submitted for this work order");
        }

        Feedback feedback = new Feedback();

        feedback.setWorkOrderId(workOrder.getId());
        feedback.setIssueId(issue.getId());
        feedback.setReporterId(request.getReporterId());
        feedback.setRating(request.getRating());
        feedback.setComments(request.getComments());
        feedback.setCreatedAt(LocalDateTime.now());

        return feedbackRepository.save(feedback);
    }

    public List<Feedback> getReporterFeedback(Long reporterId) {

        return feedbackRepository.findByReporterId(reporterId);
    }
}