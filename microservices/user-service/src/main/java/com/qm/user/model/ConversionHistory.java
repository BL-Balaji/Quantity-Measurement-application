package com.qm.user.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * JPA entity for storing a user's conversion history.
 * Each record belongs to a specific user and captures the full conversion details.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "conversion_history",
       indexes = {
           @Index(name = "idx_user_id", columnList = "userId"),
           @Index(name = "idx_type",    columnList = "type")
       })
public class ConversionHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long userId;

    @Column(nullable = false)
    private String type;       // LENGTH, WEIGHT, TEMPERATURE, VOLUME

    @Column(nullable = false)
    private String fromUnit;

    @Column(nullable = false)
    private String toUnit;

    @Column(nullable = false)
    private double inputValue;

    @Column(nullable = false)
    private double outputValue;

    @Column(nullable = false)
    private LocalDateTime timestamp;

    @PrePersist
    protected void onCreate() {
        if (timestamp == null) {
            timestamp = LocalDateTime.now();
        }
    }
}
