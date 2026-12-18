
package com.aquasentinel.coordinator.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.aquasentinel.coordinator.dto.IssueRequest;
import com.aquasentinel.coordinator.entity.IssueEvent;
import com.aquasentinel.coordinator.entity.WaterIssue;
import com.aquasentinel.coordinator.repository.IssueEventRepository;
import com.aquasentinel.coordinator.repository.UserRepository;
import com.aquasentinel.coordinator.repository.WaterIssueRepository;

@Service
public class IssueService {

    private final WaterIssueRepository issueRepository;
    private final UserRepository userRepository;
    private final IssueEventRepository issueEventRepository;

    public IssueService(
            WaterIssueRepository issueRepository,
            UserRepository userRepository,
            IssueEventRepository issueEventRepository) {

        this.issueRepository = issueRepository;
        this.userRepository = userRepository;
        this.issueEventRepository = issueEventRepository;
    }

    // Record complaint status history
    private void recordEvent(
            Long issueId,
            Long userId,
            String oldStatus,
            String newStatus,
            String note) {

        IssueEvent event = new IssueEvent();

        event.setIssueId(issueId);
        event.setUserId(userId);
        event.setOldStatus(oldStatus);
        event.setNewStatus(newStatus);
        event.setNote(note);
        event.setAssignedTime(LocalDateTime.now());

        issueEventRepository.save(event);
    }

    // Receive a new complaint
    @Transactional
    public WaterIssue createIssue(IssueRequest request) {

        var reporter = userRepository.findById(request.getReporterId())
                .orElseThrow(() ->
                        new RuntimeException("Reporter not found"));

        if (!"REPORTER".equalsIgnoreCase(reporter.getRole())) {
            throw new RuntimeException("User is not a reporter");
        }

        WaterIssue issue = new WaterIssue();

        issue.setReporterId(request.getReporterId());
        issue.setCategory(request.getCategory());
        issue.setDescription(request.getDescription());
        issue.setAddress(request.getAddress());

        issue.setPriority(
                request.getPriority() == null
                        ? "MEDIUM"
                        : request.getPriority()
        );

        issue.setStatus("OPEN");
        issue.setTime(LocalDateTime.now());

        WaterIssue savedIssue = issueRepository.save(issue);

        // Record initial complaint status
        recordEvent(
                savedIssue.getId(),
                savedIssue.getReporterId(),
                null,
                "OPEN",
                "Complaint submitted by reporter"
        );

        return savedIssue;
    }

    // View all complaints
    public List<WaterIssue> getAllIssues() {
        return issueRepository.findAll();
    }

    // View complaint by ID
    public WaterIssue getIssueById(Long id) {

        return issueRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Complaint not found"));
    }

    // View complaints by status
    public List<WaterIssue> getIssuesByStatus(String status) {
        return issueRepository.findByStatusIgnoreCase(status);
    }

    // View complaints submitted by a reporter
    public List<WaterIssue> getReporterIssues(Long reporterId) {
        return issueRepository.findByReporterId(reporterId);
    }

    // Update complaint priority
    public WaterIssue updatePriority(Long id, String priority) {

        WaterIssue issue = getIssueById(id);

        issue.setPriority(priority.toUpperCase());

        return issueRepository.save(issue);
    }

    // Approve or reject complaint
    @Transactional
    public WaterIssue reviewIssue(
            Long id,
            String decision,
            Long coordinatorId) {

        WaterIssue issue = getIssueById(id);

        if (!"OPEN".equalsIgnoreCase(issue.getStatus())) {
            throw new RuntimeException(
                    "Only open complaints can be reviewed");
        }

        String oldStatus = issue.getStatus();

        if ("APPROVED".equalsIgnoreCase(decision)) {
            issue.setStatus("APPROVED");
        }
        else if ("REJECTED".equalsIgnoreCase(decision)) {
            issue.setStatus("REJECTED");
        }
        else {
            throw new RuntimeException("Invalid review decision");
        }

        WaterIssue updatedIssue = issueRepository.save(issue);

        // Record review history
        recordEvent(
                updatedIssue.getId(),
                coordinatorId,
                oldStatus,
                updatedIssue.getStatus(),
                "Complaint reviewed by coordinator"
        );

        return updatedIssue;
    }
}
