package com.his.medcenter.pharmacy.infrastructure.rest.dto;

import com.his.medcenter.pharmacy.application.dto.CreateStockCommand;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record CreateStockRequest(

        @NotNull(message = "Medication ID is required")
        Long medicationId,

        @NotBlank(message = "Batch number is required")
        @Size(max = 100, message = "Batch number cannot exceed 100 characters")
        String batchNumber,

        @NotNull(message = "Quantity on hand is required")
        @Min(value = 0, message = "Quantity on hand cannot be negative")
        Integer quantityOnHand,

        @NotNull(message = "Minimum stock level is required")
        @Min(value = 0, message = "Minimum stock level cannot be negative")
        Integer minStockLevel,

        @NotNull(message = "Expiry date is required")
        LocalDate expiryDate,

        @NotNull(message = "Received date is required")
        LocalDate receivedDate,

        @Size(max = 100, message = "Storage location cannot exceed 100 characters")
        String storageLocation
) {

    public CreateStockCommand toCommand() {
        return new CreateStockCommand(
                medicationId,
                batchNumber,
                quantityOnHand,
                minStockLevel,
                expiryDate,
                receivedDate,
                storageLocation
        );
    }
}
