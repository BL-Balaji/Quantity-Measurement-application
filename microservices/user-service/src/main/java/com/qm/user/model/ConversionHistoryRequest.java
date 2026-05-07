package com.qm.user.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Request DTO received from measurement-service to save a conversion record.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ConversionHistoryRequest {
    private String type;
    private String fromUnit;
    private String toUnit;
    private double inputValue;
    private double outputValue;
}
