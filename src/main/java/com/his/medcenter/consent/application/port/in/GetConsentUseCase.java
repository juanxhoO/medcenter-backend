package com.his.medcenter.consent.application.port.in;

import com.his.medcenter.common.application.dto.InfinityPaginationResponse;
import com.his.medcenter.common.domain.model.PaginationQuery;
import com.his.medcenter.consent.application.dto.ConsentResponseDto;
import com.his.medcenter.consent.domain.model.ConsentFilter;
import com.his.medcenter.consent.domain.model.ConsentId;
import com.his.medcenter.consent.domain.model.ConsentType;
import com.his.medcenter.patient.domain.model.PatientId;

import java.util.List;
import java.util.UUID;

public interface GetConsentUseCase {

    // ── Single-entity lookups ────────────────────────────────────────────

    ConsentResponseDto getConsentById(ConsentId id);

    ConsentResponseDto getConsentByDocumentHash(String documentHash);

    List<ConsentResponseDto> getAllConsents();

    InfinityPaginationResponse<ConsentResponseDto> getConsents(
            ConsentFilter filter,
            PaginationQuery pagination
    );

    List<ConsentResponseDto> getConsentsByPatientId(PatientId patientId);

    List<ConsentResponseDto> getActiveConsentsByPatientId(PatientId patientId);

    List<ConsentResponseDto> getActiveConsentsByPatientIdAndType(
            PatientId patientId,
            ConsentType consentType
    );

    // ── Recipient-scoped queries ─────────────────────────────────────────

    List<ConsentResponseDto> getActiveConsentsByGrantedToUserId(UUID grantedToUserId);

    List<ConsentResponseDto> getActiveConsentsByPatientIdAndGrantedToUserId(
            PatientId patientId,
            UUID grantedToUserId
    );
}