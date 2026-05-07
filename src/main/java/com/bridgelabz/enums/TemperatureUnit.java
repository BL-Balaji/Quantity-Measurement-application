package com.bridgelabz.enums;

import com.bridgelabz.interfaces.IMeasurable;
import com.bridgelabz.interfaces.SupportsArithmetic;

import java.util.function.Function;

/**
 * Temperature units. CELSIUS is the base unit.
 * Temperature does NOT support arithmetic operations (add/subtract).
 *
 * Conversion formulas:
 *   FAHRENHEIT → CELSIUS : (F - 32) * 5/9
 *   KELVIN     → CELSIUS : K - 273.15
 */
public enum TemperatureUnit implements IMeasurable {

    CELSIUS(c -> c, c -> c),

    FAHRENHEIT(f -> (f - 32) * 5.0 / 9.0, c -> (c * 9.0 / 5.0) + 32),

    KELVIN(k -> k - 273.15, c -> c + 273.15);

    private final Function<Double, Double> toCelsius;
    private final Function<Double, Double> fromCelsius;

    /** Indicates that temperature does NOT support arithmetic operations. */
    SupportsArithmetic supportsArithmetic = () -> false;

    TemperatureUnit(Function<Double, Double> toCelsius,
                    Function<Double, Double> fromCelsius) {
        this.toCelsius = toCelsius;
        this.fromCelsius = fromCelsius;
    }

    /** Converts a value in this unit to the base unit (CELSIUS). */
    @Override
    public double toBaseUnit(double value) {
        return toCelsius.apply(value);
    }

    /** Converts a value in the base unit (CELSIUS) back to this unit. */
    @Override
    public double fromBaseUnit(double baseValue) {
        return fromCelsius.apply(baseValue);
    }

    /**
     * Temperature does not support arithmetic operations.
     * Throws UnsupportedOperationException for any arithmetic attempt.
     */
    @Override
    public void validateOperationSupport(String operation) {
        throw new UnsupportedOperationException(
                "Operation '" + operation + "' is not supported for Temperature."
        );
    }

    @Override
    public String getUnitName() {
        return name();
    }

    @Override
    public String getMeasurementType() {
        return "TEMPERATURE";
    }
}
