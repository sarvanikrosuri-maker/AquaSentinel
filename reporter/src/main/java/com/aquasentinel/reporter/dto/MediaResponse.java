package com.aquasentinel.reporter.dto;

import java.time.LocalDateTime;

public class MediaResponse {

    private Long id;
    private Long issueId;
    private LocalDateTime time;

    public MediaResponse(Long id, Long issueId, LocalDateTime time) {
        this.id = id;
        this.issueId = issueId;
        this.time = time;
    }

    public Long getId() {
        return id;
    }

    public Long getIssueId() {
        return issueId;
    }

    public LocalDateTime getTime() {
        return time;
    }
}