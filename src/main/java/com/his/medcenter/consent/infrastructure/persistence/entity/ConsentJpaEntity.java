package com.his.medcenter.consent.infrastructure.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.UUID;

/**
 * JPA Entity representing the persistent database representation of a Consent.
 */
@Entity
@Table(name = "consents")
public class ConsentJpaEntity {

    @Id
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @Column(name = "patient_id", nullable = false, updatable = false)
    private UUID patientId;

    @Column(name = "granted_to_user_id")
    private UUID grantedToUserId;

    @Column(name = "consent_type", nullable = false, length = 50)
    private String consentType;

    @Column(name = "document_url", columnDefinition = "TEXT")
    private String documentUrl;

    @Column(name = "document_hash", length = 64)
    private String documentHash;

    @Column(name = "signature", nullable = false, columnDefinition = "TEXT")
    private String signature;

    @Column(name = "granted_at", nullable = false, updatable = false)
    private Instant grantedAt;

    @Column(name = "revoked_at")
    private Instant revokedAt;

    @Column(name = "is_active", nullable = false)
    private boolean active;

    @Column(name = "version", nullable = false)
    private int version;

    public ConsentJpaEntity() {
    }

    public ConsentJpaEntity(
            UUID id,
            UUID patientId,
            UUID grantedToUserId,
            String consentType,
            String documentUrl,
            String documentHash,
            String signature,
            Instant grantedAt,
            Instant revokedAt,
            boolean active,
            int version
    ) {
        this.id = id;
        this.patientId = patientId;
        this.grantedToUserId = grantedToUserId;
        this.consentType = consentType;
        this.documentUrl = documentUrl;
        this.documentHash = documentHash;
        this.signature = signature;
        this.grantedAt = grantedAt;
        this.revokedAt = revokedAt;
        this.active = active;
        this.version = version;
    }

    // Getters and Setters

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }

    public UUID getPatientId() { return patientId; }
    public void setPatientId(UUID patientId) { this.patientId = patientId; }

    public UUID getGrantedToUserId() { return grantedToUserId; }
    public void setGrantedToUserId(UUID grantedToUserId) { this.grantedToUserId = grantedToUserId; }

    public String getConsentType() { return consentType; }
    public void setConsentType(String consentType) { this.consentType = consentType; }

    public String getDocumentUrl() { return documentUrl; }
    public void setDocumentUrl(String documentUrl) { this.documentUrl = documentUrl; }

    public String getDocumentHash() { return documentHash; }
    public void setDocumentHash(String documentHash) { this.documentHash = documentHash; }

    public String getSignature() { return signature; }
    public void setSignature(String signature) { this.signature = signature; }

    public Instant getGrantedAt() { return grantedAt; }
    public void setGrantedAt(Instant grantedAt) { this.grantedAt = grantedAt; }

    public Instant getRevokedAt() { return revokedAt; }
    public void setRevokedAt(Instant revokedAt) { this.revokedAt = revokedAt; }

    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }

    public int getVersion() { return version; }
    public void setVersion(int version) { this.version = version; }
}