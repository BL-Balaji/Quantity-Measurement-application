package com.bridgelabz.repository;

import com.bridgelabz.model.QuantityMeasurementEntity;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * In-memory (cache) implementation of {@link IQuantityMeasurementRepository}.
 * Retained from UC15 for backward compatibility and as a lightweight
 * alternative to the JDBC-backed repository.
 */
public class QuantityMeasurementCacheRepository implements IQuantityMeasurementRepository {

    private static final Logger logger =
            LoggerFactory.getLogger(QuantityMeasurementCacheRepository.class);

    private static QuantityMeasurementCacheRepository instance;
    private final List<QuantityMeasurementEntity> storage = new ArrayList<>();

    private QuantityMeasurementCacheRepository() {
        logger.info("QuantityMeasurementCacheRepository initialised (in-memory).");
    }

    public static synchronized QuantityMeasurementCacheRepository getInstance() {
        if (instance == null) {
            instance = new QuantityMeasurementCacheRepository();
        }
        return instance;
    }

    @Override
    public void save(QuantityMeasurementEntity entity) {
        storage.add(entity);
        logger.debug("Entity saved to cache. Total: {}", storage.size());
    }

    @Override
    public List<QuantityMeasurementEntity> getAll() {
        return new ArrayList<>(storage);
    }

    @Override
    public List<QuantityMeasurementEntity> getMeasurementsByOperation(String operation) {
        return storage.stream()
                .filter(e -> operation.equalsIgnoreCase(e.operation))
                .collect(Collectors.toList());
    }

    @Override
    public List<QuantityMeasurementEntity> getMeasurementsByType(String measurementType) {
        return storage.stream()
                .filter(e -> measurementType.equalsIgnoreCase(e.measurementType))
                .collect(Collectors.toList());
    }

    @Override
    public long getTotalCount() {
        return storage.size();
    }

    @Override
    public void deleteAll() {
        storage.clear();
        logger.info("All cache entries deleted.");
    }

    @Override
    public String getPoolStatistics() {
        return "In-memory cache – no connection pool.";
    }
}
