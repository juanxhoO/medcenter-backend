package com.his.medcenter.pharmacy.domain.model;

import java.time.LocalDate;

/**
 * Read-only projection summarizing total inventory across all batches
 * for a single medication.
 */
public record MedicationStockSummary(
        MedicationId medicationId,
        long batchCount,
        int totalOnHand,
        int totalReserved,
        int totalAvailable,
        LocalDate earliestExpiryDate
) {
}
