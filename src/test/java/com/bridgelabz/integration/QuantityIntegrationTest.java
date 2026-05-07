package com.bridgelabz.integration;

import com.bridgelabz.controller.QuantityMeasurementController;
import com.bridgelabz.dto.QuantityDTO;
import com.bridgelabz.model.QuantityMeasurementEntity;
import com.bridgelabz.repository.IQuantityMeasurementRepository;
import com.bridgelabz.repository.QuantityMeasurementDatabaseRepository;
import com.bridgelabz.util.ConnectionPool;
import org.junit.jupiter.api.*;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * UC16 – End-to-end integration tests.
 * Verifies the full Controller → Service → Repository → H2 DB flow.
 */
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class QuantityIntegrationTest {

    private static IQuantityMeasurementRepository repo;
    private static QuantityMeasurementController controller;

    @BeforeAll
    static void setUp() {
        ConnectionPool.reset();
        repo = new QuantityMeasurementDatabaseRepository();
        controller = new QuantityMeasurementController(repo);
    }

    @BeforeEach
    void cleanDb() {
        repo.deleteAll();
    }

    @AfterAll
    static void tearDown() {
        repo.releaseResources();
        ConnectionPool.reset();
    }

    // ----------------------------------------------------------------

    @Test
    @Order(1)
    void givenFullFlow_whenAdd_shouldWorkEndToEnd() {
        double result = controller.add(dto(1, "FEET"), dto(12, "INCH"));
        assertEquals(24.0, result);
    }

    @Test
    @Order(2)
    void givenFullFlow_whenAdd_shouldPersistToDatabase() {
        controller.add(dto(1, "FEET"), dto(12, "INCH"));

        List<QuantityMeasurementEntity> all = repo.getAll();
        assertEquals(1, all.size());
        assertEquals(24.0, all.get(0).resultValue);
        assertEquals("ADD", all.get(0).operation);
        assertEquals("LENGTH", all.get(0).measurementType);
    }

    @Test
    @Order(3)
    void givenMultipleOperations_whenQueryByOperation_shouldFilterCorrectly() {
        controller.add(dto(1, "FEET"), dto(12, "INCH"));
        controller.add(dto(1, "KILOGRAM"), dto(500, "GRAM"));
        controller.compare(dto(1, "FEET"), dto(12, "INCH"));

        // Only ADD operations are persisted (compare does not save)
        List<QuantityMeasurementEntity> addOps = repo.getMeasurementsByOperation("ADD");
        assertEquals(2, addOps.size());
    }

    @Test
    @Order(4)
    void givenMultipleTypes_whenQueryByType_shouldFilterCorrectly() {
        controller.add(dto(1, "FEET"), dto(12, "INCH"));
        controller.add(dto(1, "KILOGRAM"), dto(500, "GRAM"));
        controller.add(dto(1, "GALLON"), dto(1000, "MILLILITRE"));

        List<QuantityMeasurementEntity> lengthOps = repo.getMeasurementsByType("LENGTH");
        assertEquals(1, lengthOps.size());
        assertEquals("LENGTH", lengthOps.get(0).measurementType);
    }

    @Test
    @Order(5)
    void givenSavedEntities_whenGetTotalCount_shouldReturnCorrectCount() {
        controller.add(dto(1, "FEET"), dto(12, "INCH"));
        controller.add(dto(1, "KILOGRAM"), dto(500, "GRAM"));

        assertEquals(2, repo.getTotalCount());
    }

    @Test
    @Order(6)
    void givenSavedEntities_whenDeleteAll_shouldClearDatabase() {
        controller.add(dto(1, "FEET"), dto(12, "INCH"));
        repo.deleteAll();
        assertEquals(0, repo.getTotalCount());
    }

    @Test
    @Order(7)
    void givenWeightUnits_whenAdded_shouldReturnCorrectSum() {
        double result = controller.add(dto(2, "KILOGRAM"), dto(500, "GRAM"));
        assertEquals(2.5, result, 1e-9);
    }

    @Test
    @Order(8)
    void givenVolumeUnits_whenAdded_shouldReturnCorrectSum() {
        double result = controller.add(dto(1, "GALLON"), dto(1000, "MILLILITRE"));
        assertEquals(4.78541, result, 1e-4);
    }

    @Test
    @Order(9)
    void givenPoolStatistics_shouldReturnNonEmptyString() {
        String stats = repo.getPoolStatistics();
        assertNotNull(stats);
        assertFalse(stats.isBlank());
    }

    @Test
    @Order(10)
    void givenCacheAndDatabaseRepos_shouldBehaveIdentically() {
        // Database result
        double dbResult = controller.add(dto(1, "FEET"), dto(12, "INCH"));

        // Cache result
        com.bridgelabz.repository.QuantityMeasurementCacheRepository cacheRepo =
                com.bridgelabz.repository.QuantityMeasurementCacheRepository.getInstance();
        QuantityMeasurementController cacheController =
                new QuantityMeasurementController(cacheRepo);
        double cacheResult = cacheController.add(dto(1, "FEET"), dto(12, "INCH"));

        assertEquals(dbResult, cacheResult);
    }

    // ----------------------------------------------------------------
    private QuantityDTO dto(double value, String unit) {
        QuantityDTO d = new QuantityDTO();
        d.value = value;
        d.unit = unit;
        return d;
    }
}
