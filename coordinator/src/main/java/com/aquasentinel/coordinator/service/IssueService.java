package com.aquasentinel.coordinator.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;

import com.aquasentinel.coordinator.dto.IssueRequest;
import com.aquasentinel.coordinator.entity.WaterIssue;
import com.aquasentinel.coordinator.repository.UserRepository;
import com.aquasentinel.coordinator.repository.WaterIssueRepository;

@Service
public class IssueService {

    private final WaterIssueRepository issueRepository;
    private final UserRepository userRepository;

    public IssueService(WaterIssueRepository issueRepository,
                        UserRepository userRepository) {

        this.issueRepository = issueRepository;
        this.userRepository = userRepository;
    }

    // Receive a new complaint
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
                request.getPriority() == null ? "MEDIUM" : request.getPriority()
        );

        issue.setStatus("OPEN");
        issue.setTime(LocalDateTime.now());

        return issueRepository.save(issue);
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
    
    public WaterIssue reviewIssue(Long id, String decision) {

        WaterIssue issue = getIssueById(id);

        if (!"OPEN".equalsIgnoreCase(issue.getStatus())) {
            throw new RuntimeException(
                "Only open complaints can be reviewed"
            );
        }

        if ("APPROVED".equalsIgnoreCase(decision)) {
            issue.setStatus("APPROVED");
        }
        else if ("REJECTED".equalsIgnoreCase(decision)) {
            issue.setStatus("REJECTED");
        }
        else {
            throw new RuntimeException(
                "Invalid review decision"
            );
        }

        return issueRepository.save(issue);
    }
    
}