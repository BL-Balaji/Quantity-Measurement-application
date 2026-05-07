package com.bridgelabz.enums;

import com.bridgelabz.interfaces.IMeasurable;
import com.bridgelabz.interfaces.SupportsArithmetic;

/**
 * Volume units. LITRE is the base unit (factor = 1.0).
 *
 * Conversion table:
 *   1 MILLILITRE = 0.001 L
 *   1 GALLON     = 3.78541 L
 */
public enum VolumeUnit implements IMeasurable {

    LITRE(1.0),
    MILLILITRE(0.001),
    GALLON(3.78541);

    /** How many litres this unit equals. */
    private final double factorToLitre;

    VolumeUnit(double factorToLitre) {
        this.factorToLitre = factorToLitre;
    }

    /** Indicates that volume supports arithmetic operations. */
    SupportsArithmetic supportsArithmetic = () -> true;

    /** Converts a value in this unit to the base unit (LITRE). */
    @Override
    public double toBaseUnit(double value) {
        return value * factorToLitre;
    }

    /** Converts a value in the base unit (LITRE) back to this unit. */
    @Override
    public double fromBaseUnit(double baseValue) {
        return baseValue / factorToLitre;
    }

    public double getConversionFactor() {
        return factorToLitre;
    }

    @Override
    public String getUnitName() {
        return name();
    }

    @Override
    public String getMeasurementType() {
        return "VOLUME";
    }
}
