
package com.aquasentinel.coordinator.controller;

import java.util.List;

import org.springframework.web.bind.annotation.*;

import com.aquasentinel.coordinator.dto.IssueRequest;
import com.aquasentinel.coordinator.entity.WaterIssue;
import com.aquasentinel.coordinator.service.IssueService;

@RestController
@RequestMapping("/api/issues")
@CrossOrigin(origins = "*")
public class IssueController {

    private final IssueService issueService;

    public IssueController(IssueService issueService) {
        this.issueService = issueService;
    }

    // Submit a complaint
    @PostMapping
    public WaterIssue createIssue(@RequestBody IssueRequest request) {
        return issueService.createIssue(request);
    }

    // View all complaints
    @GetMapping
    public List<WaterIssue> getAllIssues(
            @RequestParam(required = false) String status) {

        if (status != null && !status.isBlank()) {
            return issueService.getIssuesByStatus(status);
        }

        return issueService.getAllIssues();
    }

    // View a particular complaint
    @GetMapping("/{id}")
    public WaterIssue getIssueById(@PathVariable Long id) {
        return issueService.getIssueById(id);
    }

    // View complaints submitted by a reporter
    @GetMapping("/reporter/{reporterId}")
    public List<WaterIssue> getReporterIssues(
            @PathVariable Long reporterId) {

        return issueService.getReporterIssues(reporterId);
    }

    // Update complaint priority
    @PutMapping("/{id}/priority")
    public WaterIssue updatePriority(
            @PathVariable Long id,
            @RequestParam String priority) {

        return issueService.updatePriority(id, priority);
    }

    // Approve or reject a complaint
    @PutMapping("/{id}/review")
    public WaterIssue reviewIssue(
            @PathVariable Long id,
            @RequestParam String decision,
            @RequestParam Long coordinatorId) {

        return issueService.reviewIssue(
                id,
                decision,
                coordinatorId
        );
    }
}