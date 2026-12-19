package com.aquasentinel.technician.repository;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import com.aquasentinel.technician.entity.Resolution;

public interface ResolutionRepository extends JpaRepository<Resolution, Long> {

    Optional<Resolution> findByWorkOrderId(Long workOrderId);

}