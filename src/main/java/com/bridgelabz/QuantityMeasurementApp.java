package com.bridgelabz;

import com.bridgelabz.controller.QuantityMeasurementController;
import com.bridgelabz.dto.QuantityDTO;
import com.bridgelabz.model.QuantityMeasurementEntity;
import com.bridgelabz.repository.IQuantityMeasurementRepository;
import com.bridgelabz.repository.QuantityMeasurementCacheRepository;
import com.bridgelabz.repository.QuantityMeasurementDatabaseRepository;
import com.bridgelabz.util.ApplicationConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

/**
 * UC16 – QuantityMeasurementApp
 *
 * Application entry point.  Reads {@code repository.type} from
 * {@code application.properties} to decide whether to use the
 * in-memory cache or the JDBC database repository.
 */
public class QuantityMeasurementApp {

    private static final Logger logger =
            LoggerFactory.getLogger(QuantityMeasurementApp.class);

    private final IQuantityMeasurementRepository repository;
    private final QuantityMeasurementController controller;

    // ----------------------------------------------------------------
    // Constructor
    // ----------------------------------------------------------------
    public QuantityMeasurementApp() {
        ApplicationConfig config = ApplicationConfig.getInstance();
        String repoType = config.getRepositoryType();
        logger.info("Initialising application with repository type: '{}'", repoType);

        if ("database".equalsIgnoreCase(repoType)) {
            repository = new QuantityMeasurementDatabaseRepository();
            logger.info("Using JDBC database repository.");
        } else {
            repository = QuantityMeasurementCacheRepository.getInstance();
            logger.info("Using in-memory cache repository.");
        }

        controller = new QuantityMeasurementController(repository);
        logger.info("QuantityMeasurementApp initialised successfully.");
    }

    // ----------------------------------------------------------------
    // Public helpers
    // ----------------------------------------------------------------

    /** Deletes all measurements from the repository. */
    public void deleteAllMeasurements() {
        repository.deleteAll();
        logger.info("All measurements deleted.");
    }

    /** Closes any resources held by the repository (e.g. connection pool). */
    public void closeResources() {
        repository.releaseResources();
        logger.info("Application resources released.");
    }

    /** Returns all measurements currently stored in the repository. */
    public List<QuantityMeasurementEntity> getAllMeasurements() {
        return repository.getAll();
    }

    // ----------------------------------------------------------------
    // Main
    // ----------------------------------------------------------------
    public static void main(String[] args) {
        logger.info("=== Quantity Measurement Application – UC16 ===");

        QuantityMeasurementApp app = new QuantityMeasurementApp();

        // --- Example 1: Compare 1 FEET and 12 INCH ---
        QuantityDTO q1 = new QuantityDTO();
        q1.value = 1;
        q1.unit = "FEET";

        QuantityDTO q2 = new QuantityDTO();
        q2.value = 12;
        q2.unit = "INCH";

        boolean equal = app.controller.compare(q1, q2);
        logger.info("Compare 1 FEET == 12 INCH : {}", equal);

        // --- Example 2: Add 1 FEET + 12 INCH ---
        double sum = app.controller.add(q1, q2);
        logger.info("Add 1 FEET + 12 INCH = {} INCH", sum);

        // --- Example 3: Add 2 KILOGRAM + 500 GRAM ---
        QuantityDTO w1 = new QuantityDTO();
        w1.value = 2;
        w1.unit = "KILOGRAM";

        QuantityDTO w2 = new QuantityDTO();
        w2.value = 500;
        w2.unit = "GRAM";

        double weightSum = app.controller.add(w1, w2);
        logger.info("Add 2 KILOGRAM + 500 GRAM = {} KG", weightSum);

        // --- Report all stored measurements ---
        List<QuantityMeasurementEntity> all = app.getAllMeasurements();
        logger.info("Total measurements stored: {}", all.size());
        all.forEach(e -> logger.info("  -> {}", e));

        // --- Pool statistics ---
        logger.info("Pool statistics: {}", app.repository.getPoolStatistics());

        // --- Clean up ---
        app.deleteAllMeasurements();
        logger.info("Measurements after cleanup: {}", app.repository.getTotalCount());

        app.closeResources();
        logger.info("=== Application finished ===");
    }
}
