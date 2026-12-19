package com.aquasentinel.technician.dto;

import java.time.LocalDateTime;

public class AssignmentResponse {

    private Long workOrderId;
    private Long issueId;
    private String workOrderStatus;
    private LocalDateTime dueAt;
    private String category;
    private String description;
    private String address;
    private String priority;
    private String issueStatus;

    public AssignmentResponse(Long workOrderId, Long issueId,
            String workOrderStatus, LocalDateTime dueAt,
            String category, String description, String address,
            String priority, String issueStatus) {

        this.workOrderId = workOrderId;
        this.issueId = issueId;
        this.workOrderStatus = workOrderStatus;
        this.dueAt = dueAt;
        this.category = category;
        this.description = description;
        this.address = address;
        this.priority = priority;
        this.issueStatus = issueStatus;
    }

    public Long getWorkOrderId() { return workOrderId; }
    public Long getIssueId() { return issueId; }
    public String getWorkOrderStatus() { return workOrderStatus; }
    public LocalDateTime getDueAt() { return dueAt; }
    public String getCategory() { return category; }
    public String getDescription() { return description; }
    public String getAddress() { return address; }
    public String getPriority() { return priority; }
    public String getIssueStatus() { return issueStatus; }
}