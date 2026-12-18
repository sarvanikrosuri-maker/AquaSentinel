package com.aquasentinel.coordinator.service;

import java.util.*;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.aquasentinel.coordinator.entity.*;
import com.aquasentinel.coordinator.repository.*;

@Service
public class ReportService {

    private final WaterIssueRepository waterIssueRepository;
    private final WorkOrderRepository workOrderRepository;
    private final FeedbackRepository feedbackRepository;

    public ReportService(
            WaterIssueRepository waterIssueRepository,
            WorkOrderRepository workOrderRepository,
            FeedbackRepository feedbackRepository) {

        this.waterIssueRepository = waterIssueRepository;
        this.workOrderRepository = workOrderRepository;
        this.feedbackRepository = feedbackRepository;
    }

    public Map<String, Object> getOverview() {

        List<WaterIssue> issues = waterIssueRepository.findAll();
        List<WorkOrder> workOrders = workOrderRepository.findAll();
        List<Feedback> feedbacks = feedbackRepository.findAll();

        Map<String, Object> report = new LinkedHashMap<>();

        report.put("totalComplaints", issues.size());

        report.put("complaintStatus",
                issues.stream()
                .map(WaterIssue::getStatus)
                .collect(Collectors.groupingBy(
                        s -> s == null ? "UNKNOWN" : s.toUpperCase(),
                        TreeMap::new,
                        Collectors.counting())));

        report.put("totalWorkOrders", workOrders.size());

        report.put("workOrderStatus",
                workOrders.stream()
                .map(WorkOrder::getStatus)
                .collect(Collectors.groupingBy(
                        s -> s == null ? "UNKNOWN" : s.toUpperCase(),
                        TreeMap::new,
                        Collectors.counting())));

        double averageRating = feedbacks.stream()
                .filter(f -> f.getRating() != null)
                .mapToInt(Feedback::getRating)
                .average()
                .orElse(0.0);

        report.put("totalFeedback", feedbacks.size());
        report.put("averageRating", averageRating);

        return report;
    }

    public List<Map<String, Object>> getTechnicianPerformance() {

        List<WorkOrder> workOrders = workOrderRepository.findAll();

        Map<Long, List<WorkOrder>> grouped =
                workOrders.stream()
                .collect(Collectors.groupingBy(
                        WorkOrder::getTechnicianId));

        List<Map<String, Object>> result = new ArrayList<>();

        for (Map.Entry<Long, List<WorkOrder>> entry : grouped.entrySet()) {

            List<WorkOrder> orders = entry.getValue();

            long resolved = orders.stream()
                    .filter(w -> "RESOLVED".equalsIgnoreCase(w.getStatus()))
                    .count();

            long inProgress = orders.stream()
                    .filter(w -> "IN_PROGRESS".equalsIgnoreCase(w.getStatus()))
                    .count();

            long assigned = orders.stream()
                    .filter(w -> "ASSIGNED".equalsIgnoreCase(w.getStatus()))
                    .count();

            Map<String, Object> technician = new LinkedHashMap<>();

            technician.put("technicianId", entry.getKey());
            technician.put("totalWorkOrders", orders.size());
            technician.put("resolvedWorkOrders", resolved);
            technician.put("inProgressWorkOrders", inProgress);
            technician.put("assignedWorkOrders", assigned);

            result.add(technician);
        }

        return result;
    }

    public Map<String, Object> getFeedbackReport() {

        List<Feedback> feedbacks = feedbackRepository.findAll();

        Map<String, Object> report = new LinkedHashMap<>();

        double averageRating = feedbacks.stream()
                .filter(f -> f.getRating() != null)
                .mapToInt(Feedback::getRating)
                .average()
                .orElse(0.0);

        Map<Integer, Long> distribution = feedbacks.stream()
                .filter(f -> f.getRating() != null)
                .collect(Collectors.groupingBy(
                        Feedback::getRating,
                        TreeMap::new,
                        Collectors.counting()));

        report.put("totalFeedback", feedbacks.size());
        report.put("averageRating", averageRating);
        report.put("ratingDistribution", distribution);

        return report;
    }
}