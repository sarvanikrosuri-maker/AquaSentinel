package com.aquasentinel.coordinator.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.aquasentinel.coordinator.entity.WaterIssue;

public interface WaterIssueRepository extends JpaRepository<WaterIssue, Long> {

    List<WaterIssue> findByStatusIgnoreCase(String status);

    List<WaterIssue> findByReporterId(Long reporterId);

}