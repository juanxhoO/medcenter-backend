package com.his.medcenter.consent.infrastructure.persistence.mapper;

import com.his.medcenter.consent.domain.model.Consent;
import com.his.medcenter.consent.domain.model.ConsentId;
import com.his.medcenter.consent.domain.model.ConsentType;
import com.his.medcenter.patient.domain.model.PatientId;
import com.his.medcenter.consent.infrastructure.persistence.entity.ConsentJpaEntity;
import org.springframework.stereotype.Component;

/**
 * Maps between the Domain Consent Aggregate Root and the JPA Persistence Entity.
 */
@Component
public class ConsentPersistenceMapper {

    public ConsentJpaEntity toJpaEntity(Consent consent) {
        if (consent == null) {
            return null;
        }
        return new ConsentJpaEntity(
                consent.getId().value(),
                consent.getPatientId().value(),
                consent.getGrantedToUserId(),
                consent.getConsentType().name(),
                consent.getDocumentUrl(),
                consent.getDocumentHash(),
                consent.getSignature(),
                consent.getGrantedAt(),
                consent.getRevokedAt(),
                consent.isActive(),
                consent.getVersion()
        );
    }

    public Consent toDomain(ConsentJpaEntity entity) {
        if (entity == null) {
            return null;
        }
        return Consent.reconstitute(
                ConsentId.of(entity.getId()),
                PatientId.of(entity.getPatientId()),
                entity.getGrantedToUserId(),
                ConsentType.valueOf(entity.getConsentType()),
                entity.getDocumentUrl(),
                entity.getDocumentHash(),
                entity.getSignature(),
                entity.getGrantedAt(),
                entity.getRevokedAt(),
                entity.isActive(),
                entity.getVersion()
        );
    }
}