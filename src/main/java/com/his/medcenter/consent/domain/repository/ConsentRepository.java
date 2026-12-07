package com.his.medcenter.consent.domain.repository;

import com.his.medcenter.common.domain.model.PaginationQuery;
import com.his.medcenter.common.domain.model.PaginationQuery.PagedResult;
import com.his.medcenter.consent.domain.model.Consent;
import com.his.medcenter.consent.domain.model.ConsentFilter;
import com.his.medcenter.consent.domain.model.ConsentId;
import com.his.medcenter.consent.domain.model.ConsentType;
import com.his.medcenter.patient.domain.model.PatientId;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Domain Repository interface (Outbound Port) for Consent aggregates.
 * Defines persistence contracts without coupling to database frameworks.
 *
 * <p>A consent is always owned by exactly one patient. Queries that operate
 * over a patient's consent set are scoped by {@link PatientId} to keep
 * authorization checks explicit at the call site.</p>
 */
public interface ConsentRepository {

    // ── Commands ─────────────────────────────────────────────────────────

    Consent save(Consent consent);

    // ── Single-entity lookups ────────────────────────────────────────────

    Optional<Consent> findById(ConsentId id);

    Optional<Consent> findByDocumentHash(String documentHash);


    // ── Patient-scoped queries ───────────────────────────────────────────

    /**
     * All consents (active and revoked) belonging to a patient.
     */

    List<Consent> findAll();

    PagedResult<Consent> findAll(ConsentFilter filter, PaginationQuery pagination);

    List<Consent> findByPatientId(PatientId patientId);

    /**
     * Only active consents belonging to a patient.
     */
    List<Consent> findActiveByPatientId(PatientId patientId);

    /**
     * Active consents of a given type for a patient.
     */
    List<Consent> findActiveByPatientIdAndType(PatientId patientId, ConsentType consentType);


    // ── Recipient-scoped queries ─────────────────────────────────────────

    /**
     * Active consents granted to a specific user (recipient).
     */
    List<Consent> findActiveByGrantedToUserId(UUID grantedToUserId);

    /**
     * Active consents granted to a specific user for a specific patient.
     */
    List<Consent> findActiveByPatientIdAndGrantedToUserId(
            PatientId patientId,
            UUID grantedToUserId
    );

    // ── Existence checks ─────────────────────────────────────────────────

    boolean existsByPatientIdAndTypeAndAndActiveTrue(
            PatientId patientId,
            ConsentType consentType
    );

    boolean existsByDocumentHash(String documentHash);
}