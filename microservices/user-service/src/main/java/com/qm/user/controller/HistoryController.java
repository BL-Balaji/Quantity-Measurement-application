package com.qm.user.controller;

import com.qm.user.model.ConversionHistory;
import com.qm.user.model.ConversionHistoryRequest;
import com.qm.user.repository.ConversionHistoryRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * UC18 – History REST Controller (user-service)
 * Manages conversion history for users.
 * Called by measurement-service via Feign.
 *
 * Accessible via API Gateway at: http://localhost:8080/api/users/...
 * Or directly at:                http://localhost:8082/api/users/...
 */
@RestController
@RequestMapping("/api/users")
public class HistoryController {

    private static final Logger log = LoggerFactory.getLogger(HistoryController.class);

    @Autowired
    private ConversionHistoryRepository historyRepository;

    /**
     * POST /api/users/{userId}/history
     * Saves a conversion record for the given user.
     * Called by measurement-service via Feign.
     */
    @PostMapping("/{userId}/history")
    @ResponseStatus(HttpStatus.CREATED)
    public ConversionHistory saveHistory(
            @PathVariable Long userId,
            @RequestBody ConversionHistoryRequest request) {

        log.info("Saving history for user {}: {} {} -> {}",
                userId, request.getType(), request.getFromUnit(), request.getToUnit());

        ConversionHistory history = new ConversionHistory();
        history.setUserId(userId);
        history.setType(request.getType());
        history.setFromUnit(request.getFromUnit());
        history.setToUnit(request.getToUnit());
        history.setInputValue(request.getInputValue());
        history.setOutputValue(request.getOutputValue());

        return historyRepository.save(history);
    }

    /**
     * GET /api/users/{userId}/history
     * Returns all conversion history for the given user.
     */
    @GetMapping("/{userId}/history")
    public List<ConversionHistory> getHistory(@PathVariable Long userId) {
        log.info("Fetching history for user {}", userId);
        return historyRepository.findByUserId(userId);
    }

    /**
     * GET /api/users/{userId}/history/{type}
     * Returns conversion history filtered by type (LENGTH, WEIGHT, etc.)
     */
    @GetMapping("/{userId}/history/{type}")
    public List<ConversionHistory> getHistoryByType(
            @PathVariable Long userId,
            @PathVariable String type) {
        log.info("Fetching {} history for user {}", type, userId);
        return historyRepository.findByUserIdAndType(userId, type.toUpperCase());
    }

    /**
     * GET /api/users/health
     * Simple health check endpoint.
     */
    @GetMapping("/health")
    public String health() {
        return "user-service is UP";
    }
}
