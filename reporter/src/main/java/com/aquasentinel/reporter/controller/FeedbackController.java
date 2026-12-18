package com.aquasentinel.reporter.controller;

import java.util.List;

import org.springframework.web.bind.annotation.*;

import com.aquasentinel.reporter.dto.FeedbackRequest;
import com.aquasentinel.reporter.entity.Feedback;
import com.aquasentinel.reporter.service.FeedbackService;

@RestController
@RequestMapping("/api/reporter/feedback")
@CrossOrigin(origins = "*")
public class FeedbackController {

    private final FeedbackService feedbackService;

    public FeedbackController(FeedbackService feedbackService) {
        this.feedbackService = feedbackService;
    }

    @PostMapping
    public Feedback submitFeedback(@RequestBody FeedbackRequest request) {
        return feedbackService.submitFeedback(request);
    }

    @GetMapping("/{reporterId}")
    public List<Feedback> getReporterFeedback(
            @PathVariable Long reporterId) {
        return feedbackService.getReporterFeedback(reporterId);
    }
}