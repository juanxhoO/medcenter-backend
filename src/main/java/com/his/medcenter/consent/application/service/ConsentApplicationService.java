package com.his.medcenter.consent.application.service;

import com.his.medcenter.common.application.dto.InfinityPaginationResponse;
import com.his.medcenter.common.domain.model.PaginationQuery;
import com.his.medcenter.common.domain.model.PaginationQuery.PagedResult;
import com.his.medcenter.consent.application.dto.*;
import com.his.medcenter.consent.application.port.in.CreateConsentUseCase;
import com.his.medcenter.consent.application.port.in.GetConsentUseCase;
import com.his.medcenter.consent.domain.exception.ConsentNotFoundException;
import com.his.medcenter.consent.domain.model.Consent;
import com.his.medcenter.consent.domain.model.ConsentFilter;
import com.his.medcenter.consent.domain.model.ConsentId;
import com.his.medcenter.consent.domain.model.ConsentType;
import com.his.medcenter.patient.domain.model.PatientId;
import com.his.medcenter.consent.domain.repository.ConsentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;
import java.util.UUID;

/**
 * Application service orchestrating consent-related use cases.
 */
@Service
@Transactional
public class ConsentApplicationService implements
        CreateConsentUseCase,
        GetConsentUseCase {

    private final ConsentRepository consentRepository;

    public ConsentApplicationService(ConsentRepository consentRepository) {
        this.consentRepository = Objects.requireNonNull(
                consentRepository,
                "ConsentRepository cannot be null"
        );
    }

    // ── Commands ─────────────────────────────────────────────────────────

    @Override
    public ConsentResponseDto createConsent(CreateConsentCommand command) {
        ConsentId newId = ConsentId.newUnique();
        Consent consent = Consent.grant(
                newId,
                command.patientId(),
                command.grantedToUserId(),
                command.consentType(),
                command.documentUrl(),
                command.documentHash(),
                command.signature()
        );

        Consent saved = consentRepository.save(consent);
        return ConsentResponseDto.fromDomain(saved);
    }

    public ConsentResponseDto revokeConsent(ConsentId id) {
        Consent consent = consentRepository.findById(id)
                .orElseThrow(() -> new ConsentNotFoundException(id));

        consent.revoke();

        Consent updated = consentRepository.save(consent);
        return ConsentResponseDto.fromDomain(updated);
    }
    
    // ── Single-entity lookups ────────────────────────────────────────────



    @Override
    @Transactional(readOnly = true)
    public List<ConsentResponseDto> getAllConsents() {
        return consentRepository.findAll().stream()
                .map(ConsentResponseDto::fromDomain)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public InfinityPaginationResponse<ConsentResponseDto> getConsents(
            ConsentFilter filter,
            PaginationQuery pagination
    ) {
        ConsentFilter effectiveFilter = filter != null ? filter : ConsentFilter.empty();
        PaginationQuery effectivePagination = pagination != null
                ? pagination
                : PaginationQuery.of(null, null, null, null);

        PagedResult<Consent> result = consentRepository.findAll(effectiveFilter, effectivePagination);
        return InfinityPaginationResponse.from(result, effectivePagination, ConsentResponseDto::fromDomain);
    }

    @Override
    @Transactional(readOnly = true)
    public ConsentResponseDto getConsentById(ConsentId id) {
        return consentRepository.findById(id)
                .map(ConsentResponseDto::fromDomain)
                .orElseThrow(() -> new ConsentNotFoundException(id));
    }

    @Override
    @Transactional(readOnly = true)
    public ConsentResponseDto getConsentByDocumentHash(String documentHash) {
        return consentRepository.findByDocumentHash(documentHash)
                .map(ConsentResponseDto::fromDomain)
                .orElseThrow(() -> new ConsentNotFoundException(
                        "Consent not found for document hash: " + documentHash
                ));
    }

    // ── Patient-scoped queries ───────────────────────────────────────────

    @Override
    @Transactional(readOnly = true)
    public List<ConsentResponseDto> getConsentsByPatientId(PatientId patientId) {
        return consentRepository.findByPatientId(patientId).stream()
                .map(ConsentResponseDto::fromDomain)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ConsentResponseDto> getActiveConsentsByPatientId(PatientId patientId) {
        return consentRepository.findActiveByPatientId(patientId).stream()
                .map(ConsentResponseDto::fromDomain)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ConsentResponseDto> getActiveConsentsByPatientIdAndType(
            PatientId patientId,
            ConsentType consentType
    ) {
        return consentRepository.findActiveByPatientIdAndType(patientId, consentType).stream()
                .map(ConsentResponseDto::fromDomain)
                .toList();
    }

    // ── Recipient-scoped queries ─────────────────────────────────────────

    @Override
    @Transactional(readOnly = true)
    public List<ConsentResponseDto> getActiveConsentsByGrantedToUserId(UUID grantedToUserId) {
        return consentRepository.findActiveByGrantedToUserId(grantedToUserId).stream()
                .map(ConsentResponseDto::fromDomain)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ConsentResponseDto> getActiveConsentsByPatientIdAndGrantedToUserId(
            PatientId patientId,
            UUID grantedToUserId
    ) {
        return consentRepository
                .findActiveByPatientIdAndGrantedToUserId(patientId, grantedToUserId)
                .stream()
                .map(ConsentResponseDto::fromDomain)
                .toList();
    }
}