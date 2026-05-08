package com.qm.measurement.service;

import com.qm.measurement.client.UserServiceClient;
import com.qm.measurement.model.ConversionHistoryRequest;
import com.qm.measurement.model.ConversionResult;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * UC18 – Conversion Service
 * Performs unit conversions and optionally saves history to user-service via Feign.
 */
@Service
public class ConversionService {

    private static final Logger log = LoggerFactory.getLogger(ConversionService.class);

    @Autowired
    private UserServiceClient userServiceClient;

    // ----------------------------------------------------------------
    // Length conversions
    // ----------------------------------------------------------------
    public ConversionResult convertLength(String from, String to, double value, Long userId) {
        log.info("Converting length: {} {} -> {}", value, from, to);

        double result = performLengthConversion(from, to, value);

        // Save to user history if userId is provided
        if (userId != null) {
            saveToHistory(userId, "LENGTH", from, to, value, result);
        }

        return new ConversionResult(from, to, value, result, "LENGTH", "Success");
    }

    private double performLengthConversion(String from, String to, double value) {
        // km ↔ miles
        if (from.equalsIgnoreCase("km") && to.equalsIgnoreCase("miles")) {
            return value * 0.621371;
        }
        if (from.equalsIgnoreCase("miles") && to.equalsIgnoreCase("km")) {
            return value / 0.621371;
        }
        // feet ↔ inches
        if (from.equalsIgnoreCase("feet") && to.equalsIgnoreCase("inches")) {
            return value * 12;
        }
        if (from.equalsIgnoreCase("inches") && to.equalsIgnoreCase("feet")) {
            return value / 12;
        }
        throw new IllegalArgumentException("Unsupported length conversion: " + from + " -> " + to);
    }

    // ----------------------------------------------------------------
    // Temperature conversions
    // ----------------------------------------------------------------
    public ConversionResult convertTemperature(String from, String to, double value, Long userId) {
        log.info("Converting temperature: {} {} -> {}", value, from, to);

        double result = performTemperatureConversion(from, to, value);

        if (userId != null) {
            saveToHistory(userId, "TEMPERATURE", from, to, value, result);
        }

        return new ConversionResult(from, to, value, result, "TEMPERATURE", "Success");
    }

    private double performTemperatureConversion(String from, String to, double value) {
        // C ↔ F
        if (from.equalsIgnoreCase("C") && to.equalsIgnoreCase("F")) {
            return (value * 9.0 / 5.0) + 32;
        }
        if (from.equalsIgnoreCase("F") && to.equalsIgnoreCase("C")) {
            return (value - 32) * 5.0 / 9.0;
        }
        throw new IllegalArgumentException("Unsupported temperature conversion: " + from + " -> " + to);
    }

    // ----------------------------------------------------------------
    // Weight conversions
    // ----------------------------------------------------------------
    public ConversionResult convertWeight(String from, String to, double value, Long userId) {
        log.info("Converting weight: {} {} -> {}", value, from, to);

        double result = performWeightConversion(from, to, value);

        if (userId != null) {
            saveToHistory(userId, "WEIGHT", from, to, value, result);
        }

        return new ConversionResult(from, to, value, result, "WEIGHT", "Success");
    }

    private double performWeightConversion(String from, String to, double value) {
        // kg ↔ lbs
        if (from.equalsIgnoreCase("kg") && to.equalsIgnoreCase("lbs")) {
            return value * 2.20462;
        }
        if (from.equalsIgnoreCase("lbs") && to.equalsIgnoreCase("kg")) {
            return value / 2.20462;
        }
        throw new IllegalArgumentException("Unsupported weight conversion: " + from + " -> " + to);
    }

    // ----------------------------------------------------------------
    // Volume conversions
    // ----------------------------------------------------------------
    public ConversionResult convertVolume(String from, String to, double value, Long userId) {
        log.info("Converting volume: {} {} -> {}", value, from, to);

        double result = performVolumeConversion(from, to, value);

        if (userId != null) {
            saveToHistory(userId, "VOLUME", from, to, value, result);
        }

        return new ConversionResult(from, to, value, result, "VOLUME", "Success");
    }

    private double performVolumeConversion(String from, String to, double value) {
        // L ↔ gallons
        if (from.equalsIgnoreCase("L") && to.equalsIgnoreCase("gallons")) {
            return value * 0.264172;
        }
        if (from.equalsIgnoreCase("gallons") && to.equalsIgnoreCase("L")) {
            return value / 0.264172;
        }
        throw new IllegalArgumentException("Unsupported volume conversion: " + from + " -> " + to);
    }

    // ----------------------------------------------------------------
    // Save to user-service via Feign
    // ----------------------------------------------------------------
    private void saveToHistory(Long userId, String type, String from, String to,
                                double input, double output) {
        try {
            ConversionHistoryRequest req =
                    new ConversionHistoryRequest(type, from, to, input, output);
            userServiceClient.saveHistory(userId, req);
            log.info("History saved for user {}", userId);
        } catch (Exception ex) {
            log.warn("Failed to save history for user {}: {}", userId, ex.getMessage());
            // Graceful degradation – conversion still succeeds
        }
    }
}
