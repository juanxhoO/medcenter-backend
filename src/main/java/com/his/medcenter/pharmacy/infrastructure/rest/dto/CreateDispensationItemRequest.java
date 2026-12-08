package com.his.medcenter.pharmacy.infrastructure.rest.dto;

import com.his.medcenter.pharmacy.application.dto.CreateDispensationItemCommand;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record CreateDispensationItemRequest(

        Long prescriptionItemId,

        @NotNull(message = "Medication ID is required")
        Long medicationId,

        @NotNull(message = "Stock ID is required")
        Long stockId,

        @Min(value = 1, message = "Dispensed quantity must be greater than zero")
        int quantity,

        @DecimalMin(value = "0.00", message = "Unit price cannot be negative")
        BigDecimal unitPriceAtDispense,

        @Size(max = 500, message = "Dosage instruction cannot exceed 500 characters")
        String dosageInstruction
) {

    public CreateDispensationItemCommand toCommand() {
        return new CreateDispensationItemCommand(
                prescriptionItemId,
                medicationId,
                stockId,
                quantity,
                unitPriceAtDispense,
                dosageInstruction
        );
    }
}
