package com.aquasentinel.coordinator.dto;

import java.time.LocalDateTime;

public class WorkOrderResponse {

    private Long id;
    private Long issueId;
    private Long technicianId;
    private Long assignedBy;
    private LocalDateTime dueAt;
    private String status;

    public WorkOrderResponse(
            Long id,
            Long issueId,
            Long technicianId,
            Long assignedBy,
            LocalDateTime dueAt,
            String status) {

        this.id = id;
        this.issueId = issueId;
        this.technicianId = technicianId;
        this.assignedBy = assignedBy;
        this.dueAt = dueAt;
        this.status = status;
    }

    public Long getId() {
        return id;
    }

    public Long getIssueId() {
        return issueId;
    }

    public Long getTechnicianId() {
        return technicianId;
    }

    public Long getAssignedBy() {
        return assignedBy;
    }

    public LocalDateTime getDueAt() {
        return dueAt;
    }

    public String getStatus() {
        return status;
    }
}