package com.aquasentinel.reporter.entity;

import java.time.LocalDateTime;

import jakarta.persistence.*;

@Entity
@Table(name = "issuemedia")
public class IssueMedia {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "issue_id")
    private Long issueId;

    @Lob
    @Column(name = "media", columnDefinition = "LONGBLOB")
    private byte[] media;

    @Column(name = "time")
    private LocalDateTime time;
    
    @Column(name = "media_type")
    private String mediaType;

    public IssueMedia() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getIssueId() {
        return issueId;
    }

    public void setIssueId(Long issueId) {
        this.issueId = issueId;
    }

    public byte[] getMedia() {
        return media;
    }

    public void setMedia(byte[] media) {
        this.media = media;
    }

    public LocalDateTime getTime() {
        return time;
    }

    public void setTime(LocalDateTime time) {
        this.time = time;
    }
    
    public String getMediaType() {
        return mediaType;
    }

    public void setMediaType(String mediaType) {
        this.mediaType = mediaType;
    }
}