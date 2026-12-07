package com.his.medcenter.pharmacy.domain.model;

import java.io.Serializable;
import java.util.Objects;

/**
 * Value Object representing a unique identifier for a Medication.
 */
public record MedicationId(Long value) implements Serializable {

    public MedicationId {
        Objects.requireNonNull(value, "MedicationId cannot be null");

        if (value <= 0) {
            throw new IllegalArgumentException("MedicationId must be greater than zero");
        }
    }

    public static MedicationId of(Long id) {
        return new MedicationId(id);
    }

    public static MedicationId fromString(String id) {
        Objects.requireNonNull(id, "ID string cannot be null");
        return new MedicationId(Long.valueOf(id));
    }

    @Override
    public String toString() {
        return value.toString();
    }
}