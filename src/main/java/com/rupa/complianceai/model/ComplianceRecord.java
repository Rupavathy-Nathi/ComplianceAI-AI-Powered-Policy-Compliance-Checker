package com.rupa.complianceai.model;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

@Entity
@Data
@Table(name = "compliance_records")
public class ComplianceRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String username;       // who checked compliance
    private String scenario;       // user scenario
    private String decision;       // compliant / not / borderline
    private int riskScore;         // 0 - 100

    @Column(columnDefinition = "TEXT")
    private String explanation;

    private LocalDateTime createdAt;
}
