package com.his.medcenter.pharmacy.domain.model;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Filter criteria for querying StockMovement records.
 * All fields are optional; {@code null} fields are ignored.
 */
public record StockMovementFilter(
        Long stockId,
        Long medicationId,
        StockMovementType movementType,
        String referenceType,
        String referenceId,
        UUID performedBy,
        LocalDateTime createdAtFrom,
        LocalDateTime createdAtTo) {

    public static StockMovementFilter empty() {
        return new StockMovementFilter(
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                null);
    }
}
