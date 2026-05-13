package com.vmmanager.vmmanager.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.springframework.cglib.core.Local;

import java.time.LocalDateTime;

@Entity
@Getter
@Setter
@Table(name = "virtual_machines")
public class VirtualMachine {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "iso_path")
    private String isoPath;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private int cpu;

    @Column(nullable = false)
    private int memory;

    @Column(nullable = false)
    private int disk;

    @Column(nullable = false)
    private String status;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @PrePersist
    public void prePersist() {
        this.createdAt = LocalDateTime.now();
        this.status = "STOPPED";
    }
}
