package com.his.medcenter.pharmacy.infrastructure.rest.dto;

import com.his.medcenter.pharmacy.application.dto.CreateDispensationCommand;
import com.his.medcenter.pharmacy.domain.model.DispensationType;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.util.List;

public record CreateDispensationRequest(

        Long prescriptionId,

        @NotNull(message = "Patient ID is required")
        Long patientId,

        @NotNull(message = "Staff ID is required")
        Long dispensedByStaffId,

        @NotNull(message = "Dispensation type is required")
        DispensationType dispensationType,

        @NotEmpty(message = "Dispensation must contain at least one item")
        @Valid
        List<CreateDispensationItemRequest> items,

        @NotNull(message = "Patient amount is required")
        @DecimalMin(value = "0.00", message = "Patient amount cannot be negative")
        BigDecimal patientAmount,

        @NotNull(message = "Covered amount is required")
        @DecimalMin(value = "0.00", message = "Covered amount cannot be negative")
        BigDecimal coveredAmount,

        String notes
) {

    public CreateDispensationCommand toCommand() {
        return new CreateDispensationCommand(
                prescriptionId,
                patientId,
                dispensedByStaffId,
                dispensationType,
                items.stream().map(CreateDispensationItemRequest::toCommand).toList(),
                patientAmount,
                coveredAmount,
                notes
        );
    }
}
