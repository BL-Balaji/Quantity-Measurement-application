package com.bridgelabz.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;
import org.springframework.context.annotation.Configuration;

/**
 * UC17 – OpenAPI / Swagger configuration.
 */
@Configuration
@OpenAPIDefinition(
    info = @Info(
        title       = "Quantity Measurement API",
        version     = "1.0.0",
        description = "REST API for quantity measurement operations (UC17)"
    )
)
public class OpenApiConfig {
}
