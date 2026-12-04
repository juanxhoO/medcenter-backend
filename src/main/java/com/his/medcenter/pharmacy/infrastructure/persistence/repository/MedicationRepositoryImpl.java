package com.his.medcenter.pharmacy.infrastructure.persistence.repository;

import com.his.medcenter.common.domain.model.PaginationQuery;
import com.his.medcenter.common.domain.model.PaginationQuery.PagedResult;
import com.his.medcenter.pharmacy.domain.model.Medication;
import com.his.medcenter.pharmacy.domain.model.MedicationFilter;
import com.his.medcenter.pharmacy.domain.model.MedicationId;
import com.his.medcenter.pharmacy.domain.repository.MedicationRepository;
import com.his.medcenter.pharmacy.infrastructure.persistence.entity.MedicationJpaEntity;
import com.his.medcenter.pharmacy.infrastructure.persistence.mapper.MedicationPersistenceMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

/**
 * Adapter implementing the domain's MedicationRepository port using Spring Data JPA.
 */
@Repository
public class MedicationRepositoryImpl implements MedicationRepository {

    private static final Set<String> ALLOWED_SORT_FIELDS = Set.of(
            "code",
            "name",
            "genericName",
            "dosageForm",
            "strength",
            "unitPrice",
            "controlled",
            "active",
            "createdAt",
            "updatedAt"
    );

    private static final String DEFAULT_SORT_FIELD = "name";

    private final SpringDataJpaMedicationRepository jpaRepository;
    private final MedicationPersistenceMapper mapper;

    public MedicationRepositoryImpl(
            SpringDataJpaMedicationRepository jpaRepository,
            MedicationPersistenceMapper mapper
    ) {
        this.jpaRepository = Objects.requireNonNull(
                jpaRepository,
                "SpringDataJpaMedicationRepository cannot be null"
        );
        this.mapper = Objects.requireNonNull(
                mapper,
                "MedicationPersistenceMapper cannot be null"
        );
    }

    // ── Commands ─────────────────────────────────────────────────────────

    @Override
    public Medication save(Medication medication) {
        MedicationJpaEntity entity = mapper.toJpaEntity(medication);
        MedicationJpaEntity saved = jpaRepository.save(entity);
        return mapper.toDomain(saved);
    }

    // ── Single-entity lookups ────────────────────────────────────────────

    @Override
    public Optional<Medication> findById(MedicationId id) {
        return jpaRepository.findById(id.value())
                .map(mapper::toDomain);
    }

    @Override
    public Optional<Medication> findByCode(String code) {
        return jpaRepository.findByCode(code)
                .map(mapper::toDomain);
    }

    // ── Collection queries ───────────────────────────────────────────────

    @Override
    public List<Medication> findAll() {
        return jpaRepository.findAll().stream()
                .map(mapper::toDomain)
                .toList();
    }

    @Override
    public PagedResult<Medication> findAll(
            MedicationFilter filter,
            PaginationQuery pagination
    ) {
        String sortField = (pagination.sortBy() != null
                && ALLOWED_SORT_FIELDS.contains(pagination.sortBy()))
                ? pagination.sortBy()
                : DEFAULT_SORT_FIELD;

        Sort.Direction direction = pagination.sortDirection().isAscending()
                ? Sort.Direction.ASC
                : Sort.Direction.DESC;

        Pageable pageable = PageRequest.of(
                pagination.zeroBasedPage(),
                pagination.limit(),
                Sort.by(direction, sortField)
        );

        Page<MedicationJpaEntity> page = jpaRepository.findAll(
                MedicationSpecification.withFilter(filter),
                pageable
        );

        List<Medication> items = page.getContent().stream()
                .map(mapper::toDomain)
                .toList();

        return new PagedResult<>(
                items,
                page.hasNext(),
                page.getTotalElements()
        );
    }

    @Override
    public List<Medication> findAllActive() {
        return jpaRepository.findByActiveTrue().stream()
                .map(mapper::toDomain)
                .toList();
    }

    @Override
    public List<Medication> findByNameContainingIgnoreCase(String name) {
        return jpaRepository.findByNameContainingIgnoreCase(name).stream()
                .map(mapper::toDomain)
                .toList();
    }

    @Override
    public List<Medication> findByGenericNameContainingIgnoreCase(String genericName) {
        return jpaRepository.findByGenericNameContainingIgnoreCase(genericName).stream()
                .map(mapper::toDomain)
                .toList();
    }

    // ── Existence checks ─────────────────────────────────────────────────

    @Override
    public boolean existsByCode(String code) {
        return jpaRepository.existsByCode(code);
    }

    @Override
    public boolean existsById(MedicationId id) {
        return jpaRepository.existsById(id.value());
    }
}