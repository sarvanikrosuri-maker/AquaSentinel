package com.aquasentinel.coordinator.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.aquasentinel.coordinator.entity.WorkOrder;

public interface WorkOrderRepository extends JpaRepository<WorkOrder, Long> {

    boolean existsByIssueIdAndStatusIn(Long issueId, List<String> statuses);

    List<WorkOrder> findAllByOrderByIdDesc();

    List<WorkOrder> findByTechnicianId(Long technicianId);

}