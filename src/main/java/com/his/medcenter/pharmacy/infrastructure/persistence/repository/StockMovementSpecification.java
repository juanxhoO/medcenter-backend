package com.his.medcenter.pharmacy.infrastructure.persistence.repository;

import com.his.medcenter.pharmacy.domain.model.StockMovementFilter;
import com.his.medcenter.pharmacy.infrastructure.persistence.entity.StockMovementJpaEntity;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;

/**
 * Builds dynamic JPA {@link Specification} predicates from {@link StockMovementFilter}.
 */
public final class StockMovementSpecification {

    private StockMovementSpecification() {
    }

    public static Specification<StockMovementJpaEntity> withFilter(StockMovementFilter filter) {
        return (root, query, cb) -> {
            if (filter == null) {
                return cb.conjunction();
            }

            List<Predicate> predicates = new ArrayList<>();

            if (filter.stockId() != null) {
                predicates.add(cb.equal(root.get("stock").get("id"), filter.stockId()));
            }
            if (filter.medicationId() != null) {
                predicates.add(cb.equal(
                        root.get("stock").get("medication").get("id"),
                        filter.medicationId()));
            }
            if (filter.movementType() != null) {
                predicates.add(cb.equal(root.get("movementType"), filter.movementType()));
            }
            if (filter.referenceType() != null && !filter.referenceType().isBlank()) {
                predicates.add(cb.equal(root.get("referenceType"), filter.referenceType().trim()));
            }
            if (filter.referenceId() != null && !filter.referenceId().isBlank()) {
                predicates.add(cb.equal(root.get("referenceId"), filter.referenceId().trim()));
            }
            if (filter.performedBy() != null) {
                predicates.add(cb.equal(root.get("performedBy"), filter.performedBy().toString()));
            }
            if (filter.createdAtFrom() != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("createdAt"), filter.createdAtFrom()));
            }
            if (filter.createdAtTo() != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("createdAt"), filter.createdAtTo()));
            }

            return cb.and(predicates.toArray(Predicate[]::new));
        };
    }
}
