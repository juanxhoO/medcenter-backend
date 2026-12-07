package com.his.medcenter.pharmacy.application.dto;

import com.his.medcenter.pharmacy.domain.model.StockMovementType;

import java.util.UUID;

public record CreateStockMovementCommand(
        Long stockId,
        StockMovementType movementType,
        int quantity,
        int quantityOnHandBefore,
        int quantityOnHandAfter,
        int quantityReservedBefore,
        int quantityReservedAfter,
        String reason,
        String referenceId,
        String referenceType,
        UUID performedBy,
        String notes
) {
}
