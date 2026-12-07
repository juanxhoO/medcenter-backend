package com.his.medcenter.pharmacy.infrastructure.persistence.repository;

import com.his.medcenter.pharmacy.infrastructure.persistence.entity.StockJpaEntity;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Spring Data JPA repository for {@link StockJpaEntity} persistence operations.
 */
public interface SpringDataJpaStockRepository
        extends JpaRepository<StockJpaEntity, Long>,
                JpaSpecificationExecutor<StockJpaEntity> {

    Optional<StockJpaEntity> findByMedicationIdAndBatchNumber(Long medicationId, String batchNumber);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT s FROM StockJpaEntity s WHERE s.id = :id")
    Optional<StockJpaEntity> findByIdForUpdate(@Param("id") Long id);

    List<StockJpaEntity> findByMedicationId(Long medicationId);

    @Query("""
            SELECT s FROM StockJpaEntity s
            WHERE s.medication.id = :medicationId
              AND s.quantityOnHand > s.quantityReserved
              AND s.expiryDate > :today
            ORDER BY s.expiryDate ASC, s.batchNumber ASC
            """)
    List<StockJpaEntity> findAvailableBatchesForFefo(
            @Param("medicationId") Long medicationId,
            @Param("today") LocalDate today
    );

    @Query("""
            SELECT s FROM StockJpaEntity s
            WHERE s.expiryDate <= :threshold
              AND s.quantityOnHand > 0
            ORDER BY s.expiryDate ASC
            """)
    List<StockJpaEntity> findExpiringBatches(@Param("threshold") LocalDate threshold);

    @Query("""
            SELECT s FROM StockJpaEntity s
            WHERE s.expiryDate <= :today
              AND s.quantityOnHand > 0
            ORDER BY s.expiryDate ASC
            """)
    List<StockJpaEntity> findExpiredBatches(@Param("today") LocalDate today);

    @Query("""
            SELECT s FROM StockJpaEntity s
            WHERE (s.quantityOnHand - s.quantityReserved) < s.minStockLevel
            """)
    List<StockJpaEntity> findLowStockBatches();

    List<StockJpaEntity> findByStorageLocation(String storageLocation);

    @Query("""
            SELECT COALESCE(SUM(s.quantityOnHand - s.quantityReserved), 0)
            FROM StockJpaEntity s
            WHERE s.medication.id = :medicationId
            """)
    int totalAvailableQuantity(@Param("medicationId") Long medicationId);

    @Query("""
            SELECT COALESCE(SUM(s.quantityOnHand), 0)
            FROM StockJpaEntity s
            WHERE s.medication.id = :medicationId
            """)
    int totalOnHandQuantity(@Param("medicationId") Long medicationId);

    boolean existsByMedicationIdAndBatchNumber(Long medicationId, String batchNumber);

    boolean existsByMedicationId(Long medicationId);
}
