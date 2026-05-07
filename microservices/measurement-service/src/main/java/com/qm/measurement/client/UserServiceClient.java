package com.qm.measurement.client;

import com.qm.measurement.model.ConversionHistoryRequest;
import com.qm.measurement.model.ConversionHistoryResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.*;

import java.util.Collections;
import java.util.List;

/**
 * UC18 – Feign client for user-service.
 * Declares HTTP endpoints of user-service as a Java interface.
 * Spring generates the full HTTP client at runtime.
 * Falls back to UserServiceClientFallback when user-service is unavailable.
 */
@FeignClient(
    name = "user-service",
    fallback = UserServiceClient.UserServiceClientFallback.class
)
public interface UserServiceClient {

    /**
     * POST /api/users/{userId}/history
     * Saves a conversion record to the user's history in user-service.
     */
    @PostMapping("/api/users/{userId}/history")
    ConversionHistoryResponse saveHistory(
            @PathVariable("userId") Long userId,
            @RequestBody ConversionHistoryRequest request
    );

    /**
     * GET /api/users/{userId}/history
     * Retrieves the conversion history for a user from user-service.
     */
    @GetMapping("/api/users/{userId}/history")
    List<ConversionHistoryResponse> getHistory(
            @PathVariable("userId") Long userId
    );

    // ----------------------------------------------------------------
    // Fallback – used when user-service is unreachable
    // ----------------------------------------------------------------
    @Component
    class UserServiceClientFallback implements UserServiceClient {

        private static final Logger log =
                LoggerFactory.getLogger(UserServiceClientFallback.class);

        @Override
        public ConversionHistoryResponse saveHistory(
                Long userId, ConversionHistoryRequest request) {
            log.warn("user-service unavailable – history not saved for user {}", userId);
            return new ConversionHistoryResponse(); // graceful degradation
        }

        @Override
        public List<ConversionHistoryResponse> getHistory(Long userId) {
            log.warn("user-service unavailable – returning empty history for user {}", userId);
            return Collections.emptyList();
        }
    }
}
