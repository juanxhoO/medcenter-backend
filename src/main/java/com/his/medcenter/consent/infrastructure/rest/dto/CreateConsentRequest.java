package com.his.medcenter.consent.infrastructure.rest.dto;

import com.his.medcenter.consent.application.dto.CreateConsentCommand;
import com.his.medcenter.consent.domain.model.ConsentType;
import com.his.medcenter.patient.domain.model.PatientId;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

import java.util.UUID;

public record CreateConsentRequest(

        @NotNull(message = "Patient ID is required")
        UUID patientId,

        UUID grantedToUserId,

        @NotNull(message = "Consent type is required")
        ConsentType consentType,

        String documentUrl,

        @Pattern(
                regexp = "^[0-9a-fA-F]{64}$",
                message = "Document hash must be a 64-character SHA-256 hex string"
        )
        String documentHash,

        @NotBlank(message = "Signature is required")
        String signature
) {
    public CreateConsentCommand toCommand() {
        return new CreateConsentCommand(
                PatientId.of(patientId),
                grantedToUserId,
                consentType,
                documentUrl,
                documentHash,
                signature
        );
    }
}