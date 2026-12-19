package com.aquasentinel.technician.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.aquasentinel.technician.entity.IssueEvent;

public interface IssueEventRepository extends JpaRepository<IssueEvent, Long> {

}