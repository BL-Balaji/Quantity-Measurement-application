package com.qm.measurement;

import com.qm.measurement.client.UserServiceClient;
import com.qm.measurement.model.ConversionResult;
import com.qm.measurement.service.ConversionService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import static org.junit.jupiter.api.Assertions.*;

/**
 * UC18 – Unit tests for ConversionService.
 * UserServiceClient is mocked to isolate conversion logic.
 */
class ConversionServiceTest {

    @InjectMocks
    private ConversionService conversionService;

    @Mock
    private UserServiceClient userServiceClient;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    // ----------------------------------------------------------------
    // Length
    // ----------------------------------------------------------------
    @Test
    void givenKmToMiles_whenConvert_shouldReturnCorrectResult() {
        ConversionResult result = conversionService.convertLength("km", "miles", 10.0, null);
        assertEquals(6.21371, result.getResultValue(), 0.0001);
        assertEquals("LENGTH", result.getMeasurementType());
    }

    @Test
    void givenMilesToKm_whenConvert_shouldReturnCorrectResult() {
        ConversionResult result = conversionService.convertLength("miles", "km", 1.0, null);
        assertEquals(1.60934, result.getResultValue(), 0.0001);
    }

    @Test
    void givenFeetToInches_whenConvert_shouldReturn12() {
        ConversionResult result = conversionService.convertLength("feet", "inches", 1.0, null);
        assertEquals(12.0, result.getResultValue(), 0.0001);
    }

    // ----------------------------------------------------------------
    // Temperature
    // ----------------------------------------------------------------
    @Test
    void givenCelsiusToFahrenheit_whenConvert_shouldReturn212() {
        ConversionResult result = conversionService.convertTemperature("C", "F", 100.0, null);
        assertEquals(212.0, result.getResultValue(), 0.0001);
        assertEquals("TEMPERATURE", result.getMeasurementType());
    }

    @Test
    void givenFahrenheitToCelsius_whenConvert_shouldReturn0() {
        ConversionResult result = conversionService.convertTemperature("F", "C", 32.0, null);
        assertEquals(0.0, result.getResultValue(), 0.0001);
    }

    // ----------------------------------------------------------------
    // Weight
    // ----------------------------------------------------------------
    @Test
    void givenKgToLbs_whenConvert_shouldReturnCorrectResult() {
        ConversionResult result = conversionService.convertWeight("kg", "lbs", 1.0, null);
        assertEquals(2.20462, result.getResultValue(), 0.0001);
        assertEquals("WEIGHT", result.getMeasurementType());
    }

    // ----------------------------------------------------------------
    // Volume
    // ----------------------------------------------------------------
    @Test
    void givenLitresToGallons_whenConvert_shouldReturnCorrectResult() {
        ConversionResult result = conversionService.convertVolume("L", "gallons", 1.0, null);
        assertEquals(0.264172, result.getResultValue(), 0.0001);
        assertEquals("VOLUME", result.getMeasurementType());
    }

    // ----------------------------------------------------------------
    // Invalid conversion
    // ----------------------------------------------------------------
    @Test
    void givenUnsupportedConversion_whenConvert_shouldThrowException() {
        assertThrows(IllegalArgumentException.class,
                () -> conversionService.convertLength("km", "parsec", 1.0, null));
    }
}
