package com.aquasentinel.technician.entity;

import java.time.LocalDateTime;
import jakarta.persistence.*;

@Entity
@Table(name = "feedback")
public class Feedback {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "issue_id")
    private Long issueId;

    @Column(name = "reporter_id")
    private Long reporterId;

    private Integer rating;

    private String comment;

    private String comments;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "work_order_id")
    private Long workOrderId;

    public Long getId() {
        return id;
    }

    public Long getIssueId() {
        return issueId;
    }

    public Long getReporterId() {
        return reporterId;
    }

    public Integer getRating() {
        return rating;
    }

    public String getComment() {
        return comment;
    }

    public String getComments() {
        return comments;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public Long getWorkOrderId() {
        return workOrderId;
    }
}