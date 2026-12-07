package com.his.medcenter.pharmacy.infrastructure.persistence.mapper;

import com.his.medcenter.pharmacy.domain.model.StockId;
import com.his.medcenter.pharmacy.domain.model.StockMovement;
import com.his.medcenter.pharmacy.domain.model.StockMovementId;
import com.his.medcenter.pharmacy.infrastructure.persistence.entity.StockJpaEntity;
import com.his.medcenter.pharmacy.infrastructure.persistence.entity.StockMovementJpaEntity;
import org.springframework.stereotype.Component;

import java.util.UUID;

/**
 * Maps between the {@link StockMovement} domain model and {@link StockMovementJpaEntity}.
 */
@Component
public class StockMovementPersistenceMapper {

    public StockMovementJpaEntity toJpaEntity(
            StockMovement movement,
            StockJpaEntity stock) {
        if (movement == null) {
            return null;
        }

        return new StockMovementJpaEntity(
                movement.getId() != null ? movement.getId().value() : null,
                stock,
                movement.getMovementType(),
                movement.getQuantity(),
                movement.getQuantityOnHandBefore(),
                movement.getQuantityOnHandAfter(),
                movement.getQuantityReservedBefore(),
                movement.getQuantityReservedAfter(),
                movement.getReason(),
                movement.getReferenceId(),
                movement.getReferenceType(),
                movement.getPerformedBy() != null ? movement.getPerformedBy().toString() : null,
                movement.getNotes(),
                movement.getCreatedAt());
    }

    public StockMovement toDomain(StockMovementJpaEntity entity) {
        if (entity == null) {
            return null;
        }

        return StockMovement.reconstitute(
                StockMovementId.of(entity.getId()),
                StockId.of(entity.getStock().getId()),
                entity.getMovementType(),
                entity.getQuantity(),
                entity.getQuantityBefore(),
                entity.getQuantityAfter(),
                entity.getReservedBefore(),
                entity.getReservedAfter(),
                entity.getReason(),
                entity.getReferenceId(),
                entity.getReferenceType(),
                entity.getPerformedBy() != null ? UUID.fromString(entity.getPerformedBy()) : null,
                entity.getNotes(),
                entity.getCreatedAt());
    }
}
