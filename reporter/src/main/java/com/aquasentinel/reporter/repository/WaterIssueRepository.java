package com.aquasentinel.reporter.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.aquasentinel.reporter.entity.WaterIssue;

public interface WaterIssueRepository extends JpaRepository<WaterIssue, Long> {

    List<WaterIssue> findByReporterId(Long reporterId);
}