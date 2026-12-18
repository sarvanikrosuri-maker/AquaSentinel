package com.aquasentinel.coordinator.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.aquasentinel.coordinator.entity.IssueEvent;

public interface IssueEventRepository
        extends JpaRepository<IssueEvent, Long> {

    List<IssueEvent> findByIssueIdOrderByAssignedTimeAsc(Long issueId);

}