package com.aquasentinel.coordinator.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.aquasentinel.coordinator.entity.Resolution;

public interface ResolutionRepository
        extends JpaRepository<Resolution, Long> {

    Optional<Resolution> findByWorkOrderId(Long workOrderId);

    boolean existsByWorkOrderId(Long workOrderId);
}