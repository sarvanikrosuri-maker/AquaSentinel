package com.aquasentinel.technician.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import com.aquasentinel.technician.dto.*;
import com.aquasentinel.technician.entity.Feedback;
import com.aquasentinel.technician.service.TechnicianService;

@RestController
@RequestMapping("/api/technician")
@CrossOrigin(origins = "*")
public class TechnicianController {

    private final TechnicianService technicianService;

    public TechnicianController(TechnicianService technicianService) {
        this.technicianService = technicianService;
    }

    @GetMapping("/assignments")
    public ResponseEntity<?> getAssignments(Authentication authentication) {
        try {
            return ResponseEntity.ok(
                    technicianService.getAssignments(authentication.getName()));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PatchMapping("/work-orders/{workOrderId}/accept")
    public ResponseEntity<?> acceptAssignment(
            @PathVariable Long workOrderId,
            Authentication authentication) {
        try {
            return ResponseEntity.ok(
                    technicianService.acceptAssignment(
                            authentication.getName(), workOrderId));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PatchMapping("/work-orders/{workOrderId}/reject")
    public ResponseEntity<?> rejectAssignment(
            @PathVariable Long workOrderId,
            @RequestBody RejectRequest request,
            Authentication authentication) {
        try {
            return ResponseEntity.ok(
                    technicianService.rejectAssignment(
                            authentication.getName(), workOrderId, request));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PatchMapping("/work-orders/{workOrderId}/progress")
    public ResponseEntity<?> updateProgress(
            @PathVariable Long workOrderId,
            @RequestBody ProgressRequest request,
            Authentication authentication) {
        try {
            return ResponseEntity.ok(
                    technicianService.updateProgress(
                            authentication.getName(), workOrderId, request));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PatchMapping("/work-orders/{workOrderId}/complete")
    public ResponseEntity<?> completeWork(
            @PathVariable Long workOrderId,
            @RequestBody CompletionRequest request,
            Authentication authentication) {
        try {
            return ResponseEntity.ok(
                    technicianService.completeWork(
                            authentication.getName(), workOrderId, request));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @GetMapping("/feedback")
    public ResponseEntity<?> getFeedback(Authentication authentication) {
        try {
            List<Feedback> feedback =
                    technicianService.getFeedback(authentication.getName());
            return ResponseEntity.ok(feedback);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}