package com.his.medcenter.pharmacy.domain.model;

import java.time.LocalDate;

/**
 * Filter criteria for querying PharmacyStock aggregates.
 * All fields are optional; {@code null} fields are ignored.
 */
public record StockFilter(
        Long medicationId,
        String batchNumber,
        LocalDate expiryDateFrom,
        LocalDate expiryDateTo,
        LocalDate receivedDateFrom,
        LocalDate receivedDateTo,
        String storageLocation,
        Boolean availableOnly,
        Boolean expiringOnly
) {
    public static StockFilter empty() {
        return new StockFilter(
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                null
        );
    }
}