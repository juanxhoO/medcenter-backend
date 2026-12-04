package com.his.medcenter.pharmacy.infrastructure.persistence.repository;

import com.his.medcenter.pharmacy.domain.model.MedicationFilter;
import com.his.medcenter.pharmacy.infrastructure.persistence.entity.MedicationJpaEntity;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;

/**
 * Builds dynamic JPA {@link Specification} predicates from {@link MedicationFilter}.
 */
public final class MedicationSpecification {

    private MedicationSpecification() {
    }

    public static Specification<MedicationJpaEntity> withFilter(MedicationFilter filter) {
        return (root, query, cb) -> {
            if (filter == null) {
                return cb.conjunction();
            }

            List<Predicate> predicates = new ArrayList<>();

            if (filter.code() != null && !filter.code().isBlank()) {
                predicates.add(cb.like(
                        cb.lower(root.get("code")),
                        "%" + filter.code().trim().toLowerCase() + "%"
                ));
            }

            if (filter.name() != null && !filter.name().isBlank()) {
                predicates.add(cb.like(
                        cb.lower(root.get("name")),
                        "%" + filter.name().trim().toLowerCase() + "%"
                ));
            }

            if (filter.genericName() != null && !filter.genericName().isBlank()) {
                predicates.add(cb.like(
                        cb.lower(root.get("genericName")),
                        "%" + filter.genericName().trim().toLowerCase() + "%"
                ));
            }

            if (filter.dosageForm() != null && !filter.dosageForm().isBlank()) {
                predicates.add(cb.equal(
                        cb.lower(root.get("dosageForm")),
                        filter.dosageForm().trim().toLowerCase()
                ));
            }

            if (filter.strength() != null && !filter.strength().isBlank()) {
                predicates.add(cb.equal(
                        cb.lower(root.get("strength")),
                        filter.strength().trim().toLowerCase()
                ));
            }

            if (filter.controlled() != null) {
                predicates.add(cb.equal(
                        root.get("controlled"),
                        filter.controlled()
                ));
            }

            if (filter.active() != null) {
                predicates.add(cb.equal(
                        root.get("active"),
                        filter.active()
                ));
            }

            return cb.and(predicates.toArray(Predicate[]::new));
        };
    }
}