package com.aquasentinel.reporter.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.aquasentinel.reporter.entity.IssueMedia;

public interface IssueMediaRepository extends JpaRepository<IssueMedia, Long> {

    List<IssueMedia> findByIssueId(Long issueId);

}