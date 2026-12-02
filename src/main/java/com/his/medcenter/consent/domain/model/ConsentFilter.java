package com.his.medcenter.consent.domain.model;

import java.util.UUID;

/**
 * Filter criteria for querying Consent aggregates.
 * All fields are optional; {@code null} fields are ignored.
 */
public record ConsentFilter(
        UUID patientId,
        UUID grantedToUserId,
        ConsentType consentType,
        Boolean active,
        String documentHash
) {
    public static ConsentFilter empty() {
        return new ConsentFilter(null, null, null, null, null);
    }
}

