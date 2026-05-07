package com.bridgelabz.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * UC17 – JPA Entity for persisting quantity measurement operation results.
 * Mapped to the {@code quantity_measurement_entity} table via Hibernate.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(
    name = "quantity_measurement_entity",
    indexes = {
        @Index(name = "idx_operation",        columnList = "operation"),
        @Index(name = "idx_measurement_type", columnList = "thisMeasurementType")
    }
)
public class QuantityMeasurementEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // --- Input A ---
    @Column(nullable = false)
    private double thisValue;

    @Column(nullable = false)
    private String thisUnit;

    @Column
    private String thisMeasurementType;

    // --- Input B ---
    @Column
    private double thatValue;

    @Column
    private String thatUnit;

    @Column
    private String thatMeasurementType;

    // --- Operation ---
    @Column
    private String operation;

    // --- Result ---
    @Column
    private String resultString;

    @Column
    private double resultValue;

    @Column
    private String resultUnit;

    @Column
    private String resultMeasurementType;

    // --- Error ---
    @Column
    private boolean isError;

    @Column(length = 1000)
    private String errorMessage;

    // --- Timestamps ---
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
