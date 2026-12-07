package com.his.medcenter.consent.application.dto;

import com.his.medcenter.consent.domain.model.ConsentType;
import com.his.medcenter.patient.domain.model.PatientId;

import java.util.UUID;

/**
 * Command to grant a new consent on behalf of a patient.
 *
 * <p>Note: {@code scope} is intentionally omitted here and resolved by the
 * application service (e.g., derived from the {@link ConsentType} or supplied
 * via a separate policy step).</p>
 */
public record CreateConsentCommand(
        PatientId patientId,
        UUID grantedToUserId,
        ConsentType consentType,
        String documentUrl,
        String documentHash,
        String signature
) {
}