package com.bridgelabz.enums;

import com.bridgelabz.interfaces.IMeasurable;
import com.bridgelabz.interfaces.SupportsArithmetic;

/**
 * Weight units. KILOGRAM is the base unit (factor = 1.0).
 *
 * Conversion table:
 *   1 GRAM  = 0.001 KG
 *   1 POUND = 0.453592 KG
 */
public enum WeightUnit implements IMeasurable {

    KILOGRAM(1.0),
    GRAM(0.001),
    POUND(0.453592);

    /** How many kilograms this unit equals. */
    private final double factorToKilogram;

    WeightUnit(double factorToKilogram) {
        this.factorToKilogram = factorToKilogram;
    }

    /** Indicates that weight supports arithmetic operations. */
    SupportsArithmetic supportsArithmetic = () -> true;

    /** Converts a value in this unit to the base unit (KILOGRAM). */
    @Override
    public double toBaseUnit(double value) {
        return value * factorToKilogram;
    }

    /** Converts a value in the base unit (KILOGRAM) back to this unit. */
    @Override
    public double fromBaseUnit(double baseValue) {
        return baseValue / factorToKilogram;
    }

    public double getConversionFactor() {
        return factorToKilogram;
    }

    @Override
    public String getUnitName() {
        return name();
    }

    @Override
    public String getMeasurementType() {
        return "WEIGHT";
    }
}
