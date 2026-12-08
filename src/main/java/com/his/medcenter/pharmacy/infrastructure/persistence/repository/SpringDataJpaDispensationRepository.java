package com.his.medcenter.pharmacy.infrastructure.persistence.repository;

import com.his.medcenter.pharmacy.domain.model.DispensationStatus;
import com.his.medcenter.pharmacy.domain.model.DispensationType;
import com.his.medcenter.pharmacy.infrastructure.persistence.entity.DispensationJpaEntity;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Spring Data JPA repository for {@link DispensationJpaEntity} persistence operations.
 */
public interface SpringDataJpaDispensationRepository
        extends JpaRepository<DispensationJpaEntity, Long>,
                JpaSpecificationExecutor<DispensationJpaEntity> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT d FROM DispensationJpaEntity d WHERE d.id = :id")
    Optional<DispensationJpaEntity> findByIdForUpdate(@Param("id") Long id);

    List<DispensationJpaEntity> findByPatientIdOrderByDispensedAtDesc(Long patientId);

    List<DispensationJpaEntity> findByPrescriptionIdOrderByDispensedAtDesc(Long prescriptionId);

    List<DispensationJpaEntity> findByDispensedByStaffIdOrderByDispensedAtDesc(Long staffId);

    List<DispensationJpaEntity> findByStatusOrderByDispensedAtDesc(DispensationStatus status);

    List<DispensationJpaEntity> findByDispensationTypeOrderByDispensedAtDesc(
            DispensationType dispensationType);

    List<DispensationJpaEntity> findByDispensedAtBetweenOrderByDispensedAtDesc(
            LocalDateTime start,
            LocalDateTime end);

    long countByPrescriptionId(Long prescriptionId);

    long countByPatientId(Long patientId);

    @Query("""
            SELECT COALESCE(SUM(d.totalAmount), 0)
            FROM DispensationJpaEntity d
            WHERE d.dispensedAt BETWEEN :start AND :end
              AND d.status <> com.his.medcenter.pharmacy.domain.model.DispensationStatus.REVERSED
            """)
    Optional<BigDecimal> sumTotalAmountBetween(
            @Param("start") LocalDateTime start,
            @Param("end") LocalDateTime end);

    @Query("""
            SELECT COALESCE(SUM(d.patientAmount), 0)
            FROM DispensationJpaEntity d
            WHERE d.dispensedAt BETWEEN :start AND :end
              AND d.status <> com.his.medcenter.pharmacy.domain.model.DispensationStatus.REVERSED
            """)
    Optional<BigDecimal> sumPatientAmountBetween(
            @Param("start") LocalDateTime start,
            @Param("end") LocalDateTime end);

    @Query("""
            SELECT COALESCE(SUM(d.coveredAmount), 0)
            FROM DispensationJpaEntity d
            WHERE d.dispensedAt BETWEEN :start AND :end
              AND d.status <> com.his.medcenter.pharmacy.domain.model.DispensationStatus.REVERSED
            """)
    Optional<BigDecimal> sumCoveredAmountBetween(
            @Param("start") LocalDateTime start,
            @Param("end") LocalDateTime end);

    boolean existsByPrescriptionId(Long prescriptionId);

    boolean existsByPatientId(Long patientId);
}
