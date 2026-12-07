package com.his.medcenter.pharmacy.domain.model;

import java.io.Serializable;
import java.util.Objects;

/**
 * Value Object representing a unique identifier for a Medication.
 */
public record StockId(Long value) implements Serializable {

    public StockId {
        Objects.requireNonNull(value, "MedicationId cannot be null");

        if (value <= 0) {
            throw new IllegalArgumentException("MedicationId must be greater than zero");
        }
    }

    public static StockId of(Long id) {
        return new StockId(id);
    }

    public static StockId fromString(String id) {
        Objects.requireNonNull(id, "ID string cannot be null");
        return new StockId(Long.valueOf(id));
    }

    @Override
    public String toString() {
        return value.toString();
    }
}