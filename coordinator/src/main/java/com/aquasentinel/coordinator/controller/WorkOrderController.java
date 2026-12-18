package com.aquasentinel.coordinator.controller;

import java.util.List;

import org.springframework.web.bind.annotation.*;

import com.aquasentinel.coordinator.dto.AssignmentRequest;
import com.aquasentinel.coordinator.dto.StatusUpdateRequest;
import com.aquasentinel.coordinator.dto.WorkOrderResponse;

import com.aquasentinel.coordinator.entity.WorkOrder;

import com.aquasentinel.coordinator.service.WorkOrderService;

@RestController
@RequestMapping("/api/work-orders")
@CrossOrigin(origins = "*")
public class WorkOrderController {

    private final WorkOrderService workOrderService;

    public WorkOrderController(WorkOrderService workOrderService) {
        this.workOrderService = workOrderService;
    }

    // 1. Assign issue to technician
    @PostMapping("/issues/{id}/assignments")
    public WorkOrder assignIssue(
            @PathVariable Long id,
            @RequestBody AssignmentRequest request) {

        return workOrderService.assignIssue(
                id,
                request.getTechnicianId(),
                request.getAssignedBy()
        );
    }

    // 2. View all work orders
    @GetMapping
    public List<WorkOrderResponse> getAllWorkOrders() {

        return workOrderService.getAllWorkOrders();
    }

    // 3. View technician work orders
    @GetMapping("/technician/{technicianId}")
    public List<WorkOrderResponse> getTechnicianWorkOrders(
            @PathVariable Long technicianId) {

        return workOrderService.getTechnicianWorkOrders(technicianId);
    }

    // 4. Update work order status
    @PatchMapping("/{workOrderId}/status")
    public WorkOrder updateWorkOrderStatus(
            @PathVariable Long workOrderId,
            @RequestBody StatusUpdateRequest request) {

        return workOrderService.updateWorkOrderStatus(
                workOrderId,
                request.getTechnicianId(),
                request.getStatus(),
                request.getRepairNotes()
        );
    }
}