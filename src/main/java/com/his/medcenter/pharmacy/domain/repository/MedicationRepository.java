package com.his.medcenter.pharmacy.domain.repository;

import com.his.medcenter.common.domain.model.PaginationQuery;
import com.his.medcenter.common.domain.model.PaginationQuery.PagedResult;
import com.his.medcenter.pharmacy.domain.model.Medication;
import com.his.medcenter.pharmacy.domain.model.MedicationId;
import com.his.medcenter.pharmacy.domain.model.MedicationFilter;

import java.util.List;
import java.util.Optional;

/**
 * Domain Repository interface (Outbound Port) for Medication aggregates.
 * Defines persistence contracts without coupling to database frameworks.
 *
 * <p>The medication catalog stores medication definitions independently
 * from inventory and stock management.</p>
 */
public interface MedicationRepository {

    // ── Commands ─────────────────────────────────────────────────────────

    Medication save(Medication medication);

    // ── Single-entity lookups ────────────────────────────────────────────

    Optional<Medication> findById(MedicationId id);

    Optional<Medication> findByCode(String code);

    // ── Collection queries ────────────────────────────────────────────────

    List<Medication> findAll();

    PagedResult<Medication> findAll(
            MedicationFilter filter,
            PaginationQuery pagination
    );

    List<Medication> findAllActive();

    List<Medication> findByNameContainingIgnoreCase(String name);

    List<Medication> findByGenericNameContainingIgnoreCase(String genericName);

    // ── Existence checks ─────────────────────────────────────────────────

    boolean existsByCode(String code);

    boolean existsById(MedicationId id);
}