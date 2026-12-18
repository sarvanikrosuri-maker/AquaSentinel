package com.aquasentinel.coordinator.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.aquasentinel.coordinator.dto.WorkOrderResponse;
import com.aquasentinel.coordinator.entity.User;
import com.aquasentinel.coordinator.entity.WaterIssue;
import com.aquasentinel.coordinator.entity.WorkOrder;
import com.aquasentinel.coordinator.entity.Resolution;
import com.aquasentinel.coordinator.entity.Notification;
import com.aquasentinel.coordinator.entity.IssueEvent;

import com.aquasentinel.coordinator.repository.UserRepository;
import com.aquasentinel.coordinator.repository.WaterIssueRepository;
import com.aquasentinel.coordinator.repository.WorkOrderRepository;
import com.aquasentinel.coordinator.repository.ResolutionRepository;
import com.aquasentinel.coordinator.repository.NotificationRepository;
import com.aquasentinel.coordinator.repository.IssueEventRepository;

@Service
public class WorkOrderService {

    private final UserRepository userRepository;
    private final WaterIssueRepository waterIssueRepository;
    private final WorkOrderRepository workOrderRepository;
    private final ResolutionRepository resolutionRepository;
    private final NotificationRepository notificationRepository;
    private final IssueEventRepository issueEventRepository;

    public WorkOrderService(
            UserRepository userRepository,
            WaterIssueRepository waterIssueRepository,
            WorkOrderRepository workOrderRepository,
            ResolutionRepository resolutionRepository,
            NotificationRepository notificationRepository,
            IssueEventRepository issueEventRepository) {

        this.userRepository = userRepository;
        this.waterIssueRepository = waterIssueRepository;
        this.workOrderRepository = workOrderRepository;
        this.resolutionRepository = resolutionRepository;
        this.notificationRepository = notificationRepository;
        this.issueEventRepository = issueEventRepository;
    }

    private void recordEvent(Long issueId, Long userId, String oldStatus,
                             String newStatus, String note) {

        IssueEvent event = new IssueEvent();
        event.setIssueId(issueId);
        event.setUserId(userId);
        event.setOldStatus(oldStatus);
        event.setNewStatus(newStatus);
        event.setNote(note);
        event.setAssignedTime(LocalDateTime.now());

        issueEventRepository.save(event);
    }

    @Transactional
    public WorkOrder assignIssue(Long issueId, Long technicianId, Long assignedBy) {

        WaterIssue issue = waterIssueRepository.findById(issueId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Issue not found"));

        if (!"APPROVED".equalsIgnoreCase(issue.getStatus())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Only approved issues can be assigned");
        }

        User technician = userRepository.findById(technicianId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Technician not found"));

        if (!"TECHNICIAN".equalsIgnoreCase(technician.getRole())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Selected user is not a technician");
        }

        boolean alreadyAssigned = workOrderRepository.existsByIssueIdAndStatusIn(
                issueId, List.of("ASSIGNED", "IN_PROGRESS", "RESOLVED"));

        if (alreadyAssigned) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Issue is already assigned");
        }

        String oldIssueStatus = issue.getStatus();

        WorkOrder workOrder = new WorkOrder();
        workOrder.setIssueId(issueId);
        workOrder.setTechnicianId(technicianId);
        workOrder.setAssignedBy(assignedBy);
        workOrder.setStatus("ASSIGNED");

        WorkOrder savedWorkOrder = workOrderRepository.save(workOrder);

        issue.setStatus("ASSIGNED");
        waterIssueRepository.save(issue);

        recordEvent(issueId, assignedBy, oldIssueStatus, "ASSIGNED",
                "Complaint assigned to technician ID: " + technicianId);

        return savedWorkOrder;
    }

    public List<WorkOrderResponse> getAllWorkOrders() {

        return workOrderRepository.findAllByOrderByIdDesc()
                .stream()
                .map(workOrder -> new WorkOrderResponse(
                        workOrder.getId(),
                        workOrder.getIssueId(),
                        workOrder.getTechnicianId(),
                        workOrder.getAssignedBy(),
                        workOrder.getDueAt(),
                        workOrder.getStatus()))
                .collect(Collectors.toList());
    }

    public List<WorkOrderResponse> getTechnicianWorkOrders(Long technicianId) {

        User technician = userRepository.findById(technicianId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Technician not found"));

        if (!"TECHNICIAN".equalsIgnoreCase(technician.getRole())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Selected user is not a technician");
        }

        return workOrderRepository.findByTechnicianId(technicianId)
                .stream()
                .map(workOrder -> new WorkOrderResponse(
                        workOrder.getId(),
                        workOrder.getIssueId(),
                        workOrder.getTechnicianId(),
                        workOrder.getAssignedBy(),
                        workOrder.getDueAt(),
                        workOrder.getStatus()))
                .collect(Collectors.toList());
    }

    @Transactional
    public WorkOrder updateWorkOrderStatus(
            Long workOrderId,
            Long technicianId,
            String newStatus,
            String repairNotes) {

        WorkOrder workOrder = workOrderRepository.findById(workOrderId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Work order not found"));

        User technician = userRepository.findById(technicianId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Technician not found"));

        if (!"TECHNICIAN".equalsIgnoreCase(technician.getRole())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "User is not a technician");
        }

        if (!workOrder.getTechnicianId().equals(technicianId)) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "This work order is not assigned to this technician");
        }

        if (!"IN_PROGRESS".equalsIgnoreCase(newStatus)
                && !"RESOLVED".equalsIgnoreCase(newStatus)) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Invalid work order status");
        }

        String currentStatus = workOrder.getStatus();

        if ("ASSIGNED".equalsIgnoreCase(currentStatus)
                && "IN_PROGRESS".equalsIgnoreCase(newStatus)) {

            WaterIssue issue = waterIssueRepository.findById(workOrder.getIssueId())
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.NOT_FOUND, "Original issue not found"));

            String oldIssueStatus = issue.getStatus();

            workOrder.setStatus("IN_PROGRESS");
            WorkOrder updatedWorkOrder = workOrderRepository.save(workOrder);

            issue.setStatus("IN_PROGRESS");
            waterIssueRepository.save(issue);

            recordEvent(issue.getId(), technicianId, oldIssueStatus,
                    "IN_PROGRESS", "Technician started working on the complaint");

            return updatedWorkOrder;

        } else if ("IN_PROGRESS".equalsIgnoreCase(currentStatus)
                && "RESOLVED".equalsIgnoreCase(newStatus)) {

            if (repairNotes == null || repairNotes.trim().isEmpty()) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST, "Repair notes are required");
            }

            WaterIssue issue = waterIssueRepository.findById(workOrder.getIssueId())
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.NOT_FOUND, "Original issue not found"));

            if (resolutionRepository.existsByWorkOrderId(workOrderId)) {
                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "Resolution already exists for this work order");
            }

            Resolution resolution = new Resolution();
            resolution.setWorkOrderId(workOrderId);
            resolution.setRepairNotes(repairNotes);
            resolution.setResolvedTime(LocalDateTime.now());

            resolutionRepository.save(resolution);

            String oldIssueStatus = issue.getStatus();

            issue.setStatus("RESOLVED");
            waterIssueRepository.save(issue);

            recordEvent(issue.getId(), technicianId, oldIssueStatus,
                    "RESOLVED",
                    "Technician completed the repair. Details: " + repairNotes);

            if (issue.getReporterId() != null) {

                Notification notification = new Notification();
                notification.setUserId(issue.getReporterId());
                notification.setIssueId(issue.getId());
                notification.setMessage(
                        "Your water complaint has been resolved successfully. Repair details: "
                                + repairNotes);
                notification.setType("ISSUE_RESOLVED");
                notification.setRead(false);
                notification.setCreatedAt(LocalDateTime.now());

                notificationRepository.save(notification);
            }

            workOrder.setStatus("RESOLVED");

            return workOrderRepository.save(workOrder);

        } else {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Invalid status transition from " + currentStatus + " to " + newStatus);
        }
    }
}