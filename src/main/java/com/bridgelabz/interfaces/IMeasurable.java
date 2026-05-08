package com.bridgelabz.interfaces;

/**
 * Interface for all measurable units.
 * Each unit must be able to convert to/from its base unit,
 * identify its measurement type, and provide its name.
 */
public interface IMeasurable {

    /** Returns the name of this unit (e.g., "FEET", "KILOGRAM"). */
    String getUnitName();

    /**
     * Returns the measurement category (e.g., "LENGTH", "WEIGHT",
     * "VOLUME", "TEMPERATURE"). Used to validate that two quantities
     * belong to the same category before comparing or adding them.
     */
    String getMeasurementType();

    /**
     * Converts the given value (in this unit) to the base unit of
     * the measurement category.
     */
    double toBaseUnit(double value);

    /**
     * Converts a value expressed in the base unit back to this unit.
     */
    double fromBaseUnit(double baseValue);

    /**
     * Hook for units that do not support arithmetic operations
     * (e.g., Temperature). Default implementation is a no-op.
     */
    default void validateOperationSupport(String operation) {
        // no-op by default; override in units that forbid arithmetic
    }
}
