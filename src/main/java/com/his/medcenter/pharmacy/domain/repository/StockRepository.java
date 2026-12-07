package com.his.medcenter.pharmacy.domain.repository;

import com.his.medcenter.common.domain.model.PaginationQuery;
import com.his.medcenter.common.domain.model.PaginationQuery.PagedResult;
import com.his.medcenter.pharmacy.domain.model.MedicationId;
import com.his.medcenter.pharmacy.domain.model.MedicationStockSummary;
import com.his.medcenter.pharmacy.domain.model.Stock;
import com.his.medcenter.pharmacy.domain.model.StockId;
import com.his.medcenter.pharmacy.domain.model.StockFilter;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Domain Repository interface (Outbound Port) for {@link PharmacyStock}
 * aggregates.
 *
 * <p>
 * Inventory is stored at the <b>batch level</b>: one {@code PharmacyStock}
 * instance per physical delivery of a medication. Aggregate totals per
 * medication are exposed via {@link #summarizeByMedication(MedicationId)} and
 * {@link #findLowStockSummaries()} and are derived, never persisted.
 * </p>
 */
public interface StockRepository {

        // ── Commands ─────────────────────────────────────────────────────────

        Stock save(Stock stock);

        void delete(StockId id);

        // ── Single-entity lookups ────────────────────────────────────────────

        Optional<Stock> findById(StockId id);

        Optional<Stock> findByMedicationIdAndBatchNumber(
                        MedicationId medicationId,
                        String batchNumber);

        /**
         * Finds a batch with an exclusive row lock for concurrent dispensing.
         * Implementations must apply {@code SELECT ... FOR UPDATE}.
         */
        Optional<Stock> findByIdForUpdate(StockId id);

        // ── Collection queries ────────────────────────────────────────────────

        List<Stock> findAll();

        PagedResult<Stock> findAll(
                        StockFilter filter,
                        PaginationQuery pagination);

        List<Stock> findByMedicationId(MedicationId medicationId);

        /**
         * Returns batches of a medication that have available quantity
         * (onHand - reserved > 0) and are not expired as of {@code today},
         * ordered by FEFO (earliest expiry first, then batch number).
         */
        List<Stock> findAvailableBatchesForFefo(
                        MedicationId medicationId,
                        LocalDate today);

        /**
         * Returns all batches whose expiry date falls on or before {@code threshold}
         * and that still have on-hand quantity. Used by the expiry alert job
         * (feeds {@code MedicationExpiringEvent}).
         */
        List<Stock> findExpiringBatches(LocalDate threshold);

        /**
         * Returns all expired batches that still have on-hand quantity.
         * Used by scheduled write-off / reporting jobs.
         */
        List<Stock> findExpiredBatches(LocalDate today);

        /**
         * Returns batches of a medication whose available quantity is below
         * their batch-level minimum stock level. Used by {@code StockLowEvent}.
         */
        List<Stock> findLowStockBatches();

        List<Stock> findByStorageLocation(String storageLocation);

        // ── Aggregate / read-model queries ───────────────────────────────────

        /**
         * Aggregated totals for a single medication across all its batches.
         * Returns empty if the medication has no stock records.
         */
        Optional<MedicationStockSummary> summarizeByMedication(MedicationId medicationId);

        /**
         * Aggregated totals for every medication whose total available quantity
         * is below its minimum stock level. Feeds the low-stock dashboard and
         * {@code StockLowEvent} publisher.
         */
        List<MedicationStockSummary> findLowStockSummaries();

        /**
         * Total available quantity across all batches for a medication.
         * Convenience method for quick availability checks.
         */
        int totalAvailableQuantity(MedicationId medicationId);

        /**
         * Sum of on-hand quantity across all batches for a medication.
         */
        int totalOnHandQuantity(MedicationId medicationId);

        // ── Existence checks ─────────────────────────────────────────────────

        boolean existsById(StockId id);

        boolean existsByMedicationIdAndBatchNumber(
                        MedicationId medicationId,
                        String batchNumber);

        boolean existsByMedicationId(MedicationId medicationId);
}