package com.his.medcenter.pharmacy.domain.repository;

import com.his.medcenter.common.domain.model.PaginationQuery;
import com.his.medcenter.common.domain.model.PaginationQuery.PagedResult;
import com.his.medcenter.pharmacy.domain.model.Dispensation;
import com.his.medcenter.pharmacy.domain.model.DispensationId;
import com.his.medcenter.pharmacy.domain.model.DispensationStatus;
import com.his.medcenter.pharmacy.domain.model.DispensationType;
import com.his.medcenter.pharmacy.domain.model.DispensationFilter;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Domain Repository interface (Outbound Port) for {@link Dispensation}
 * aggregates.
 *
 * <p>
 * A dispensation represents the actual delivery of medications to a patient.
 * It may be associated with a prescription or created independently,
 * for example in emergency or inpatient scenarios.
 * </p>
 *
 * <p>
 * Each dispensation contains one or more DispensationItems. Inventory
 * consumption and stock movements are coordinated by the application
 * service, not by this repository.
 * </p>
 */
public interface DispensationRepository {

        // ── Commands ─────────────────────────────────────────────────────

        Dispensation save(Dispensation dispensation);

        void delete(DispensationId id);

        // ── Single-entity lookups ────────────────────────────────────────

        Optional<Dispensation> findById(DispensationId id);

        /**
         * Finds a dispensation with an exclusive row lock.
         * Implementations must apply SELECT ... FOR UPDATE.
         *
         * Useful when reversing or modifying a dispensation concurrently.
         */
        Optional<Dispensation> findByIdForUpdate(DispensationId id);

        // ── Collection queries ───────────────────────────────────────────

        List<Dispensation> findAll();

        PagedResult<Dispensation> findAll(
                        DispensationFilter filter,
                        PaginationQuery pagination);

        /**
         * Finds all dispensations belonging to a patient.
         */
        List<Dispensation> findByPatientId(Long patientId);

        /**
         * Finds dispensations associated with a prescription.
         */
        List<Dispensation> findByPrescriptionId(Long prescriptionId);

        /**
         * Finds dispensations performed by a particular staff member.
         */
        List<Dispensation> findByDispensedByStaffId(Long staffId);

        /**
         * Finds dispensations by their current status.
         */
        List<Dispensation> findByStatus(DispensationStatus status);

        /**
         * Finds dispensations by their financial coverage type.
         */
        List<Dispensation> findByDispensationType(
                        DispensationType dispensationType);

        /**
         * Finds dispensations performed within a date-time range.
         */
        List<Dispensation> findByDispensedAtBetween(
                        LocalDateTime start,
                        LocalDateTime end);

        /**
         * Finds all dispensations performed on a specific date.
         */
        List<Dispensation> findByDispensedDate(LocalDate date);

        // ── Aggregate / reporting queries ────────────────────────────────

        /**
         * Returns the number of dispensations associated with a prescription.
         * Useful for tracking partial prescription fulfillment.
         */
        long countByPrescriptionId(Long prescriptionId);

        /**
         * Returns the number of dispensations performed for a patient.
         */
        long countByPatientId(Long patientId);

        /**
         * Calculates the total amount dispensed within a date-time range.
         */
        Optional<java.math.BigDecimal> sumTotalAmountBetween(
                        LocalDateTime start,
                        LocalDateTime end);

        /**
         * Calculates the total amount paid by patients within a date-time range.
         */
        Optional<java.math.BigDecimal> sumPatientAmountBetween(
                        LocalDateTime start,
                        LocalDateTime end);

        /**
         * Calculates the total amount covered by insurance or other funding
         * sources within a date-time range.
         */
        Optional<java.math.BigDecimal> sumCoveredAmountBetween(
                        LocalDateTime start,
                        LocalDateTime end);

        // ── Existence checks ─────────────────────────────────────────────

        boolean existsById(DispensationId id);

        boolean existsByPrescriptionId(Long prescriptionId);

        boolean existsByPatientId(Long patientId);
}