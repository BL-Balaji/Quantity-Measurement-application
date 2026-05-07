package com.bridgelabz.dto;

import com.bridgelabz.enums.*;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * UC17 – QuantityDTO with Bean Validation annotations.
 * Represents a single quantity (value + unit + measurement type).
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class QuantityDTO {

    @NotNull(message = "Value must not be null")
    public Double value;

    @NotEmpty(message = "Unit must not be empty")
    public String unit;

    @NotEmpty(message = "Measurement type must not be empty")
    @Pattern(
        regexp = "LengthUnit|WeightUnit|VolumeUnit|TemperatureUnit",
        message = "Measurement type must be one of: LengthUnit, WeightUnit, VolumeUnit, TemperatureUnit"
    )
    public String measurementType;

    /** Custom cross-field validation: unit must be valid for the given measurementType. */
    @jakarta.validation.constraints.AssertTrue(
        message = "Unit must be valid for the specified measurement type"
    )
    public boolean isUnitValidForMeasurementType() {
        if (unit == null || measurementType == null) return true; // let @NotNull/@NotEmpty handle
        try {
            switch (measurementType) {
                case "LengthUnit"      -> LengthUnit.valueOf(unit);
                case "WeightUnit"      -> WeightUnit.valueOf(unit);
                case "VolumeUnit"      -> VolumeUnit.valueOf(unit);
                case "TemperatureUnit" -> TemperatureUnit.valueOf(unit);
                default -> { return false; }
            }
            return true;
        } catch (IllegalArgumentException e) {
            return false;
        }
    }
}
