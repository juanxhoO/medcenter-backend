package com.his.medcenter.pharmacy.infrastructure.persistence.repository;

import com.his.medcenter.pharmacy.infrastructure.persistence.entity.MedicationJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;
import java.util.Optional;

/**
 * Spring Data JPA repository for Medication persistence operations.
 */
public interface SpringDataJpaMedicationRepository
        extends JpaRepository<MedicationJpaEntity, Long>,
                JpaSpecificationExecutor<MedicationJpaEntity> {

    // ── Single-entity lookups ────────────────────────────────────────────

    Optional<MedicationJpaEntity> findByCode(String code);

    // ── Collection queries ───────────────────────────────────────────────

    List<MedicationJpaEntity> findByActiveTrue();

    List<MedicationJpaEntity> findByNameContainingIgnoreCase(String name);

    List<MedicationJpaEntity> findByGenericNameContainingIgnoreCase(String genericName);

    // ── Existence checks ─────────────────────────────────────────────────

    boolean existsByCode(String code);
}
