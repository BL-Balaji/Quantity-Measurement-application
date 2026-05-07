package com.bridgelabz.controller;

import com.bridgelabz.dto.QuantityDTO;
import com.bridgelabz.repository.QuantityMeasurementCacheRepository;
import com.bridgelabz.repository.QuantityMeasurementDatabaseRepository;
import com.bridgelabz.util.ConnectionPool;
import org.junit.jupiter.api.*;

import static org.junit.jupiter.api.Assertions.*;

/**
 * UC16 – Controller layer tests.
 */
class QuantityMeasurementControllerTest {

    // Default controller (cache-backed – UC15 compat)
    private final QuantityMeasurementController controller =
            new QuantityMeasurementController();

    @Test
    void givenQuantities_whenCompared_shouldReturnTrue() {
        assertTrue(controller.compare(dto(1, "FEET"), dto(12, "INCH")));
    }

    @Test
    void givenQuantities_whenAdded_shouldReturnCorrectSum() {
        assertEquals(48.0, controller.add(dto(2, "FEET"), dto(24, "INCH")));
    }

    // ----------------------------------------------------------------
    // Database-backed controller (UC16)
    // ----------------------------------------------------------------

    private static QuantityMeasurementController dbController;

    @BeforeAll
    static void setUpDb() {
        ConnectionPool.reset();
        dbController = new QuantityMeasurementController(
                new QuantityMeasurementDatabaseRepository());
    }

    @AfterAll
    static void tearDownDb() {
        ConnectionPool.reset();
    }

    @Test
    void givenDatabaseController_whenCompare_shouldReturnTrue() {
        assertTrue(dbController.compare(dto(1, "KILOGRAM"), dto(1000, "GRAM")));
    }

    @Test
    void givenDatabaseController_whenAdd_shouldReturnCorrectSum() {
        assertEquals(24.0, dbController.add(dto(1, "FEET"), dto(12, "INCH")));
    }

    // ----------------------------------------------------------------
    private QuantityDTO dto(double value, String unit) {
        QuantityDTO d = new QuantityDTO();
        d.value = value;
        d.unit = unit;
        return d;
    }
}
