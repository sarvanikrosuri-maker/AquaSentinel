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

import com.aquasentinel.coordinator.repository.UserRepository;
import com.aquasentinel.coordinator.repository.WaterIssueRepository;
import com.aquasentinel.coordinator.repository.WorkOrderRepository;
import com.aquasentinel.coordinator.repository.ResolutionRepository;
import com.aquasentinel.coordinator.repository.NotificationRepository;

@Service
public class WorkOrderService {

    private final UserRepository userRepository;
    private final WaterIssueRepository waterIssueRepository;
    private final WorkOrderRepository workOrderRepository;
    private final ResolutionRepository resolutionRepository;
    private final NotificationRepository notificationRepository;

    public WorkOrderService(
            UserRepository userRepository,
            WaterIssueRepository waterIssueRepository,
            WorkOrderRepository workOrderRepository,
            ResolutionRepository resolutionRepository,
            NotificationRepository notificationRepository) {

        this.userRepository = userRepository;
        this.waterIssueRepository = waterIssueRepository;
        this.workOrderRepository = workOrderRepository;
        this.resolutionRepository = resolutionRepository;
        this.notificationRepository = notificationRepository;
    }

    // 1. Assign issue to technician

    @Transactional
    public WorkOrder assignIssue(
            Long issueId,
            Long technicianId,
            Long assignedBy) {

        WaterIssue issue = waterIssueRepository.findById(issueId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Issue not found"));

        if (!"APPROVED".equalsIgnoreCase(issue.getStatus())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Only approved issues can be assigned");
        }

        User technician = userRepository.findById(technicianId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Technician not found"));

        if (!"TECHNICIAN".equalsIgnoreCase(technician.getRole())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Selected user is not a technician");
        }

        boolean alreadyAssigned =
                workOrderRepository.existsByIssueIdAndStatusIn(
                        issueId,
                        List.of("ASSIGNED", "IN_PROGRESS", "RESOLVED"));

        if (alreadyAssigned) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Issue is already assigned");
        }

        WorkOrder workOrder = new WorkOrder();

        workOrder.setIssueId(issueId);
        workOrder.setTechnicianId(technicianId);
        workOrder.setAssignedBy(assignedBy);
        workOrder.setStatus("ASSIGNED");

        return workOrderRepository.save(workOrder);
    }


    // 2. View all work orders

    public List<WorkOrderResponse> getAllWorkOrders() {

        return workOrderRepository.findAllByOrderByIdDesc()
                .stream()
                .map(workOrder -> new WorkOrderResponse(
                        workOrder.getId(),
                        workOrder.getIssueId(),
                        workOrder.getTechnicianId(),
                        workOrder.getAssignedBy(),
                        workOrder.getDueAt(),
                        workOrder.getStatus()
                ))
                .collect(Collectors.toList());
    }


    // 3. View work orders assigned to a technician

    public List<WorkOrderResponse> getTechnicianWorkOrders(
            Long technicianId) {

        User technician = userRepository.findById(technicianId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Technician not found"));

        if (!"TECHNICIAN".equalsIgnoreCase(technician.getRole())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Selected user is not a technician");
        }

        return workOrderRepository.findByTechnicianId(technicianId)
                .stream()
                .map(workOrder -> new WorkOrderResponse(
                        workOrder.getId(),
                        workOrder.getIssueId(),
                        workOrder.getTechnicianId(),
                        workOrder.getAssignedBy(),
                        workOrder.getDueAt(),
                        workOrder.getStatus()
                ))
                .collect(Collectors.toList());
    }


    // 4. Update work order status
    // 5. Save resolution details
    // 6. Update complaint status
    // 7. Notify reporter

    @Transactional
    public WorkOrder updateWorkOrderStatus(
            Long workOrderId,
            Long technicianId,
            String newStatus,
            String repairNotes) {

        // Find work order

        WorkOrder workOrder = workOrderRepository.findById(workOrderId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Work order not found"));

        // Find technician

        User technician = userRepository.findById(technicianId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Technician not found"));

        // Validate technician

        if (!"TECHNICIAN".equalsIgnoreCase(technician.getRole())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "User is not a technician");
        }

        // Verify assignment

        if (!workOrder.getTechnicianId().equals(technicianId)) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "This work order is not assigned to this technician");
        }

        // Validate requested status

        if (!"IN_PROGRESS".equalsIgnoreCase(newStatus)
                && !"RESOLVED".equalsIgnoreCase(newStatus)) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid work order status");
        }

        String currentStatus = workOrder.getStatus();

        // Move ASSIGNED to IN_PROGRESS

        if ("ASSIGNED".equalsIgnoreCase(currentStatus)
                && "IN_PROGRESS".equalsIgnoreCase(newStatus)) {

            workOrder.setStatus("IN_PROGRESS");

            return workOrderRepository.save(workOrder);
        }

        // Move IN_PROGRESS to RESOLVED

        else if ("IN_PROGRESS".equalsIgnoreCase(currentStatus)
                && "RESOLVED".equalsIgnoreCase(newStatus)) {

            if (repairNotes == null || repairNotes.trim().isEmpty()) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Repair notes are required");
            }

            // Find original complaint

            WaterIssue issue = waterIssueRepository.findById(
                    workOrder.getIssueId())
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.NOT_FOUND,
                            "Original issue not found"));

            // Save resolution details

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

            // Update complaint status

            issue.setStatus("RESOLVED");

            waterIssueRepository.save(issue);

            // Create notification for reporter

            if (issue.getReporterId() != null) {

                Notification notification = new Notification();

                notification.setUserId(issue.getReporterId());

                notification.setIssueId(issue.getId());

                notification.setMessage(
                        "Your water complaint has been resolved successfully. "
                        + "Repair details: " + repairNotes);

                notification.setType("ISSUE_RESOLVED");

                notification.setRead(false);

                notification.setCreatedAt(LocalDateTime.now());

                notificationRepository.save(notification);
            }

            // Update work order status

            workOrder.setStatus("RESOLVED");

            return workOrderRepository.save(workOrder);
        }

        // Invalid status transition

        else {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Invalid status transition from "
                            + currentStatus + " to " + newStatus);
        }
    }
}