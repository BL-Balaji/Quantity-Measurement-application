package com.bridgelabz.service;

import com.bridgelabz.dto.QuantityDTO;
import com.bridgelabz.enums.*;
import com.bridgelabz.exception.QuantityMeasurementException;
import com.bridgelabz.interfaces.IMeasurable;
import com.bridgelabz.model.QuantityMeasurementEntity;
import com.bridgelabz.repository.IQuantityMeasurementRepository;
import com.bridgelabz.repository.QuantityMeasurementCacheRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * UC16 – QuantityMeasurementServiceImpl
 *
 * Business logic layer.  The repository is injected via constructor,
 * allowing the caller to choose between the in-memory cache and the
 * JDBC-backed database repository without changing service logic.
 */
public class QuantityMeasurementServiceImpl implements IQuantityMeasurementService {

    private static final Logger logger =
            LoggerFactory.getLogger(QuantityMeasurementServiceImpl.class);

    private final IQuantityMeasurementRepository repo;

    /** Default constructor – uses the in-memory cache (UC15 backward compat). */
    public QuantityMeasurementServiceImpl() {
        this(QuantityMeasurementCacheRepository.getInstance());
    }

    /** DI constructor – caller supplies the repository implementation. */
    public QuantityMeasurementServiceImpl(IQuantityMeasurementRepository repo) {
        this.repo = repo;
        logger.info("QuantityMeasurementServiceImpl initialised with {}",
                repo.getClass().getSimpleName());
    }

    // ----------------------------------------------------------------
    // IQuantityMeasurementService
    // ----------------------------------------------------------------

    @Override
    public double add(QuantityDTO a, QuantityDTO b) {
        logger.debug("add() called: {} {} + {} {}", a.value, a.unit, b.value, b.unit);

        IMeasurable unitA = resolveUnit(a.unit);
        IMeasurable unitB = resolveUnit(b.unit);

        validateSameType(unitA, unitB);
        unitA.validateOperationSupport("add");

        double result = unitA.toBaseUnit(a.value) + unitB.toBaseUnit(b.value);

        QuantityMeasurementEntity entity =
                new QuantityMeasurementEntity(result, "ADD", unitA.getMeasurementType());
        repo.save(entity);

        logger.info("add() result={} ({})", result, unitA.getMeasurementType());
        return result;
    }

    @Override
    public boolean compare(QuantityDTO a, QuantityDTO b) {
        logger.debug("compare() called: {} {} vs {} {}", a.value, a.unit, b.value, b.unit);

        IMeasurable unitA = resolveUnit(a.unit);
        IMeasurable unitB = resolveUnit(b.unit);

        double valA = unitA.toBaseUnit(a.value);
        double valB = unitB.toBaseUnit(b.value);

        boolean equal = Double.compare(valA, valB) == 0;
        logger.info("compare() result={} ({} vs {})", equal, valA, valB);
        return equal;
    }

    // ----------------------------------------------------------------
    // Private helpers
    // ----------------------------------------------------------------

    /**
     * Resolves a unit name string to the matching {@link IMeasurable} enum constant.
     * Tries each category in order; throws {@link QuantityMeasurementException}
     * if none match.
     */
    private IMeasurable resolveUnit(String unit) {
        try { return LengthUnit.valueOf(unit); }      catch (Exception ignored) {}
        try { return WeightUnit.valueOf(unit); }      catch (Exception ignored) {}
        try { return VolumeUnit.valueOf(unit); }      catch (Exception ignored) {}
        try { return TemperatureUnit.valueOf(unit); } catch (Exception ignored) {}

        throw new QuantityMeasurementException("Invalid unit: " + unit);
    }

    private void validateSameType(IMeasurable unitA, IMeasurable unitB) {
        if (!unitA.getMeasurementType().equals(unitB.getMeasurementType())) {
            throw new QuantityMeasurementException(
                    "Cannot operate on different measurement types: "
                    + unitA.getMeasurementType() + " and " + unitB.getMeasurementType());
        }
    }
}
