package com.bridgelabz.repository;

import com.bridgelabz.model.QuantityMeasurementEntity;

import java.util.List;

/**
 * UC16 – Enhanced repository interface.
 *
 * Adds query-by-operation, query-by-type, count, deleteAll,
 * pool-statistics, and resource-release capabilities on top of
 * the UC15 save/getAll contract.
 */
public interface IQuantityMeasurementRepository {

    /** Persists a measurement entity. */
    void save(QuantityMeasurementEntity entity);

    /** Returns all persisted measurement entities. */
    List<QuantityMeasurementEntity> getAll();

    /** Returns entities filtered by operation type (e.g. "ADD"). */
    List<QuantityMeasurementEntity> getMeasurementsByOperation(String operation);

    /** Returns entities filtered by measurement type (e.g. "LENGTH"). */
    List<QuantityMeasurementEntity> getMeasurementsByType(String measurementType);

    /** Returns the total number of persisted entities. */
    long getTotalCount();

    /** Deletes all persisted entities (useful for testing / reset). */
    void deleteAll();

    /**
     * Returns a human-readable string describing the current state of
     * any underlying connection pool.  Default implementation returns
     * a simple "N/A" for repositories that do not use pooling.
     */
    default String getPoolStatistics() {
        return "N/A";
    }

    /**
     * Releases any resources held by this repository (e.g. closes the
     * connection pool).  Default implementation is a no-op.
     */
    default void releaseResources() {
        // no-op for in-memory implementations
    }
}
