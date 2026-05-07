package com.qm.measurement.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Response model for a unit conversion operation.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ConversionResult {
    private String fromUnit;
    private String toUnit;
    private double inputValue;
    private double resultValue;
    private String measurementType;
    private String message;
}
