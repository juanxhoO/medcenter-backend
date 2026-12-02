package com.his.medcenter.consent.infrastructure.persistence.repository;

import com.his.medcenter.consent.domain.model.ConsentFilter;
import com.his.medcenter.consent.infrastructure.persistence.entity.ConsentJpaEntity;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;

/**
 * Builds dynamic JPA {@link Specification} predicates from {@link ConsentFilter}.
 */
public final class ConsentSpecification {

    private ConsentSpecification() {
    }

    public static Specification<ConsentJpaEntity> withFilter(ConsentFilter filter) {
        return (root, query, cb) -> {
            if (filter == null) {
                return cb.conjunction();
            }

            List<Predicate> predicates = new ArrayList<>();

            if (filter.patientId() != null) {
                predicates.add(cb.equal(root.get("patientId"), filter.patientId()));
            }
            if (filter.grantedToUserId() != null) {
                predicates.add(cb.equal(root.get("grantedToUserId"), filter.grantedToUserId()));
            }
            if (filter.consentType() != null) {
                predicates.add(cb.equal(root.get("consentType"), filter.consentType().name()));
            }
            if (filter.active() != null) {
                predicates.add(cb.equal(root.get("active"), filter.active()));
            }
            if (filter.documentHash() != null && !filter.documentHash().isBlank()) {
                predicates.add(cb.equal(
                        root.get("documentHash"),
                        filter.documentHash().trim().toLowerCase()
                ));
            }

            return cb.and(predicates.toArray(Predicate[]::new));
        };
    }
}

