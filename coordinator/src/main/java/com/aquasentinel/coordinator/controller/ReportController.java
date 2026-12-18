
package com.aquasentinel.coordinator.controller;

import java.util.List;
import java.util.Map;

import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.aquasentinel.coordinator.service.ReportService;

@RestController
@RequestMapping("/api/reports")
@CrossOrigin(origins = "*")
public class ReportController {

    private final ReportService reportService;

    public ReportController(ReportService reportService) {
        this.reportService = reportService;
    }

    // Get overall service report
    @GetMapping("/overview")
    public Map<String, Object> getOverview() {
        return reportService.getOverview();
    }

    // Get technician performance report
    @GetMapping("/technicians")
    public List<Map<String, Object>> getTechnicianPerformance() {
        return reportService.getTechnicianPerformance();
    }

    // Get customer feedback report
    @GetMapping("/feedback")
    public Map<String, Object> getFeedbackReport() {
        return reportService.getFeedbackReport();
    }
}
