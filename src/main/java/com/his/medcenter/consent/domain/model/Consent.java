package com.his.medcenter.consent.domain.model;
import com.his.medcenter.consent.domain.exception.InvalidConsentDataException;
import com.his.medcenter.patient.domain.model.PatientId;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/**
 * Aggregate Root representing a Patient's informed consent.
 *
 * <p>Captures which type of consent was granted, to whom,
 * along with the signed document reference and digital signature. Supports
 * revocation while preserving the audit trail (version, grantedAt, revokedAt).</p>
 *
 * <p>Links to the {@link Patient} aggregate via {@code patientId} and to the
 * identity layer via {@code grantedToUserId} (nullable = the patient themselves).</p>
 */
public class Consent {

    private final ConsentId id;
    private final PatientId patientId;
    private final UUID grantedToUserId;           // null = granted to the patient themselves
    private final ConsentType consentType;
    private final String documentUrl;
    private final String documentHash;
    private final String signature;
    private final Instant grantedAt;
    private Instant revokedAt;
    private boolean active;
    private final int version;

    private Consent(
            ConsentId id,
            PatientId patientId,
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
        this.id = Objects.requireNonNull(id, "Consent ID cannot be null");
        this.patientId = Objects.requireNonNull(patientId, "Patient ID cannot be null");
        this.grantedToUserId = grantedToUserId;
        this.consentType = Objects.requireNonNull(consentType, "Consent type cannot be null");
        this.documentUrl = trimOrNull(documentUrl);
        this.documentHash = validateDocumentHash(documentHash);
        this.signature = validateNotBlank(signature, "Signature cannot be blank");
        this.grantedAt = Objects.requireNonNull(grantedAt, "Granted timestamp cannot be null");
        this.revokedAt = revokedAt;
        this.active = active;
        this.version = validateVersion(version);

        validateRevocationConsistency(revokedAt, active);
    }

    // ── Factory Methods ──────────────────────────────────────────────────

    /**
     * Grants a new consent.
     */
    public static Consent grant(
            ConsentId id,
            PatientId patientId,
            UUID grantedToUserId,
            ConsentType consentType,
            String documentUrl,
            String documentHash,
            String signature
    ) {
        return new Consent(
                id, patientId, grantedToUserId,
                consentType,
                documentUrl, documentHash, signature,
                Instant.now(), null, true, 1
        );
    }

    /**
     * Reconstitutes an existing Consent aggregate from persistence.
     */
    public static Consent reconstitute(
            ConsentId id,
            PatientId patientId,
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
        return new Consent(
                id, patientId, grantedToUserId,
                consentType,
                documentUrl, documentHash, signature,
                grantedAt, revokedAt, active, version
        );
    }

    // ── Business Methods ─────────────────────────────────────────────────

    /**
     * Revokes this consent. Idempotent: revoking an already-revoked consent
     * is a no-op.
     */
    public void revoke() {
        if (!active) {
            return;
        }
        this.active = false;
        this.revokedAt = Instant.now();
    }

    /**
     * Re-activates a previously revoked consent (e.g., patient re-consents
     * under the same document). Requires a new signed document upstream.
     */
    public void reactivate() {
        if (active) {
            return;
        }
        this.active = true;
        this.revokedAt = null;
    }

    public boolean isActive() {
        return active;
    }

    public boolean isRevoked() {
        return !active;
    }

    // ── Validation ───────────────────────────────────────────────────────

    private static void validateRevocationConsistency(Instant revokedAt, boolean active) {
        if (active && revokedAt != null) {
            throw new InvalidConsentDataException(
                    "An active consent cannot have a revocation timestamp");
        }
        if (!active && revokedAt == null) {
            throw new InvalidConsentDataException(
                    "A revoked consent must have a revocation timestamp");
        }
    }

    private static String validateDocumentHash(String hash) {
        if (hash == null) {
            return null; // document is optional
        }
        String trimmed = hash.trim();
        if (trimmed.length() != 64) {
            throw new InvalidConsentDataException(
                    "Document hash must be a SHA-256 hex string (64 characters)");
        }
        if (!trimmed.matches("[0-9a-fA-F]{64}")) {
            throw new InvalidConsentDataException(
                    "Document hash must be a valid hexadecimal SHA-256 string");
        }
        return trimmed.toLowerCase();
    }

    private static int validateVersion(int version) {
        if (version < 1) {
            throw new InvalidConsentDataException("Version must be >= 1");
        }
        return version;
    }

    private static String validateNotBlank(String value, String message) {
        if (value == null || value.trim().isEmpty()) {
            throw new InvalidConsentDataException(message);
        }
        return value.trim();
    }

    private static String trimOrNull(String value) {
        return value != null ? value.trim() : null;
    }

    // ── Getters ──────────────────────────────────────────────────────────

    public ConsentId getId() {
        return id;
    }

    public PatientId getPatientId() {
        return patientId;
    }

    public UUID getGrantedToUserId() {
        return grantedToUserId;
    }

    public ConsentType getConsentType() {
        return consentType;
    }

    public String getDocumentUrl() {
        return documentUrl;
    }

    public String getDocumentHash() {
        return documentHash;
    }

    public String getSignature() {
        return signature;
    }

    public Instant getGrantedAt() {
        return grantedAt;
    }

    public Instant getRevokedAt() {
        return revokedAt;
    }

    public int getVersion() {
        return version;
    }
}