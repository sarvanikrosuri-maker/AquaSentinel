package com.aquasentinel.technician.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import com.aquasentinel.technician.entity.WorkOrder;

public interface WorkOrderRepository extends JpaRepository<WorkOrder, Long> {

    List<WorkOrder> findByTechnicianId(Long technicianId);

}