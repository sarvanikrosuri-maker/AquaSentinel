package com.aquasentinel.technician.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.aquasentinel.technician.dto.AssignmentResponse;
import com.aquasentinel.technician.dto.CompletionRequest;
import com.aquasentinel.technician.dto.ProgressRequest;
import com.aquasentinel.technician.dto.RejectRequest;
import com.aquasentinel.technician.entity.*;
import com.aquasentinel.technician.repository.*;

@Service
@Transactional
public class TechnicianService {

    private final UserRepository userRepository;
    private final WorkOrderRepository workOrderRepository;
    private final WaterIssueRepository waterIssueRepository;
    private final IssueEventRepository issueEventRepository;
    private final FeedbackRepository feedbackRepository;
    private final ResolutionRepository resolutionRepository;
    private final NotificationRepository notificationRepository;

    public TechnicianService(UserRepository userRepository,
            WorkOrderRepository workOrderRepository,
            WaterIssueRepository waterIssueRepository,
            IssueEventRepository issueEventRepository,
            FeedbackRepository feedbackRepository,
            ResolutionRepository resolutionRepository,
            NotificationRepository notificationRepository) {

        this.userRepository = userRepository;
        this.workOrderRepository = workOrderRepository;
        this.waterIssueRepository = waterIssueRepository;
        this.issueEventRepository = issueEventRepository;
        this.feedbackRepository = feedbackRepository;
        this.resolutionRepository = resolutionRepository;
        this.notificationRepository = notificationRepository;
    }

    private User getTechnician(String email) {
        User technician = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Technician not found"));

        if (!"TECHNICIAN".equalsIgnoreCase(technician.getRole())) {
            throw new RuntimeException("Technician access required");
        }

        return technician;
    }

    private WorkOrder getWorkOrder(Long workOrderId, Long technicianId) {
        WorkOrder workOrder = workOrderRepository.findById(workOrderId)
                .orElseThrow(() -> new RuntimeException("Work order not found"));

        if (!technicianId.equals(workOrder.getTechnicianId())) {
            throw new RuntimeException("You are not assigned to this work order");
        }

        return workOrder;
    }

    private void notifyUser(Long userId, Long issueId, String message) {
        notificationRepository.save(
                new Notification(userId, issueId, message, "WORK_UPDATE"));
    }

    public List<AssignmentResponse> getAssignments(String email) {

        User technician = getTechnician(email);

        return workOrderRepository.findByTechnicianId(technician.getUserId())
                .stream()
                .map(workOrder -> {
                    WaterIssue issue = waterIssueRepository
                            .findById(workOrder.getIssueId())
                            .orElseThrow(() ->
                                    new RuntimeException("Issue not found"));

                    return new AssignmentResponse(
                            workOrder.getId(),
                            issue.getId(),
                            workOrder.getStatus(),
                            workOrder.getDueAt(),
                            issue.getCategory(),
                            issue.getDescription(),
                            issue.getAddress(),
                            issue.getPriority(),
                            issue.getStatus()
                    );
                })
                .collect(Collectors.toList());
    }

    public String acceptAssignment(String email, Long workOrderId) {

        User technician = getTechnician(email);
        WorkOrder workOrder = getWorkOrder(
                workOrderId, technician.getUserId());

        if (!"ASSIGNED".equalsIgnoreCase(workOrder.getStatus())) {
            throw new RuntimeException("This assignment cannot be accepted");
        }

        workOrder.setStatus("ACCEPTED");
        workOrderRepository.save(workOrder);

        issueEventRepository.save(new IssueEvent(
                workOrder.getIssueId(),
                technician.getUserId(),
                "ASSIGNED",
                "ACCEPTED",
                "Technician accepted the assignment",
                LocalDateTime.now()
        ));

        notifyUser(workOrder.getAssignedBy(), workOrder.getIssueId(),
                "Technician " + technician.getName()
                + " accepted work order " + workOrderId);

        return "Assignment accepted successfully";
    }

    public String rejectAssignment(String email, Long workOrderId,
            RejectRequest request) {

        User technician = getTechnician(email);
        WorkOrder workOrder = getWorkOrder(
                workOrderId, technician.getUserId());

        if (!"ASSIGNED".equalsIgnoreCase(workOrder.getStatus())) {
            throw new RuntimeException("This assignment cannot be rejected");
        }

        if (request.getReason() == null || request.getReason().isBlank()) {
            throw new RuntimeException("Please provide a rejection reason");
        }

        workOrder.setStatus("REJECTED");
        workOrderRepository.save(workOrder);

        issueEventRepository.save(new IssueEvent(
                workOrder.getIssueId(),
                technician.getUserId(),
                "ASSIGNED",
                "REJECTED",
                request.getReason(),
                LocalDateTime.now()
        ));

        notifyUser(workOrder.getAssignedBy(), workOrder.getIssueId(),
                "Technician " + technician.getName()
                + " rejected work order " + workOrderId
                + ". Reason: " + request.getReason());

        return "Assignment rejected successfully";
    }

    public String updateProgress(String email, Long workOrderId,
            ProgressRequest request) {

        User technician = getTechnician(email);
        WorkOrder workOrder = getWorkOrder(
                workOrderId, technician.getUserId());

        if (!"ACCEPTED".equalsIgnoreCase(workOrder.getStatus())
                && !"IN_PROGRESS".equalsIgnoreCase(workOrder.getStatus())) {
            throw new RuntimeException(
                    "Accept the assignment before updating progress");
        }

        if (request.getNote() == null || request.getNote().isBlank()) {
            throw new RuntimeException("Please provide a progress update");
        }

        String oldStatus = workOrder.getStatus();

        workOrder.setStatus("IN_PROGRESS");
        workOrderRepository.save(workOrder);

        WaterIssue issue = waterIssueRepository
                .findById(workOrder.getIssueId())
                .orElseThrow(() -> new RuntimeException("Issue not found"));

        issueEventRepository.save(new IssueEvent(
                issue.getId(),
                technician.getUserId(),
                oldStatus,
                "IN_PROGRESS",
                request.getNote(),
                LocalDateTime.now()
        ));

        notifyUser(workOrder.getAssignedBy(), issue.getId(),
                "Progress update from " + technician.getName()
                + ": " + request.getNote());

        return "Progress updated successfully";
    }

    public String completeWork(String email, Long workOrderId,
            CompletionRequest request) {

        User technician = getTechnician(email);
        WorkOrder workOrder = getWorkOrder(
                workOrderId, technician.getUserId());

        if (!"IN_PROGRESS".equalsIgnoreCase(workOrder.getStatus())) {
            throw new RuntimeException(
                    "Work must be in progress before completion");
        }

        if (request.getRepairNotes() == null
                || request.getRepairNotes().isBlank()) {
            throw new RuntimeException("Please provide repair notes");
        }

        String oldStatus = workOrder.getStatus();

        workOrder.setStatus("RESOLVED");
        workOrderRepository.save(workOrder);

        WaterIssue issue = waterIssueRepository
                .findById(workOrder.getIssueId())
                .orElseThrow(() -> new RuntimeException("Issue not found"));

        issue.setStatus("RESOLVED");

        resolutionRepository.save(new Resolution(
                workOrderId,
                request.getRepairNotes(),
                LocalDateTime.now()
        ));

        issueEventRepository.save(new IssueEvent(
                issue.getId(),
                technician.getUserId(),
                oldStatus,
                "RESOLVED",
                request.getRepairNotes(),
                LocalDateTime.now()
        ));

        notifyUser(workOrder.getAssignedBy(), issue.getId(),
                "Technician " + technician.getName()
                + " completed work order " + workOrderId);

        notifyUser(issue.getReporterId(), issue.getId(),
                "Your reported water issue has been resolved.");

        return "Work completed successfully";
    }

    public List<Feedback> getFeedback(String email) {

        User technician = getTechnician(email);

        List<Long> workOrderIds = workOrderRepository
                .findByTechnicianId(technician.getUserId())
                .stream()
                .map(WorkOrder::getId)
                .collect(Collectors.toList());

        if (workOrderIds.isEmpty()) {
            return List.of();
        }

        return feedbackRepository.findByWorkOrderIdIn(workOrderIds);
    }
}