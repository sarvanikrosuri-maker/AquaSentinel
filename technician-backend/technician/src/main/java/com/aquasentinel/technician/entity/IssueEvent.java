package com.aquasentinel.technician.entity;

import java.time.LocalDateTime;
import jakarta.persistence.*;

@Entity
@Table(name = "issueevent")
public class IssueEvent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "issue_id")
    private Long issueId;

    @Column(name = "user_id")
    private Long userId;

    @Column(name = "old_status")
    private String oldStatus;

    @Column(name = "new_status")
    private String newStatus;

    private String note;

    @Column(name = "assigned_time")
    private LocalDateTime assignedTime;

    public IssueEvent() {
    }

    public IssueEvent(Long issueId, Long userId, String oldStatus,
            String newStatus, String note, LocalDateTime assignedTime) {
        this.issueId = issueId;
        this.userId = userId;
        this.oldStatus = oldStatus;
        this.newStatus = newStatus;
        this.note = note;
        this.assignedTime = assignedTime;
    }
}