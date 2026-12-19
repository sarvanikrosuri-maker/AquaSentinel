package com.aquasentinel.technician.entity;

import java.time.LocalDateTime;
import jakarta.persistence.*;

@Entity
@Table(name = "workorder")
public class WorkOrder {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "issue_id")
    private Long issueId;

    @Column(name = "technician_id")
    private Long technicianId;

    @Column(name = "assigned_by")
    private Long assignedBy;

    @Column(name = "due_at")
    private LocalDateTime dueAt;

    private String status;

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

    public void setStatus(String status) {
        this.status = status;
    }
}