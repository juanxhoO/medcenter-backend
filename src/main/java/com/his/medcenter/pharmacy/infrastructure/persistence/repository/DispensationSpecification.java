package com.his.medcenter.pharmacy.infrastructure.persistence.repository;

import com.his.medcenter.pharmacy.domain.model.DispensationFilter;
import com.his.medcenter.pharmacy.domain.model.DispensationStatus;
import com.his.medcenter.pharmacy.infrastructure.persistence.entity.DispensationItemJpaEntity;
import com.his.medcenter.pharmacy.infrastructure.persistence.entity.DispensationJpaEntity;
import com.his.medcenter.pharmacy.infrastructure.persistence.entity.StockJpaEntity;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import jakarta.persistence.criteria.Subquery;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;

/**
 * Builds dynamic JPA {@link Specification} predicates from {@link DispensationFilter}.
 */
public final class DispensationSpecification {

    private DispensationSpecification() {
    }

    public static Specification<DispensationJpaEntity> withFilter(DispensationFilter filter) {
        return (root, query, cb) -> {
            if (filter == null) {
                return cb.conjunction();
            }

            List<Predicate> predicates = new ArrayList<>();

            if (filter.patientId() != null) {
                predicates.add(cb.equal(root.get("patientId"), filter.patientId()));
            }
            if (filter.prescriptionId() != null) {
                predicates.add(cb.equal(root.get("prescriptionId"), filter.prescriptionId()));
            }
            if (filter.dispensedByStaffId() != null) {
                predicates.add(cb.equal(root.get("dispensedByStaffId"), filter.dispensedByStaffId()));
            }
            if (filter.status() != null) {
                predicates.add(cb.equal(root.get("status"), filter.status()));
            }
            if (filter.dispensationType() != null) {
                predicates.add(cb.equal(root.get("dispensationType"), filter.dispensationType()));
            }
            if (filter.reversed() != null) {
                if (Boolean.TRUE.equals(filter.reversed())) {
                    predicates.add(cb.equal(root.get("status"), DispensationStatus.REVERSED));
                } else {
                    predicates.add(cb.notEqual(root.get("status"), DispensationStatus.REVERSED));
                }
            }
            if (filter.batchNumber() != null && !filter.batchNumber().isBlank()) {
                String pattern = "%" + filter.batchNumber().trim().toLowerCase() + "%";
                Subquery<Long> itemSubquery = query.subquery(Long.class);
                Root<DispensationItemJpaEntity> itemRoot = itemSubquery.from(DispensationItemJpaEntity.class);
                Root<StockJpaEntity> stockRoot = itemSubquery.from(StockJpaEntity.class);

                itemSubquery.select(itemRoot.get("dispensation").get("id"))
                        .where(
                                cb.equal(itemRoot.get("stockId"), stockRoot.get("id")),
                                cb.like(cb.lower(stockRoot.get("batchNumber")), pattern)
                        );
                predicates.add(root.get("id").in(itemSubquery));
            }
            if (filter.search() != null && !filter.search().isBlank()) {
                String pattern = "%" + filter.search().trim().toLowerCase() + "%";
                predicates.add(cb.like(cb.lower(root.get("notes")), pattern));
            }

            return cb.and(predicates.toArray(Predicate[]::new));
        };
    }
}
