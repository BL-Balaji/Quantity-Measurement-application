package com.qm.measurement;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;

/**
 * UC18 – Measurement Service
 * Core service for all unit conversions: length, weight, temperature, volume.
 * Registers with Eureka and uses Feign to call user-service.
 */
@SpringBootApplication
@EnableDiscoveryClient
@EnableFeignClients
public class MeasurementServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(MeasurementServiceApplication.class, args);
    }
}
