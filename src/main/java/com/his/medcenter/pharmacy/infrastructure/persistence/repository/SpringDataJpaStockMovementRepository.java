package com.his.medcenter.pharmacy.infrastructure.persistence.repository;

import com.his.medcenter.pharmacy.domain.model.StockMovementType;
import com.his.medcenter.pharmacy.infrastructure.persistence.entity.StockMovementJpaEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Spring Data JPA repository for {@link StockMovementJpaEntity}
 * persistence operations.
 */
public interface SpringDataJpaStockMovementRepository
        extends JpaRepository<StockMovementJpaEntity, Long>,
                JpaSpecificationExecutor<StockMovementJpaEntity> {

    List<StockMovementJpaEntity> findByStockIdOrderByCreatedAtDesc(Long stockId);

    Page<StockMovementJpaEntity> findByStockId(Long stockId, Pageable pageable);

    List<StockMovementJpaEntity> findByMovementTypeOrderByCreatedAtDesc(StockMovementType movementType);

    List<StockMovementJpaEntity> findByPerformedByOrderByCreatedAtDesc(String performedBy);

    List<StockMovementJpaEntity> findByCreatedAtBetweenOrderByCreatedAtDesc(
            LocalDateTime startDate,
            LocalDateTime endDate);

    List<StockMovementJpaEntity> findByReferenceTypeAndReferenceIdOrderByCreatedAtDesc(
            String referenceType,
            String referenceId);

    boolean existsByStockId(Long stockId);
}
