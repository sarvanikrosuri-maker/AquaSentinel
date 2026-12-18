
package com.aquasentinel.reporter.controller;

import java.util.List;

import org.springframework.web.bind.annotation.*;

import com.aquasentinel.reporter.entity.IssueEvent;
import com.aquasentinel.reporter.service.IssueEventService;

@RestController
@RequestMapping("/api/reporter/issues")
@CrossOrigin(origins = "*")
public class IssueEventController {

    private final IssueEventService issueEventService;

    public IssueEventController(IssueEventService issueEventService) {
        this.issueEventService = issueEventService;
    }

    @GetMapping("/{issueId}/timeline")
    public List<IssueEvent> getIssueTimeline(
            @PathVariable Long issueId,
            @RequestParam Long reporterId) {

        return issueEventService.getIssueTimeline(issueId, reporterId);
    }
}
