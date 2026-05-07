package com.bridgelabz;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * UC17 – Spring Boot Application Entry Point.
 * Bootstraps the embedded Tomcat server and Spring context.
 */
@SpringBootApplication
public class QuantityMeasurementApplication {

    private static final Logger logger =
            LoggerFactory.getLogger(QuantityMeasurementApplication.class);

    public static void main(String[] args) {
        logger.info("=== Starting Quantity Measurement Application (UC17) ===");
        SpringApplication.run(QuantityMeasurementApplication.class, args);
        logger.info("=== Quantity Measurement Application started successfully ===");
    }
}
