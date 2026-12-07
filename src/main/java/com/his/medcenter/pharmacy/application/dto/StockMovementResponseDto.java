package com.his.medcenter.pharmacy.application.dto;

import com.his.medcenter.pharmacy.domain.model.StockMovement;
import com.his.medcenter.pharmacy.domain.model.StockMovementType;

import java.time.LocalDateTime;
import java.util.UUID;

public record StockMovementResponseDto(
        Long id,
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
        String notes,
        LocalDateTime createdAt
) {

    public static StockMovementResponseDto fromDomain(StockMovement movement) {
        return new StockMovementResponseDto(
                movement.getId() != null ? movement.getId().value() : null,
                movement.getStockId().value(),
                movement.getMovementType(),
                movement.getQuantity(),
                movement.getQuantityOnHandBefore(),
                movement.getQuantityOnHandAfter(),
                movement.getQuantityReservedBefore(),
                movement.getQuantityReservedAfter(),
                movement.getReason(),
                movement.getReferenceId(),
                movement.getReferenceType(),
                movement.getPerformedBy(),
                movement.getNotes(),
                movement.getCreatedAt()
        );
    }
}
