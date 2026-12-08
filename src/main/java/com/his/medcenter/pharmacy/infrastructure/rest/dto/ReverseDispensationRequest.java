package com.his.medcenter.pharmacy.infrastructure.rest.dto;

import com.his.medcenter.pharmacy.application.dto.ReverseDispensationCommand;
import jakarta.validation.constraints.NotBlank;

public record ReverseDispensationRequest(

        @NotBlank(message = "Reversal reason is required")
        String reason
) {

    public ReverseDispensationCommand toCommand() {
        return new ReverseDispensationCommand(reason);
    }
}
