package com.bridgelabz.interfaces;

/**
 * Functional interface to indicate whether a unit supports arithmetic operations.
 * Length, Weight, and Volume units support arithmetic (add/subtract).
 * Temperature does NOT support arithmetic.
 */
@FunctionalInterface
public interface SupportsArithmetic {
    boolean supportsArithmetic();
}
