package com.qm.measurement.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Request payload sent to user-service to save conversion history.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ConversionHistoryRequest {
    private String type;        // e.g. "LENGTH", "WEIGHT"
    private String fromUnit;
    private String toUnit;
    private double inputValue;
    private double outputValue;
}
