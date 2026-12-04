package com.his.medcenter.pharmacy.infrastructure.persistence.mapper;

import com.his.medcenter.pharmacy.domain.model.Medication;
import com.his.medcenter.pharmacy.domain.model.MedicationId;
import com.his.medcenter.pharmacy.infrastructure.persistence.entity.MedicationJpaEntity;
import org.springframework.stereotype.Component;

/**
 * Maps between the Domain Medication Aggregate Root and the JPA Persistence Entity.
 */
@Component
public class MedicationPersistenceMapper {

    public MedicationJpaEntity toJpaEntity(Medication medication) {
        if (medication == null) {
            return null;
        }

        return new MedicationJpaEntity(
                medication.getId() != null ? medication.getId().value() : null,
                medication.getCode(),
                medication.getName(),
                medication.getGenericName(),
                medication.getDosageForm(),
                medication.getStrength(),
                medication.getUnit(),
                medication.getUnitPrice(),
                medication.isControlled(),
                medication.isActive(),
                medication.getCreatedAt(),
                medication.getUpdatedAt()
        );
    }

    public Medication toDomain(MedicationJpaEntity entity) {
        if (entity == null) {
            return null;
        }

        return Medication.reconstitute(
                MedicationId.of(entity.getId()),
                entity.getCode(),
                entity.getName(),
                entity.getGenericName(),
                entity.getDosageForm(),
                entity.getStrength(),
                entity.getUnit(),
                entity.getUnitPrice(),
                entity.isControlled(),
                entity.isActive(),
                entity.getCreatedAt(),
                entity.getUpdatedAt()
        );
    }
}