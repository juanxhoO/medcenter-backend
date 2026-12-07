package com.his.medcenter.pharmacy.domain.repository;

import com.his.medcenter.common.domain.model.PaginationQuery;
import com.his.medcenter.common.domain.model.PaginationQuery.PagedResult;
import com.his.medcenter.pharmacy.domain.model.StockId;
import com.his.medcenter.pharmacy.domain.model.StockMovement;
import com.his.medcenter.pharmacy.domain.model.StockMovementFilter;
import com.his.medcenter.pharmacy.domain.model.StockMovementId;
import com.his.medcenter.pharmacy.domain.model.StockMovementType;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Domain Repository interface (Outbound Port) for StockMovement records.
 *
 * <p>
 * Stock movements provide an immutable audit trail of inventory operations.
 * They record receipts, reservations, dispensations, write-offs, and
 * adjustments performed on stock batches.
 * </p>
 *
 * <p>
 * Movements should be created as part of the same transaction that modifies
 * the corresponding Stock aggregate.
 * </p>
 */
public interface StockMovementRepository {

        // ── Commands ─────────────────────────────────────────────────────────

        /**
         * Persists a stock movement.
         */
        StockMovement save(StockMovement movement);

        /**
         * Persists multiple stock movements.
         */
        List<StockMovement> saveAll(List<StockMovement> movements);

        // ── Single-entity lookups ────────────────────────────────────────────

        Optional<StockMovement> findById(StockMovementId id);

        // ── Collection queries ───────────────────────────────────────────────

        List<StockMovement> findAll();

        PagedResult<StockMovement> findAll(
                        StockMovementFilter filter,
                        PaginationQuery pagination);

        /**
         * Returns all movements associated with a specific stock batch,
         * ordered by creation date descending.
         */
        List<StockMovement> findByStockId(StockId stockId);

        /**
         * Returns paginated movement history for a stock batch.
         */
        PagedResult<StockMovement> findByStockId(
                        StockId stockId,
                        PaginationQuery pagination);

        /**
         * Returns movements of a specific type.
         */
        List<StockMovement> findByMovementType(StockMovementType movementType);

        /**
         * Returns movements performed by a specific user.
         */
        List<StockMovement> findByPerformedBy(UUID userId);

        /**
         * Returns movements created within a date range.
         */
        List<StockMovement> findByDateRange(
                        LocalDateTime startDate,
                        LocalDateTime endDate);

        /**
         * Returns movements associated with an external reference,
         * such as a prescription or purchase order.
         */
        List<StockMovement> findByReference(
                        String referenceType,
                        String referenceId);

        // ── Existence checks ─────────────────────────────────────────────────

        boolean existsById(StockMovementId id);

        boolean existsByStockId(StockId stockId);
}