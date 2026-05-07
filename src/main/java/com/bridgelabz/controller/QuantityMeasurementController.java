package com.bridgelabz.controller;

import com.bridgelabz.dto.QuantityDTO;
import com.bridgelabz.repository.IQuantityMeasurementRepository;
import com.bridgelabz.service.IQuantityMeasurementService;
import com.bridgelabz.service.QuantityMeasurementServiceImpl;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * UC16 – QuantityMeasurementController
 *
 * Thin façade that delegates all business logic to the service layer.
 * Accepts an optional repository via constructor for dependency injection,
 * enabling the caller to choose between cache and database persistence.
 */
public class QuantityMeasurementController {

    private static final Logger logger =
            LoggerFactory.getLogger(QuantityMeasurementController.class);

    private final IQuantityMeasurementService service;

    /** Default constructor – uses the in-memory cache (UC15 backward compat). */
    public QuantityMeasurementController() {
        this.service = new QuantityMeasurementServiceImpl();
        logger.info("QuantityMeasurementController initialised with default service.");
    }

    /** DI constructor – caller supplies the repository. */
    public QuantityMeasurementController(IQuantityMeasurementRepository repo) {
        this.service = new QuantityMeasurementServiceImpl(repo);
        logger.info("QuantityMeasurementController initialised with {}",
                repo.getClass().getSimpleName());
    }

    /** DI constructor – caller supplies a fully configured service. */
    public QuantityMeasurementController(IQuantityMeasurementService service) {
        this.service = service;
        logger.info("QuantityMeasurementController initialised with custom service.");
    }

    public double add(QuantityDTO a, QuantityDTO b) {
        logger.debug("Controller.add() invoked.");
        return service.add(a, b);
    }

    public boolean compare(QuantityDTO a, QuantityDTO b) {
        logger.debug("Controller.compare() invoked.");
        return service.compare(a, b);
    }
}
