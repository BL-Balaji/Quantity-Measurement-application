package com.qm.measurement.controller;

import com.qm.measurement.model.ConversionResult;
import com.qm.measurement.service.ConversionService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * UC18 – Conversion REST Controller
 * Exposes unit conversion endpoints for length, temperature, weight, and volume.
 *
 * All endpoints accessible via API Gateway at:
 *   http://localhost:8080/api/convert/...
 * Or directly at:
 *   http://localhost:8081/api/convert/...
 */
@RestController
@RequestMapping("/api/convert")
public class ConversionController {

    private static final Logger log = LoggerFactory.getLogger(ConversionController.class);

    @Autowired
    private ConversionService conversionService;

    /**
     * GET /api/convert/length?from=km&to=miles&value=10
     * Optional: &userId=42 to save history
     */
    @GetMapping("/length")
    public ConversionResult convertLength(
            @RequestParam String from,
            @RequestParam String to,
            @RequestParam double value,
            @RequestParam(required = false) Long userId) {
        log.info("GET /api/convert/length from={} to={} value={}", from, to, value);
        return conversionService.convertLength(from, to, value, userId);
    }

    /**
     * GET /api/convert/temperature?from=C&to=F&value=100
     */
    @GetMapping("/temperature")
    public ConversionResult convertTemperature(
            @RequestParam String from,
            @RequestParam String to,
            @RequestParam double value,
            @RequestParam(required = false) Long userId) {
        log.info("GET /api/convert/temperature from={} to={} value={}", from, to, value);
        return conversionService.convertTemperature(from, to, value, userId);
    }

    /**
     * GET /api/convert/weight?from=kg&to=lbs&value=70
     */
    @GetMapping("/weight")
    public ConversionResult convertWeight(
            @RequestParam String from,
            @RequestParam String to,
            @RequestParam double value,
            @RequestParam(required = false) Long userId) {
        log.info("GET /api/convert/weight from={} to={} value={}", from, to, value);
        return conversionService.convertWeight(from, to, value, userId);
    }

    /**
     * GET /api/convert/volume?from=L&to=gallons&value=5
     */
    @GetMapping("/volume")
    public ConversionResult convertVolume(
            @RequestParam String from,
            @RequestParam String to,
            @RequestParam double value,
            @RequestParam(required = false) Long userId) {
        log.info("GET /api/convert/volume from={} to={} value={}", from, to, value);
        return conversionService.convertVolume(from, to, value, userId);
    }

    /**
     * GET /api/convert/health
     * Simple health check endpoint.
     */
    @GetMapping("/health")
    public String health() {
        return "measurement-service is UP";
    }
}
