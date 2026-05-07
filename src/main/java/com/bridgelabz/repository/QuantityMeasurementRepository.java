package com.bridgelabz.repository;

import com.bridgelabz.model.QuantityMeasurementEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * UC17 – Spring Data JPA repository for {@link QuantityMeasurementEntity}.
 * Replaces the manual JDBC repository from UC16.
 */
@Repository
public interface QuantityMeasurementRepository
        extends JpaRepository<QuantityMeasurementEntity, Long> {

    /** Find all records matching the given operation (case-insensitive). */
    List<QuantityMeasurementEntity> findByOperation(String operation);

    /** Find all records matching the given measurement type. */
    List<QuantityMeasurementEntity> findByThisMeasurementType(String measurementType);

    /** Find all records created after the given date-time. */
    List<QuantityMeasurementEntity> findByCreatedAtAfter(LocalDateTime date);

    /** Custom JPQL: successful records for a given operation. */
    @Query("SELECT e FROM QuantityMeasurementEntity e " +
           "WHERE e.operation = :operation AND e.isError = false")
    List<QuantityMeasurementEntity> findSuccessfulByOperation(
            @Param("operation") String operation);

    /** Count successful records for a given operation. */
    long countByOperationAndIsErrorFalse(String operation);

    /** Find all error records. */
    List<QuantityMeasurementEntity> findByIsErrorTrue();
}
