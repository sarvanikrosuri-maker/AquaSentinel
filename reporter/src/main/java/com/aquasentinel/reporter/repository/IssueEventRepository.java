package com.aquasentinel.reporter.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.aquasentinel.reporter.entity.IssueEvent;

public interface IssueEventRepository
        extends JpaRepository<IssueEvent, Long> {

    List<IssueEvent> findByIssueIdOrderByAssignedTimeAsc(Long issueId);
}