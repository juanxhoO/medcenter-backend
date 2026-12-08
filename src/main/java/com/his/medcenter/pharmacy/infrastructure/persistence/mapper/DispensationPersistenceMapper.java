package com.his.medcenter.pharmacy.infrastructure.persistence.mapper;

import com.his.medcenter.pharmacy.domain.model.*;
import com.his.medcenter.pharmacy.infrastructure.persistence.entity.DispensationItemJpaEntity;
import com.his.medcenter.pharmacy.infrastructure.persistence.entity.DispensationJpaEntity;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Maps between the Domain {@link Dispensation} Aggregate Root and {@link DispensationJpaEntity}.
 */
@Component
public class DispensationPersistenceMapper {

    public DispensationJpaEntity toJpaEntity(Dispensation dispensation) {
        if (dispensation == null) {
            return null;
        }

        DispensationJpaEntity entity = new DispensationJpaEntity(
                dispensation.getId() != null ? dispensation.getId().value() : null,
                dispensation.getPrescriptionId(),
                dispensation.getPatientId(),
                dispensation.getDispensedByStaffId(),
                dispensation.getDispensationType(),
                dispensation.getStatus(),
                dispensation.getTotalAmount(),
                dispensation.getPatientAmount(),
                dispensation.getCoveredAmount(),
                dispensation.getDispensedAt(),
                dispensation.getCreatedAt(),
                dispensation.getUpdatedAt(),
                dispensation.getNotes()
        );

        dispensation.getItems().forEach(item -> entity.addItem(toItemJpaEntity(item)));
        return entity;
    }

    public void updateJpaEntity(Dispensation dispensation, DispensationJpaEntity entity) {
        entity.setStatus(dispensation.getStatus());
        entity.setNotes(dispensation.getNotes());
        entity.setUpdatedAt(dispensation.getUpdatedAt());
    }

    public Dispensation toDomain(DispensationJpaEntity entity) {
        if (entity == null) {
            return null;
        }

        List<DispensationItem> items = entity.getItems().stream()
                .map(this::toItemDomain)
                .toList();

        return Dispensation.reconstitute(
                DispensationId.of(entity.getId()),
                entity.getPrescriptionId(),
                entity.getPatientId(),
                entity.getDispensedByStaffId(),
                entity.getDispensationType(),
                items,
                entity.getStatus(),
                entity.getTotalAmount(),
                entity.getPatientAmount(),
                entity.getCoveredAmount(),
                entity.getDispensedAt(),
                entity.getCreatedAt(),
                entity.getUpdatedAt(),
                entity.getNotes()
        );
    }

    private DispensationItemJpaEntity toItemJpaEntity(DispensationItem item) {
        return new DispensationItemJpaEntity(
                item.getId(),
                item.getPrescriptionItemId(),
                item.getMedicationId().value(),
                item.getStockId().value(),
                item.getQuantity(),
                item.getUnitPriceAtDispense(),
                item.getDosageInstruction()
        );
    }

    private DispensationItem toItemDomain(DispensationItemJpaEntity entity) {
        return DispensationItem.reconstitute(
                entity.getId(),
                entity.getPrescriptionItemId(),
                MedicationId.of(entity.getMedicationId()),
                StockId.of(entity.getStockId()),
                entity.getQuantity(),
                entity.getUnitPriceAtDispense(),
                entity.getDosageInstruction()
        );
    }
}
