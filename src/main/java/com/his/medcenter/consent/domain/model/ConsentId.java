package com.his.medcenter.consent.domain.model;

import java.io.Serializable;
import java.util.Objects;
import java.util.UUID;

/**
 * Value Object representing a unique identifier for a Consent.
 */
public record ConsentId(UUID value) implements Serializable {

    public ConsentId {
        Objects.requireNonNull(value, "ConsentId cannot be null");
    }

    public static ConsentId newUnique() {
        return new ConsentId(UUID.randomUUID());
    }

    public static ConsentId fromString(String id) {
        Objects.requireNonNull(id, "ID string cannot be null");
        return new ConsentId(UUID.fromString(id));
    }

    public static ConsentId of(UUID id) {
        return new ConsentId(id);
    }

    @Override
    public String toString() {
        return value.toString();
    }
}

