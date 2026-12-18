
package com.aquasentinel.reporter.service;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.aquasentinel.reporter.entity.IssueEvent;
import com.aquasentinel.reporter.entity.WaterIssue;
import com.aquasentinel.reporter.repository.IssueEventRepository;
import com.aquasentinel.reporter.repository.WaterIssueRepository;

@Service
public class IssueEventService {

    private final IssueEventRepository issueEventRepository;
    private final WaterIssueRepository waterIssueRepository;

    public IssueEventService(
            IssueEventRepository issueEventRepository,
            WaterIssueRepository waterIssueRepository) {

        this.issueEventRepository = issueEventRepository;
        this.waterIssueRepository = waterIssueRepository;
    }

    public List<IssueEvent> getIssueTimeline(Long issueId, Long reporterId) {

        WaterIssue issue = waterIssueRepository.findById(issueId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Complaint not found"));

        if (!issue.getReporterId().equals(reporterId)) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You are not authorized to view this complaint");
        }

        return issueEventRepository
                .findByIssueIdOrderByAssignedTimeAsc(issueId);
    }
}
