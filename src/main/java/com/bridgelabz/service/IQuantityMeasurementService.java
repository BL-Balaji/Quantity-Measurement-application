package com.bridgelabz.service;

import com.bridgelabz.dto.QuantityDTO;
import com.bridgelabz.dto.QuantityMeasurementDTO;

import java.util.List;

/**
 * UC17 – Service interface for quantity measurement operations.
 * Methods return {@link QuantityMeasurementDTO} for structured API responses.
 */
public interface IQuantityMeasurementService {

    /** Compare two quantities; result stored in resultString ("true"/"false"). */
    QuantityMeasurementDTO compareQuantities(QuantityDTO thisQty, QuantityDTO thatQty);

    /** Convert thisQty to the unit of thatQty; result in resultValue. */
    QuantityMeasurementDTO convertQuantity(QuantityDTO thisQty, QuantityDTO thatQty);

    /** Add two quantities; result in resultValue (base unit of thisQty). */
    QuantityMeasurementDTO addQuantities(QuantityDTO thisQty, QuantityDTO thatQty);

    /** Subtract thatQty from thisQty; result in resultValue. */
    QuantityMeasurementDTO subtractQuantities(QuantityDTO thisQty, QuantityDTO thatQty);

    /** Divide thisQty by thatQty; returns dimensionless ratio in resultValue. */
    QuantityMeasurementDTO divideQuantities(QuantityDTO thisQty, QuantityDTO thatQty);

    /** Retrieve all measurement records for a given operation type. */
    List<QuantityMeasurementDTO> getHistoryByOperation(String operation);

    /** Retrieve all measurement records for a given measurement type. */
    List<QuantityMeasurementDTO> getHistoryByMeasurementType(String measurementType);

    /** Count successful records for a given operation type. */
    long countByOperation(String operation);

    /** Retrieve all error records. */
    List<QuantityMeasurementDTO> getErrorHistory();
}
