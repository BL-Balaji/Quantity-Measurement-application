package com.bridgelabz.enums;

import com.bridgelabz.interfaces.IMeasurable;
import com.bridgelabz.interfaces.SupportsArithmetic;

/**
 * Length units. INCH is the base unit (factor = 1.0).
 * All other units store their equivalent value in inches.
 *
 * Conversion table:
 *   1 FEET  = 12 INCH
 *   1 YARD  = 36 INCH
 *   1 CM    = 0.393701 INCH
 */
public enum LengthUnit implements IMeasurable {

    INCH(1.0),
    FEET(12.0),
    YARD(36.0),
    CENTIMETER(0.393701);

    /** How many inches this unit equals. */
    private final double factorToInch;

    LengthUnit(double factorToInch) {
        this.factorToInch = factorToInch;
    }

    /** Indicates that length supports arithmetic operations. */
    SupportsArithmetic supportsArithmetic = () -> true;

    /** Converts a value in this unit to the base unit (INCH). */
    @Override
    public double toBaseUnit(double value) {
        return value * factorToInch;
    }

    /** Converts a value in the base unit (INCH) back to this unit. */
    @Override
    public double fromBaseUnit(double baseValue) {
        return baseValue / factorToInch;
    }

    public double getConversionFactor() {
        return factorToInch;
    }

    @Override
    public String getUnitName() {
        return name();
    }

    @Override
    public String getMeasurementType() {
        return "LENGTH";
    }
}
