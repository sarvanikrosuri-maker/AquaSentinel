package com.aquasentinel.reporter.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;

import com.aquasentinel.reporter.dto.IssueRequest;
import com.aquasentinel.reporter.entity.User;
import com.aquasentinel.reporter.entity.WaterIssue;
import com.aquasentinel.reporter.repository.UserRepository;
import com.aquasentinel.reporter.repository.WaterIssueRepository;

@Service
public class IssueService {

    private final WaterIssueRepository issueRepository;
    private final UserRepository userRepository;

    public IssueService(WaterIssueRepository issueRepository,
                        UserRepository userRepository) {

        this.issueRepository = issueRepository;
        this.userRepository = userRepository;
    }

    public WaterIssue createIssue(IssueRequest request) {

        User reporter = userRepository.findById(request.getReporterId())
                .orElseThrow(() ->
                        new RuntimeException("Reporter not found"));

        if (!"REPORTER".equalsIgnoreCase(reporter.getRole())) {
            throw new RuntimeException("User is not a reporter");
        }

        if (request.getCategory() == null || request.getCategory().isBlank()
                || request.getDescription() == null || request.getDescription().isBlank()
                || request.getAddress() == null || request.getAddress().isBlank()) {

            throw new RuntimeException(
                    "Category, description and address are required");
        }

        WaterIssue issue = new WaterIssue();

        issue.setReporterId(request.getReporterId());
        issue.setCategory(request.getCategory());
        issue.setDescription(request.getDescription());
        issue.setAddress(request.getAddress());

        issue.setPriority("MEDIUM");
        issue.setStatus("OPEN");
        issue.setTime(LocalDateTime.now());

        return issueRepository.save(issue);
    }

    public List<WaterIssue> getReporterIssues(Long reporterId) {

        User reporter = userRepository.findById(reporterId)
                .orElseThrow(() ->
                        new RuntimeException("Reporter not found"));

        if (!"REPORTER".equalsIgnoreCase(reporter.getRole())) {
            throw new RuntimeException("User is not a reporter");
        }

        return issueRepository.findByReporterId(reporterId);
    }

    public WaterIssue getIssueById(Long issueId, Long reporterId) {

        WaterIssue issue = issueRepository.findById(issueId)
                .orElseThrow(() ->
                        new RuntimeException("Complaint not found"));

        if (!issue.getReporterId().equals(reporterId)) {
            throw new RuntimeException(
                    "You are not authorized to view this complaint");
        }

        return issue;
    }
}