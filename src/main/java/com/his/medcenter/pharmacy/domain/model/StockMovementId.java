package com.his.medcenter.pharmacy.domain.model;

import java.io.Serializable;
import java.util.Objects;

/**
 * Value Object representing a unique identifier for a Medication.
 */
public record StockMovementId(Long value) implements Serializable {

    public StockMovementId {
        Objects.requireNonNull(value, "MedicationId cannot be null");

        if (value <= 0) {
            throw new IllegalArgumentException("MedicationId must be greater than zero");
        }
    }

    public static StockMovementId of(Long id) {
        return new StockMovementId(id);
    }

    public static StockMovementId fromString(String id) {
        Objects.requireNonNull(id, "ID string cannot be null");
        return new StockMovementId(Long.valueOf(id));
    }

    @Override
    public String toString() {
        return value.toString();
    }
}