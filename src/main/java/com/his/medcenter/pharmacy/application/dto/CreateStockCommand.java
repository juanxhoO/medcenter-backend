package com.his.medcenter.pharmacy.application.dto;

import java.time.LocalDate;

/**
 * Command to create a new stock batch in the pharmacy inventory.
 *
 * <p>The stock ID, reserved quantity, version, and timestamps
 * are managed by the domain and persistence layers.</p>
 */
public record CreateStockCommand(
        Long medicationId,
        String batchNumber,
        Integer quantityOnHand,
        Integer minStockLevel,
        LocalDate expiryDate,
        LocalDate receivedDate,
        String storageLocation
) {
}