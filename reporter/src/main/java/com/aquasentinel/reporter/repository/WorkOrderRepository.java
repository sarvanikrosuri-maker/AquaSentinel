package com.aquasentinel.reporter.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.aquasentinel.reporter.entity.WorkOrder;

public interface WorkOrderRepository extends JpaRepository<WorkOrder, Long> {

}