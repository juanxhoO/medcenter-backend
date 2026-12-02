package com.his.medcenter.consent.infrastructure.persistence.repository;

import com.his.medcenter.consent.infrastructure.persistence.entity.ConsentJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface SpringDataJpaConsentRepository
        extends JpaRepository<ConsentJpaEntity, UUID>, JpaSpecificationExecutor<ConsentJpaEntity> {

    Optional<ConsentJpaEntity> findByDocumentHash(String documentHash);

    List<ConsentJpaEntity> findByPatientId(UUID patientId);

    List<ConsentJpaEntity> findByPatientIdAndActiveTrue(UUID patientId);

    List<ConsentJpaEntity> findByPatientIdAndConsentTypeAndActiveTrue(
            UUID patientId,
            String consentType
    );

    List<ConsentJpaEntity> findByGrantedToUserIdAndActiveTrue(UUID grantedToUserId);

    List<ConsentJpaEntity> findByPatientIdAndGrantedToUserIdAndActiveTrue(
            UUID patientId,
            UUID grantedToUserId
    );

    boolean existsByPatientIdAndConsentTypeAndActiveTrue(
            UUID patientId,
            String consentType
    );

    boolean existsByDocumentHash(String documentHash);
}