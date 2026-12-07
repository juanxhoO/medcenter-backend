package com.his.medcenter.pharmacy.infrastructure.rest.dto;

import com.his.medcenter.pharmacy.application.dto.CreateStockMovementCommand;
import com.his.medcenter.pharmacy.domain.model.StockMovementType;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.UUID;

public record CreateStockMovementRequest(

        @NotNull(message = "Stock ID is required")
        Long stockId,

        @NotNull(message = "Movement type is required")
        StockMovementType movementType,

        @Min(value = 1, message = "Movement quantity must be greater than zero")
        int quantity,

        @Min(value = 0, message = "Quantity on hand before cannot be negative")
        int quantityOnHandBefore,

        @Min(value = 0, message = "Quantity on hand after cannot be negative")
        int quantityOnHandAfter,

        @Min(value = 0, message = "Quantity reserved before cannot be negative")
        int quantityReservedBefore,

        @Min(value = 0, message = "Quantity reserved after cannot be negative")
        int quantityReservedAfter,

        @Size(max = 255, message = "Reason cannot exceed 255 characters")
        String reason,

        @Size(max = 100, message = "Reference ID cannot exceed 100 characters")
        String referenceId,

        @Size(max = 50, message = "Reference type cannot exceed 50 characters")
        String referenceType,

        UUID performedBy,

        String notes
) {

    public CreateStockMovementCommand toCommand() {
        return new CreateStockMovementCommand(
                stockId,
                movementType,
                quantity,
                quantityOnHandBefore,
                quantityOnHandAfter,
                quantityReservedBefore,
                quantityReservedAfter,
                reason,
                referenceId,
                referenceType,
                performedBy,
                notes
        );
    }
}
