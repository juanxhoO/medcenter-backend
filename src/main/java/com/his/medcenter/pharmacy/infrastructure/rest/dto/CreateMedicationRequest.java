package com.his.medcenter.pharmacy.infrastructure.rest.dto;

import com.his.medcenter.pharmacy.application.dto.CreateMedicationCommand;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record CreateMedicationRequest(

        @NotBlank(message = "Medication code is required")
        @Size(max = 50, message = "Medication code cannot exceed 50 characters")
        String code,

        @NotBlank(message = "Medication name is required")
        @Size(max = 200, message = "Medication name cannot exceed 200 characters")
        String name,

        @Size(max = 200, message = "Generic name cannot exceed 200 characters")
        String genericName,

        @Size(max = 50, message = "Dosage form cannot exceed 50 characters")
        String dosageForm,

        @Size(max = 50, message = "Strength cannot exceed 50 characters")
        String strength,

        @Size(max = 20, message = "Unit cannot exceed 20 characters")
        String unit,

        @NotNull(message = "Unit price is required")
        @DecimalMin(value = "0.00", message = "Unit price cannot be negative")
        BigDecimal unitPrice,

        boolean controlled
) {

    public CreateMedicationCommand toCommand() {
        return new CreateMedicationCommand(
                code,
                name,
                genericName,
                dosageForm,
                strength,
                unit,
                unitPrice,
                controlled
        );
    }
}