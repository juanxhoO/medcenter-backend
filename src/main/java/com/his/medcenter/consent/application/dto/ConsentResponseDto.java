package com.his.medcenter.consent.application.dto;

import com.his.medcenter.consent.domain.model.Consent;
import com.his.medcenter.consent.domain.model.ConsentType;

import java.time.Instant;
import java.util.UUID;

public record ConsentResponseDto(
        UUID id,
        UUID patientId,
        UUID grantedToUserId,
        ConsentType consentType,
        String documentUrl,
        String documentHash,
        String signature,
        Instant grantedAt,
        Instant revokedAt,
        boolean active,
        int version
) {
    public static ConsentResponseDto fromDomain(Consent consent) {
        return new ConsentResponseDto(
                consent.getId().value(),
                consent.getPatientId().value(),
                consent.getGrantedToUserId(),
                consent.getConsentType(),
                consent.getDocumentUrl(),
                consent.getDocumentHash(),
                consent.getSignature(),
                consent.getGrantedAt(),
                consent.getRevokedAt(),
                consent.isActive(),
                consent.getVersion()
        );
    }
}