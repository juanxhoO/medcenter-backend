package com.his.medcenter.pharmacy.infrastructure.persistence.mapper;

import com.his.medcenter.pharmacy.domain.model.MedicationId;
import com.his.medcenter.pharmacy.domain.model.Stock;
import com.his.medcenter.pharmacy.domain.model.StockId;
import com.his.medcenter.pharmacy.infrastructure.persistence.entity.MedicationJpaEntity;
import com.his.medcenter.pharmacy.infrastructure.persistence.entity.StockJpaEntity;
import org.springframework.stereotype.Component;

/**
 * Maps between the Domain {@link Stock} Aggregate Root and {@link StockJpaEntity}.
 */
@Component
public class StockPersistenceMapper {

    public StockJpaEntity toJpaEntity(Stock stock, MedicationJpaEntity medication) {
        if (stock == null) {
            return null;
        }

        return new StockJpaEntity(
                stock.getId() != null ? stock.getId().value() : null,
                medication,
                stock.getBatchNumber(),
                stock.getQuantityOnHand(),
                stock.getQuantityReserved(),
                stock.getMinStockLevel(),
                stock.getExpiryDate(),
                stock.getReceivedDate(),
                stock.getStorageLocation(),
                0L,
                stock.getCreatedAt(),
                stock.getUpdatedAt()
        );
    }

    public void updateJpaEntity(Stock stock, StockJpaEntity entity) {
        entity.setQuantityOnHand(stock.getQuantityOnHand());
        entity.setQuantityReserved(stock.getQuantityReserved());
        entity.setMinStockLevel(stock.getMinStockLevel());
        entity.setStorageLocation(stock.getStorageLocation());
        entity.setUpdatedAt(stock.getUpdatedAt());
    }

    public Stock toDomain(StockJpaEntity entity) {
        if (entity == null) {
            return null;
        }

        return Stock.reconstitute(
                StockId.of(entity.getId()),
                MedicationId.of(entity.getMedication().getId()),
                entity.getBatchNumber(),
                entity.getQuantityOnHand(),
                entity.getQuantityReserved(),
                entity.getMinStockLevel(),
                entity.getExpiryDate(),
                entity.getReceivedDate(),
                entity.getStorageLocation(),
                entity.getCreatedAt(),
                entity.getUpdatedAt()
        );
    }
}
