package com.aquasentinel.coordinator.controller;

import java.util.List;

import org.springframework.web.bind.annotation.*;

import com.aquasentinel.coordinator.entity.Feedback;
import com.aquasentinel.coordinator.service.FeedbackService;

@RestController
@RequestMapping("/api/feedback")
@CrossOrigin(origins = "*")
public class FeedbackController {

    private final FeedbackService feedbackService;

    public FeedbackController(FeedbackService feedbackService) {
        this.feedbackService = feedbackService;
    }

    @PostMapping
    public Feedback submitFeedback(@RequestBody Feedback feedback) {
        return feedbackService.submitFeedback(feedback);
    }

    @GetMapping
    public List<Feedback> getAllFeedback() {
        return feedbackService.getAllFeedback();
    }

    @GetMapping("/reporter/{reporterId}")
    public List<Feedback> getReporterFeedback(
            @PathVariable Long reporterId) {

        return feedbackService.getReporterFeedback(reporterId);
    }
}