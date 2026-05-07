package com.bridgelabz.service;

import com.bridgelabz.dto.QuantityDTO;
import com.bridgelabz.dto.QuantityMeasurementDTO;
import com.bridgelabz.enums.*;
import com.bridgelabz.exception.QuantityMeasurementException;
import com.bridgelabz.interfaces.IMeasurable;
import com.bridgelabz.model.QuantityMeasurementEntity;
import com.bridgelabz.repository.QuantityMeasurementRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * UC17 – Spring Service implementation of {@link IQuantityMeasurementService}.
 * Uses Spring Data JPA repository for persistence and Spring DI for wiring.
 */
@Service
public class QuantityMeasurementServiceImpl implements IQuantityMeasurementService {

    private static final Logger logger =
            LoggerFactory.getLogger(QuantityMeasurementServiceImpl.class);

    @Autowired
    private QuantityMeasurementRepository repository;

    // ----------------------------------------------------------------
    // Compare
    // ----------------------------------------------------------------
    @Override
    public QuantityMeasurementDTO compareQuantities(QuantityDTO thisQty, QuantityDTO thatQty) {
        logger.debug("compareQuantities: {} {} vs {} {}",
                thisQty.value, thisQty.unit, thatQty.value, thatQty.unit);

        QuantityMeasurementEntity entity = buildEntity(thisQty, thatQty, "compare");
        try {
            IMeasurable unitA = resolveUnit(thisQty.unit);
            IMeasurable unitB = resolveUnit(thatQty.unit);
            validateSameType(unitA, unitB, "compare");

            boolean result = Double.compare(
                    unitA.toBaseUnit(thisQty.value),
                    unitB.toBaseUnit(thatQty.value)) == 0;

            entity.setResultString(String.valueOf(result));
            entity.setError(false);
            logger.info("compareQuantities result={}", result);
        } catch (Exception ex) {
            entity.setError(true);
            entity.setErrorMessage(ex.getMessage());
            logger.error("compareQuantities error: {}", ex.getMessage());
        }
        return QuantityMeasurementDTO.fromEntity(repository.save(entity));
    }

    // ----------------------------------------------------------------
    // Convert
    // ----------------------------------------------------------------
    @Override
    public QuantityMeasurementDTO convertQuantity(QuantityDTO thisQty, QuantityDTO thatQty) {
        logger.debug("convertQuantity: {} {} -> {}", thisQty.value, thisQty.unit, thatQty.unit);

        QuantityMeasurementEntity entity = buildEntity(thisQty, thatQty, "convert");
        try {
            IMeasurable unitA = resolveUnit(thisQty.unit);
            IMeasurable unitB = resolveUnit(thatQty.unit);
            validateSameType(unitA, unitB, "convert");

            double baseValue = unitA.toBaseUnit(thisQty.value);
            double converted = unitB.fromBaseUnit(baseValue);

            entity.setResultValue(converted);
            entity.setResultUnit(thatQty.unit);
            entity.setResultMeasurementType(thatQty.measurementType);
            entity.setError(false);
            logger.info("convertQuantity result={} {}", converted, thatQty.unit);
        } catch (Exception ex) {
            entity.setError(true);
            entity.setErrorMessage(ex.getMessage());
            logger.error("convertQuantity error: {}", ex.getMessage());
        }
        return QuantityMeasurementDTO.fromEntity(repository.save(entity));
    }

    // ----------------------------------------------------------------
    // Add
    // ----------------------------------------------------------------
    @Override
    public QuantityMeasurementDTO addQuantities(QuantityDTO thisQty, QuantityDTO thatQty) {
        logger.debug("addQuantities: {} {} + {} {}",
                thisQty.value, thisQty.unit, thatQty.value, thatQty.unit);

        QuantityMeasurementEntity entity = buildEntity(thisQty, thatQty, "add");
        try {
            IMeasurable unitA = resolveUnit(thisQty.unit);
            IMeasurable unitB = resolveUnit(thatQty.unit);
            validateSameType(unitA, unitB, "add");
            unitA.validateOperationSupport("add");

            double sumBase = unitA.toBaseUnit(thisQty.value) + unitB.toBaseUnit(thatQty.value);
            // Express result back in thisQty's unit
            double resultInThisUnit = unitA.fromBaseUnit(sumBase);

            entity.setResultValue(resultInThisUnit);
            entity.setResultUnit(thisQty.unit);
            entity.setResultMeasurementType(thisQty.measurementType);
            entity.setError(false);
            logger.info("addQuantities result={} {}", resultInThisUnit, thisQty.unit);
        } catch (Exception ex) {
            entity.setError(true);
            entity.setErrorMessage("add Error: " + ex.getMessage());
            logger.error("addQuantities error: {}", ex.getMessage());
        }
        return QuantityMeasurementDTO.fromEntity(repository.save(entity));
    }

    // ----------------------------------------------------------------
    // Subtract
    // ----------------------------------------------------------------
    @Override
    public QuantityMeasurementDTO subtractQuantities(QuantityDTO thisQty, QuantityDTO thatQty) {
        logger.debug("subtractQuantities: {} {} - {} {}",
                thisQty.value, thisQty.unit, thatQty.value, thatQty.unit);

        QuantityMeasurementEntity entity = buildEntity(thisQty, thatQty, "subtract");
        try {
            IMeasurable unitA = resolveUnit(thisQty.unit);
            IMeasurable unitB = resolveUnit(thatQty.unit);
            validateSameType(unitA, unitB, "subtract");
            unitA.validateOperationSupport("subtract");

            double diffBase = unitA.toBaseUnit(thisQty.value) - unitB.toBaseUnit(thatQty.value);
            double resultInThisUnit = unitA.fromBaseUnit(diffBase);

            entity.setResultValue(resultInThisUnit);
            entity.setResultUnit(thisQty.unit);
            entity.setResultMeasurementType(thisQty.measurementType);
            entity.setError(false);
            logger.info("subtractQuantities result={} {}", resultInThisUnit, thisQty.unit);
        } catch (Exception ex) {
            entity.setError(true);
            entity.setErrorMessage("subtract Error: " + ex.getMessage());
            logger.error("subtractQuantities error: {}", ex.getMessage());
        }
        return QuantityMeasurementDTO.fromEntity(repository.save(entity));
    }

    // ----------------------------------------------------------------
    // Divide
    // ----------------------------------------------------------------
    @Override
    public QuantityMeasurementDTO divideQuantities(QuantityDTO thisQty, QuantityDTO thatQty) {
        logger.debug("divideQuantities: {} {} / {} {}",
                thisQty.value, thisQty.unit, thatQty.value, thatQty.unit);

        QuantityMeasurementEntity entity = buildEntity(thisQty, thatQty, "divide");
        try {
            IMeasurable unitA = resolveUnit(thisQty.unit);
            IMeasurable unitB = resolveUnit(thatQty.unit);
            validateSameType(unitA, unitB, "divide");
            unitA.validateOperationSupport("divide");

            double baseA = unitA.toBaseUnit(thisQty.value);
            double baseB = unitB.toBaseUnit(thatQty.value);
            if (baseB == 0) throw new ArithmeticException("Divide by zero");

            double ratio = baseA / baseB;
            entity.setResultValue(ratio);
            entity.setError(false);
            logger.info("divideQuantities result={}", ratio);
        } catch (Exception ex) {
            entity.setError(true);
            entity.setErrorMessage(ex.getMessage());
            logger.error("divideQuantities error: {}", ex.getMessage());
            // Re-throw so GlobalExceptionHandler can set correct HTTP status
            repository.save(entity);
            throw (ex instanceof RuntimeException re) ? re : new RuntimeException(ex);
        }
        return QuantityMeasurementDTO.fromEntity(repository.save(entity));
    }

    // ----------------------------------------------------------------
    // History / Query methods
    // ----------------------------------------------------------------
    @Override
    public List<QuantityMeasurementDTO> getHistoryByOperation(String operation) {
        return QuantityMeasurementDTO.fromEntityList(
                repository.findByOperation(operation.toUpperCase()));
    }

    @Override
    public List<QuantityMeasurementDTO> getHistoryByMeasurementType(String measurementType) {
        return QuantityMeasurementDTO.fromEntityList(
                repository.findByThisMeasurementType(measurementType));
    }

    @Override
    public long countByOperation(String operation) {
        return repository.countByOperationAndIsErrorFalse(operation.toUpperCase());
    }

    @Override
    public List<QuantityMeasurementDTO> getErrorHistory() {
        return QuantityMeasurementDTO.fromEntityList(repository.findByIsErrorTrue());
    }

    // ----------------------------------------------------------------
    // Private helpers
    // ----------------------------------------------------------------

    private IMeasurable resolveUnit(String unit) {
        try { return LengthUnit.valueOf(unit); }      catch (Exception ignored) {}
        try { return WeightUnit.valueOf(unit); }      catch (Exception ignored) {}
        try { return VolumeUnit.valueOf(unit); }      catch (Exception ignored) {}
        try { return TemperatureUnit.valueOf(unit); } catch (Exception ignored) {}
        throw new QuantityMeasurementException("Invalid unit: " + unit);
    }

    private void validateSameType(IMeasurable a, IMeasurable b, String op) {
        if (!a.getMeasurementType().equals(b.getMeasurementType())) {
            throw new QuantityMeasurementException(
                    "Cannot perform arithmetic between different measurement categories: "
                    + a.getMeasurementType() + " and " + b.getMeasurementType());
        }
    }

    private QuantityMeasurementEntity buildEntity(
            QuantityDTO thisQty, QuantityDTO thatQty, String operation) {
        QuantityMeasurementEntity e = new QuantityMeasurementEntity();
        e.setThisValue(thisQty.value != null ? thisQty.value : 0);
        e.setThisUnit(thisQty.unit);
        e.setThisMeasurementType(thisQty.measurementType);
        e.setThatValue(thatQty.value != null ? thatQty.value : 0);
        e.setThatUnit(thatQty.unit);
        e.setThatMeasurementType(thatQty.measurementType);
        e.setOperation(operation.toUpperCase());
        return e;
    }
}
