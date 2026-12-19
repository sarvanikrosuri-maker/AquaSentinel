package com.aquasentinel.technician.entity;

import java.time.LocalDateTime;
import jakarta.persistence.*;

@Entity
@Table(name = "resolution")
public class Resolution {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "work_order_id")
    private Long workOrderId;

    @Column(name = "repair_notes")
    private String repairNotes;

    @Column(name = "resolved_time")
    private LocalDateTime resolvedTime;

    @Column(name = "evidence")
    private byte[] evidence;

    public Resolution() {
    }

    public Resolution(Long workOrderId, String repairNotes,
            LocalDateTime resolvedTime) {
        this.workOrderId = workOrderId;
        this.repairNotes = repairNotes;
        this.resolvedTime = resolvedTime;
    }
}