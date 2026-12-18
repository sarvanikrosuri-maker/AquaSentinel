package com.aquasentinel.reporter.controller;

import java.io.IOException;
import java.util.List;

import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import com.aquasentinel.reporter.dto.MediaResponse;
import com.aquasentinel.reporter.entity.IssueMedia;
import com.aquasentinel.reporter.service.IssueMediaService;

@RestController
@RequestMapping("/api/reporter/issues")
@CrossOrigin(origins = "*")
public class IssueMediaController {

    private final IssueMediaService mediaService;

    public IssueMediaController(IssueMediaService mediaService) {
        this.mediaService = mediaService;
    }

    @PostMapping("/{issueId}/media")
    public ResponseEntity<?> uploadMedia(
            @PathVariable Long issueId,
            @RequestParam Long reporterId,
            @RequestParam("file") MultipartFile file) {

        try {
            MediaResponse response = mediaService.uploadMedia(
                    issueId, reporterId, file);

            return ResponseEntity.ok(response);

        } catch (RuntimeException | IOException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @GetMapping("/{issueId}/media")
    public ResponseEntity<?> getIssueMedia(
            @PathVariable Long issueId,
            @RequestParam Long reporterId) {

        try {
            List<MediaResponse> response =
                    mediaService.getIssueMedia(issueId, reporterId);

            return ResponseEntity.ok(response);

        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @GetMapping("/{issueId}/media/{mediaId}")
    public ResponseEntity<?> getMedia(
            @PathVariable Long issueId,
            @PathVariable Long mediaId,
            @RequestParam Long reporterId) {

        try {
            IssueMedia media = mediaService.getMedia(
                    issueId, mediaId, reporterId);

            MediaType contentType = MediaType.parseMediaType(
                    media.getMediaType()
            );

            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "inline")
                    .contentType(contentType)
                    .body(media.getMedia());

        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}