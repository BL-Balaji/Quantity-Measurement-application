package com.bridgelabz.dto;

import com.bridgelabz.model.QuantityMeasurementEntity;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.stream.Collectors;

/**
 * UC17 – Data Transfer Object for quantity measurement operation results.
 * Used for API responses; decoupled from the JPA entity.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class QuantityMeasurementDTO {

    // --- Input A ---
    private double thisValue;
    private String thisUnit;
    private String thisMeasurementType;

    // --- Input B ---
    private double thatValue;
    private String thatUnit;
    private String thatMeasurementType;

    // --- Operation ---
    private String operation;

    // --- Result ---
    private String resultString;
    private double resultValue;
    private String resultUnit;
    private String resultMeasurementType;

    // --- Error ---
    private String errorMessage;
    private boolean error;

    // ----------------------------------------------------------------
    // Static factory methods
    // ----------------------------------------------------------------

    /** Converts a {@link QuantityMeasurementEntity} to a DTO. */
    public static QuantityMeasurementDTO fromEntity(QuantityMeasurementEntity e) {
        QuantityMeasurementDTO dto = new QuantityMeasurementDTO();
        dto.thisValue           = e.getThisValue();
        dto.thisUnit            = e.getThisUnit();
        dto.thisMeasurementType = e.getThisMeasurementType();
        dto.thatValue           = e.getThatValue();
        dto.thatUnit            = e.getThatUnit();
        dto.thatMeasurementType = e.getThatMeasurementType();
        dto.operation           = e.getOperation();
        dto.resultString        = e.getResultString();
        dto.resultValue         = e.getResultValue();
        dto.resultUnit          = e.getResultUnit();
        dto.resultMeasurementType = e.getResultMeasurementType();
        dto.errorMessage        = e.getErrorMessage();
        dto.error               = e.isError();
        return dto;
    }

    /** Converts this DTO back to a {@link QuantityMeasurementEntity}. */
    public QuantityMeasurementEntity toEntity() {
        QuantityMeasurementEntity e = new QuantityMeasurementEntity();
        e.setThisValue(thisValue);
        e.setThisUnit(thisUnit);
        e.setThisMeasurementType(thisMeasurementType);
        e.setThatValue(thatValue);
        e.setThatUnit(thatUnit);
        e.setThatMeasurementType(thatMeasurementType);
        e.setOperation(operation);
        e.setResultString(resultString);
        e.setResultValue(resultValue);
        e.setResultUnit(resultUnit);
        e.setResultMeasurementType(resultMeasurementType);
        e.setError(error);
        e.setErrorMessage(errorMessage);
        return e;
    }

    /** Converts a list of entities to a list of DTOs. */
    public static List<QuantityMeasurementDTO> fromEntityList(
            List<QuantityMeasurementEntity> entities) {
        return entities.stream()
                .map(QuantityMeasurementDTO::fromEntity)
                .collect(Collectors.toList());
    }

    /** Converts a list of DTOs to a list of entities. */
    public static List<QuantityMeasurementEntity> toEntityList(
            List<QuantityMeasurementDTO> dtos) {
        return dtos.stream()
                .map(QuantityMeasurementDTO::toEntity)
                .collect(Collectors.toList());
    }
}
