package com.bridgelabz.service;

import com.bridgelabz.dto.QuantityDTO;
import com.bridgelabz.enums.*;
import com.bridgelabz.exception.QuantityMeasurementException;
import com.bridgelabz.interfaces.IMeasurable;
import com.bridgelabz.model.QuantityMeasurementEntity;
import com.bridgelabz.repository.*;

/**
 * Service implementation for quantity measurement operations.
 * Resolves unit strings to IMeasurable instances, validates compatibility,
 * and delegates persistence to the repository.
 */
public class QuantityMeasurementServiceImpl implements IQuantityMeasurementService {

    private final IQuantityMeasurementRepository repo =
            QuantityMeasurementCacheRepository.getInstance();

    /**
     * Resolves a unit name string to the corresponding IMeasurable enum constant.
     * Tries each unit category in order; throws if none match.
     */
    private IMeasurable getUnit(String unit) {
        try { return LengthUnit.valueOf(unit); }      catch (Exception ignored) {}
        try { return WeightUnit.valueOf(unit); }      catch (Exception ignored) {}
        try { return VolumeUnit.valueOf(unit); }      catch (Exception ignored) {}
        try { return TemperatureUnit.valueOf(unit); } catch (Exception ignored) {}

        throw new QuantityMeasurementException("Invalid unit: " + unit);
    }

    /**
     * Adds two quantities and returns the result in the base unit of their
     * measurement type. Both quantities must belong to the same measurement
     * category (e.g., both LENGTH), and the category must support arithmetic.
     */
    @Override
    public double add(QuantityDTO a, QuantityDTO b) {
        IMeasurable unitA = getUnit(a.unit);
        IMeasurable unitB = getUnit(b.unit);

        if (!unitA.getMeasurementType().equals(unitB.getMeasurementType())) {
            throw new QuantityMeasurementException(
                    "Cannot add different measurement types: "
                    + unitA.getMeasurementType() + " and " + unitB.getMeasurementType());
        }

        // Throws UnsupportedOperationException for Temperature
        unitA.validateOperationSupport("add");

        double result = unitA.toBaseUnit(a.value) + unitB.toBaseUnit(b.value);

        repo.save(new QuantityMeasurementEntity(result, "ADD"));
        return result;
    }

    /**
     * Compares two quantities by converting both to their base unit and
     * checking for equality. Both quantities must belong to the same
     * measurement category.
     */
    @Override
    public boolean compare(QuantityDTO a, QuantityDTO b) {
        IMeasurable unitA = getUnit(a.unit);
        IMeasurable unitB = getUnit(b.unit);

        double valA = unitA.toBaseUnit(a.value);
        double valB = unitB.toBaseUnit(b.value);

        return Double.compare(valA, valB) == 0;
    }
}
