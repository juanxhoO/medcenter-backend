package com.his.medcenter.pharmacy.infrastructure.persistence.repository;

import com.his.medcenter.pharmacy.domain.model.StockFilter;
import com.his.medcenter.pharmacy.infrastructure.persistence.entity.StockJpaEntity;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Builds dynamic JPA {@link Specification} predicates from {@link StockFilter}.
 */
public final class StockSpecification {

    private StockSpecification() {
    }

    public static Specification<StockJpaEntity> withFilter(
            StockFilter filter
    ) {
        return (root, query, cb) -> {
            if (filter == null) {
                return cb.conjunction();
            }

            List<Predicate> predicates = new ArrayList<>();

            // Medication ID
            if (filter.medicationId() != null) {
                predicates.add(cb.equal(
                        root.get("medication").get("id"),
                        filter.medicationId()
                ));
            }

            // Batch number (partial, case-insensitive)
            if (filter.batchNumber() != null && !filter.batchNumber().isBlank()) {
                predicates.add(cb.like(
                        cb.lower(root.get("batchNumber")),
                        "%" + filter.batchNumber().trim().toLowerCase() + "%"
                ));
            }

            // Expiration date range
            if (filter.expiryDateFrom() != null) {
                predicates.add(cb.greaterThanOrEqualTo(
                        root.get("expiryDate"),
                        filter.expiryDateFrom()
                ));
            }

            if (filter.expiryDateTo() != null) {
                predicates.add(cb.lessThanOrEqualTo(
                        root.get("expiryDate"),
                        filter.expiryDateTo()
                ));
            }

            // Received date range
            if (filter.receivedDateFrom() != null) {
                predicates.add(cb.greaterThanOrEqualTo(
                        root.get("receivedDate"),
                        filter.receivedDateFrom()
                ));
            }

            if (filter.receivedDateTo() != null) {
                predicates.add(cb.lessThanOrEqualTo(
                        root.get("receivedDate"),
                        filter.receivedDateTo()
                ));
            }

            // Storage location (partial, case-insensitive)
            if (filter.storageLocation() != null && !filter.storageLocation().isBlank()) {
                predicates.add(cb.like(
                        cb.lower(root.get("storageLocation")),
                        "%" + filter.storageLocation().trim().toLowerCase() + "%"
                ));
            }

            // Only batches with available quantities
            if (Boolean.TRUE.equals(filter.availableOnly())) {
                predicates.add(cb.greaterThan(
                        root.get("quantityOnHand"),
                        root.get("quantityReserved")
                ));
            }

            // Only batches expiring from today onwards
            // The expiration window is handled separately by the query service.
            if (Boolean.TRUE.equals(filter.expiringOnly())) {
                predicates.add(cb.greaterThanOrEqualTo(
                        root.get("expiryDate"),
                        LocalDate.now()
                ));
            }

            return cb.and(predicates.toArray(Predicate[]::new));
        };
    }
}