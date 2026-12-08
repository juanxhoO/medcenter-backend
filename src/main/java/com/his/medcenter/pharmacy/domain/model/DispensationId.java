package com.his.medcenter.pharmacy.domain.model;

import java.io.Serializable;
import java.util.Objects;

/**
 * Value Object representing a unique identifier for a Dispensation.
 */
public record DispensationId(Long value) implements Serializable {

    public DispensationId {
        Objects.requireNonNull(value, "DispensationId cannot be null");

        if (value <= 0) {
            throw new IllegalArgumentException(
                    "DispensationId must be greater than zero");
        }
    }

    public static DispensationId of(Long id) {
        return new DispensationId(id);
    }

    public static DispensationId fromString(String id) {
        Objects.requireNonNull(id, "ID string cannot be null");
        return new DispensationId(Long.valueOf(id));
    }

    @Override
    public String toString() {
        return value.toString();
    }
}