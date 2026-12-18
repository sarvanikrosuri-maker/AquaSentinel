package com.aquasentinel.reporter.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.aquasentinel.reporter.dto.IssueRequest;
import com.aquasentinel.reporter.service.IssueService;

@RestController
@RequestMapping("/api/reporter/issues")
@CrossOrigin(origins = "*")
public class IssueController {

    private final IssueService issueService;

    public IssueController(IssueService issueService) {
        this.issueService = issueService;
    }

    // Submit complaint
    @PostMapping
    public ResponseEntity<?> createIssue(
            @RequestBody IssueRequest request) {

        try {
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(issueService.createIssue(request));

        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    // View all complaints of a reporter
    @GetMapping("/{reporterId}")
    public ResponseEntity<?> getReporterIssues(
            @PathVariable Long reporterId) {

        try {
            return ResponseEntity.ok(
                    issueService.getReporterIssues(reporterId));

        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    // View individual complaint
    @GetMapping("/{reporterId}/{issueId}")
    public ResponseEntity<?> getIssue(
            @PathVariable Long reporterId,
            @PathVariable Long issueId) {

        try {
            return ResponseEntity.ok(
                    issueService.getIssueById(issueId, reporterId));

        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}