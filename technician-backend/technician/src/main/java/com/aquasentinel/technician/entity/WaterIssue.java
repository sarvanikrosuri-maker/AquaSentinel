package com.aquasentinel.technician.entity;

import java.time.LocalDateTime;
import jakarta.persistence.*;

@Entity
@Table(name = "waterissue")
public class WaterIssue {

    @Id
    private Long id;

    @Column(name = "reporter_id")
    private Long reporterId;

    private String category;
    private String description;
    private String address;
    private String priority;
    private String status;
    private LocalDateTime time;

    public Long getId() {
        return id;
    }

    public Long getReporterId() {
        return reporterId;
    }

    public String getCategory() {
        return category;
    }

    public String getDescription() {
        return description;
    }

    public String getAddress() {
        return address;
    }

    public String getPriority() {
        return priority;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public LocalDateTime getTime() {
        return time;
    }
}