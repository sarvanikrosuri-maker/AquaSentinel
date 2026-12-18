package com.aquasentinel.reporter.service;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.aquasentinel.reporter.dto.MediaResponse;
import com.aquasentinel.reporter.entity.IssueMedia;
import com.aquasentinel.reporter.entity.WaterIssue;
import com.aquasentinel.reporter.repository.IssueMediaRepository;
import com.aquasentinel.reporter.repository.WaterIssueRepository;

@Service
public class IssueMediaService {

    private final IssueMediaRepository mediaRepository;
    private final WaterIssueRepository issueRepository;

    public IssueMediaService(
            IssueMediaRepository mediaRepository,
            WaterIssueRepository issueRepository) {

        this.mediaRepository = mediaRepository;
        this.issueRepository = issueRepository;
    }

    private WaterIssue checkIssueOwnership(Long issueId, Long reporterId) {

        WaterIssue issue = issueRepository.findById(issueId)
                .orElseThrow(() -> new RuntimeException("Complaint not found"));

        if (!issue.getReporterId().equals(reporterId)) {
            throw new RuntimeException("You cannot access this complaint");
        }

        return issue;
    }

    public MediaResponse uploadMedia(
            Long issueId,
            Long reporterId,
            MultipartFile file) throws IOException {

        checkIssueOwnership(issueId, reporterId);

        if (file == null || file.isEmpty()) {
            throw new RuntimeException("Please select an image");
        }

        if (file.getSize() > 5 * 1024 * 1024) {
            throw new RuntimeException("Image size must not exceed 5 MB");
        }

        String contentType = file.getContentType();

        if (contentType == null ||
                !(contentType.equals(MediaType.IMAGE_JPEG_VALUE) ||
                  contentType.equals(MediaType.IMAGE_PNG_VALUE) ||
                  contentType.equals("image/webp"))) {

            throw new RuntimeException("Only JPG, PNG and WEBP images are allowed");
        }

        IssueMedia media = new IssueMedia();

        media.setIssueId(issueId);
        media.setMedia(file.getBytes());
        media.setMediaType(file.getContentType());
        media.setTime(LocalDateTime.now());

        IssueMedia saved = mediaRepository.save(media);

        return new MediaResponse(
                saved.getId(),
                saved.getIssueId(),
                saved.getTime());
    }

    public List<MediaResponse> getIssueMedia(Long issueId, Long reporterId) {

        checkIssueOwnership(issueId, reporterId);

        return mediaRepository.findByIssueId(issueId)
                .stream()
                .map(media -> new MediaResponse(
                        media.getId(),
                        media.getIssueId(),
                        media.getTime()))
                .collect(Collectors.toList());
    }

    public IssueMedia getMedia(
            Long issueId,
            Long mediaId,
            Long reporterId) {

        checkIssueOwnership(issueId, reporterId);

        IssueMedia media = mediaRepository.findById(mediaId)
                .orElseThrow(() -> new RuntimeException("Image not found"));

        if (!media.getIssueId().equals(issueId)) {
            throw new RuntimeException("Image does not belong to this complaint");
        }

        return media;
    }
}