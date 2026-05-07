package com.bridgelabz.repository;

import com.bridgelabz.model.QuantityMeasurementEntity;
import com.bridgelabz.util.ApplicationConfig;
import com.bridgelabz.util.ConnectionPool;
import org.junit.jupiter.api.*;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * UC16 – Unit tests for QuantityMeasurementDatabaseRepository.
 * Uses H2 in-memory database (configured via test application.properties).
 */
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class QuantityMeasurementDatabaseRepositoryTest {

    private static IQuantityMeasurementRepository repo;

    @BeforeAll
    static void setUp() {
        // Reset singleton so test config is picked up
        ConnectionPool.reset();
        repo = new QuantityMeasurementDatabaseRepository();
    }

    @BeforeEach
    void cleanUp() {
        repo.deleteAll();
    }

    @AfterAll
    static void tearDown() {
        repo.releaseResources();
        ConnectionPool.reset();
    }

    // ----------------------------------------------------------------
    // save / getAll
    // ----------------------------------------------------------------

    @Test
    @Order(1)
    void givenEntity_whenSaved_shouldBeRetrievable() {
        QuantityMeasurementEntity entity =
                new QuantityMeasurementEntity(24.0, "ADD", "LENGTH");
        repo.save(entity);

        List<QuantityMeasurementEntity> all = repo.getAll();
        assertEquals(1, all.size());
        assertEquals(24.0, all.get(0).resultValue);
        assertEquals("ADD", all.get(0).operation);
        assertEquals("LENGTH", all.get(0).measurementType);
    }

    @Test
    @Order(2)
    void givenMultipleEntities_whenGetAll_shouldReturnAll() {
        repo.save(new QuantityMeasurementEntity(10.0, "ADD", "LENGTH"));
        repo.save(new QuantityMeasurementEntity(2.5, "ADD", "WEIGHT"));
        repo.save(new QuantityMeasurementEntity(5.0, "COMPARE", "LENGTH"));

        assertEquals(3, repo.getAll().size());
    }

    // ----------------------------------------------------------------
    // getMeasurementsByOperation
    // ----------------------------------------------------------------

    @Test
    @Order(3)
    void givenEntitiesWithDifferentOperations_whenQueryByOperation_shouldFilter() {
        repo.save(new QuantityMeasurementEntity(10.0, "ADD", "LENGTH"));
        repo.save(new QuantityMeasurementEntity(1.0, "COMPARE", "LENGTH"));
        repo.save(new QuantityMeasurementEntity(5.0, "ADD", "WEIGHT"));

        List<QuantityMeasurementEntity> addOps = repo.getMeasurementsByOperation("ADD");
        assertEquals(2, addOps.size());
        addOps.forEach(e -> assertEquals("ADD", e.operation));
    }

    // ----------------------------------------------------------------
    // getMeasurementsByType
    // ----------------------------------------------------------------

    @Test
    @Order(4)
    void givenEntitiesWithDifferentTypes_whenQueryByType_shouldFilter() {
        repo.save(new QuantityMeasurementEntity(24.0, "ADD", "LENGTH"));
        repo.save(new QuantityMeasurementEntity(2.5, "ADD", "WEIGHT"));
        repo.save(new QuantityMeasurementEntity(12.0, "ADD", "LENGTH"));

        List<QuantityMeasurementEntity> lengthOps = repo.getMeasurementsByType("LENGTH");
        assertEquals(2, lengthOps.size());
        lengthOps.forEach(e -> assertEquals("LENGTH", e.measurementType));
    }

    // ----------------------------------------------------------------
    // getTotalCount
    // ----------------------------------------------------------------

    @Test
    @Order(5)
    void givenSavedEntities_whenGetTotalCount_shouldReturnCorrectCount() {
        repo.save(new QuantityMeasurementEntity(1.0, "ADD", "LENGTH"));
        repo.save(new QuantityMeasurementEntity(2.0, "ADD", "WEIGHT"));

        assertEquals(2, repo.getTotalCount());
    }

    // ----------------------------------------------------------------
    // deleteAll
    // ----------------------------------------------------------------

    @Test
    @Order(6)
    void givenSavedEntities_whenDeleteAll_shouldReturnZeroCount() {
        repo.save(new QuantityMeasurementEntity(1.0, "ADD", "LENGTH"));
        repo.save(new QuantityMeasurementEntity(2.0, "ADD", "WEIGHT"));

        repo.deleteAll();
        assertEquals(0, repo.getTotalCount());
    }

    // ----------------------------------------------------------------
    // Pool statistics
    // ----------------------------------------------------------------

    @Test
    @Order(7)
    void whenGetPoolStatistics_shouldReturnNonEmptyString() {
        String stats = repo.getPoolStatistics();
        assertNotNull(stats);
        assertFalse(stats.isBlank());
    }

    // ----------------------------------------------------------------
    // SQL injection prevention
    // ----------------------------------------------------------------

    @Test
    @Order(8)
    void givenSQLInjectionInput_whenQueryByOperation_shouldTreatAsLiteral() {
        repo.save(new QuantityMeasurementEntity(1.0, "ADD", "LENGTH"));

        // Injection attempt – should return empty list, not all rows
        List<QuantityMeasurementEntity> result =
                repo.getMeasurementsByOperation("ADD' OR '1'='1");
        assertTrue(result.isEmpty(),
                "SQL injection attempt should return no results");
    }

    // ----------------------------------------------------------------
    // Error entity
    // ----------------------------------------------------------------

    @Test
    @Order(9)
    void givenErrorEntity_whenSaved_shouldBeRetrievable() {
        QuantityMeasurementEntity error =
                new QuantityMeasurementEntity("Invalid unit: XYZ");
        repo.save(error);

        List<QuantityMeasurementEntity> all = repo.getAll();
        assertEquals(1, all.size());
        assertTrue(all.get(0).isError);
    }

    // ----------------------------------------------------------------
    // Schema tables exist
    // ----------------------------------------------------------------

    @Test
    @Order(10)
    void givenDatabase_whenInitialised_schemaTablesShouldExist() {
        // If schema was not created, save() would throw – this test
        // verifies the happy path implicitly via a successful save.
        assertDoesNotThrow(() ->
                repo.save(new QuantityMeasurementEntity(1.0, "ADD", "LENGTH")));
    }
}
