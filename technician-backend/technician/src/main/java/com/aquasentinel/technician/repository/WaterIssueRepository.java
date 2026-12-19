package com.aquasentinel.technician.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.aquasentinel.technician.entity.WaterIssue;

public interface WaterIssueRepository extends JpaRepository<WaterIssue, Long> {

}