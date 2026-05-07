package com.bridgelabz.service;

import com.bridgelabz.dto.QuantityDTO;
import com.bridgelabz.repository.QuantityMeasurementCacheRepository;
import com.bridgelabz.repository.QuantityMeasurementDatabaseRepository;
import com.bridgelabz.util.ConnectionPool;
import org.junit.jupiter.api.*;

import static org.junit.jupiter.api.Assertions.*;

/**
 * UC16 – Service layer tests.
 * Covers both cache-backed and database-backed service instances.
 */
class QuantityMeasurementServiceTest {

    // ----------------------------------------------------------------
    // Cache-backed service (UC15 backward compat)
    // ----------------------------------------------------------------

    private final IQuantityMeasurementService cacheService =
            new QuantityMeasurementServiceImpl(QuantityMeasurementCacheRepository.getInstance());

    @Test
    void givenSameLengthUnits_whenCompared_shouldReturnTrue() {
        QuantityDTO q1 = dto(1, "FEET");
        QuantityDTO q2 = dto(12, "INCH");
        assertTrue(cacheService.compare(q1, q2));
    }

    @Test
    void givenLengthUnits_whenAdded_shouldReturnSumInBaseUnit() {
        QuantityDTO q1 = dto(1, "FEET");
        QuantityDTO q2 = dto(12, "INCH");
        assertEquals(24.0, cacheService.add(q1, q2));
    }

    @Test
    void givenDifferentTypes_whenAdd_shouldThrowException() {
        QuantityDTO q1 = dto(1, "FEET");
        QuantityDTO q2 = dto(1, "KG");   // invalid unit → exception
        assertThrows(RuntimeException.class, () -> cacheService.add(q1, q2));
    }

    @Test
    void givenWeightUnits_whenAdded_shouldReturnSumInKilogram() {
        QuantityDTO q1 = dto(1, "KILOGRAM");
        QuantityDTO q2 = dto(500, "GRAM");
        assertEquals(1.5, cacheService.add(q1, q2), 1e-9);
    }

    @Test
    void givenVolumeUnits_whenAdded_shouldReturnSumInLitre() {
        QuantityDTO q1 = dto(1, "GALLON");
        QuantityDTO q2 = dto(1000, "MILLILITRE");
        assertEquals(4.78541, cacheService.add(q1, q2), 1e-4);
    }

    // ----------------------------------------------------------------
    // Database-backed service (UC16)
    // ----------------------------------------------------------------

    private static IQuantityMeasurementService dbService;

    @BeforeAll
    static void setUpDb() {
        ConnectionPool.reset();
        dbService = new QuantityMeasurementServiceImpl(
                new QuantityMeasurementDatabaseRepository());
    }

    @AfterAll
    static void tearDownDb() {
        ConnectionPool.reset();
    }

    @Test
    void givenDatabaseRepo_whenAdd_shouldPersistAndReturnResult() {
        QuantityDTO q1 = dto(2, "FEET");
        QuantityDTO q2 = dto(24, "INCH");
        assertEquals(48.0, dbService.add(q1, q2));
    }

    @Test
    void givenDatabaseRepo_whenCompare_shouldReturnCorrectResult() {
        QuantityDTO q1 = dto(1, "YARD");
        QuantityDTO q2 = dto(36, "INCH");
        assertTrue(dbService.compare(q1, q2));
    }

    // ----------------------------------------------------------------
    // Helper
    // ----------------------------------------------------------------
    private QuantityDTO dto(double value, String unit) {
        QuantityDTO dto = new QuantityDTO();
        dto.value = value;
        dto.unit = unit;
        return dto;
    }
}
