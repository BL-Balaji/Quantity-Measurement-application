package com.qm.measurement.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Response received from user-service after saving conversion history.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ConversionHistoryResponse {
    private Long id;
    private Long userId;
    private String type;
    private String fromUnit;
    private String toUnit;
    private double inputValue;
    private double outputValue;
    private String timestamp;
}
