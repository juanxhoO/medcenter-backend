package com.his.medcenter.pharmacy.infrastructure.persistence.repository;

import com.his.medcenter.common.domain.model.PaginationQuery;
import com.his.medcenter.common.domain.model.PaginationQuery.PagedResult;
import com.his.medcenter.pharmacy.domain.model.*;
import com.his.medcenter.pharmacy.domain.repository.DispensationRepository;
import com.his.medcenter.pharmacy.infrastructure.persistence.entity.DispensationJpaEntity;
import com.his.medcenter.pharmacy.infrastructure.persistence.mapper.DispensationPersistenceMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

/**
 * Adapter implementing the domain's {@link DispensationRepository} port using Spring Data JPA.
 */
@Repository
public class DispensationRepositoryImpl implements DispensationRepository {

    private static final Set<String> ALLOWED_SORT_FIELDS = Set.of(
            "dispensedAt",
            "status",
            "dispensationType",
            "totalAmount",
            "patientAmount",
            "coveredAmount",
            "createdAt",
            "updatedAt"
    );

    private static final String DEFAULT_SORT_FIELD = "dispensedAt";

    private final SpringDataJpaDispensationRepository jpaRepository;
    private final DispensationPersistenceMapper mapper;

    public DispensationRepositoryImpl(
            SpringDataJpaDispensationRepository jpaRepository,
            DispensationPersistenceMapper mapper
    ) {
        this.jpaRepository = Objects.requireNonNull(
                jpaRepository,
                "SpringDataJpaDispensationRepository cannot be null");
        this.mapper = Objects.requireNonNull(
                mapper,
                "DispensationPersistenceMapper cannot be null");
    }

    // ── Commands ─────────────────────────────────────────────────────────

    @Override
    public Dispensation save(Dispensation dispensation) {
        DispensationJpaEntity entity;
        if (dispensation.getId() != null) {
            entity = jpaRepository.findById(dispensation.getId().value())
                    .orElseGet(() -> mapper.toJpaEntity(dispensation));
            mapper.updateJpaEntity(dispensation, entity);
        } else {
            entity = mapper.toJpaEntity(dispensation);
        }

        DispensationJpaEntity saved = jpaRepository.save(entity);
        return mapper.toDomain(saved);
    }

    @Override
    public void delete(DispensationId id) {
        jpaRepository.deleteById(id.value());
    }

    // ── Single-entity lookups ────────────────────────────────────────────

    @Override
    public Optional<Dispensation> findById(DispensationId id) {
        return jpaRepository.findById(id.value())
                .map(mapper::toDomain);
    }

    @Override
    public Optional<Dispensation> findByIdForUpdate(DispensationId id) {
        return jpaRepository.findByIdForUpdate(id.value())
                .map(mapper::toDomain);
    }

    // ── Collection queries ───────────────────────────────────────────────

    @Override
    public List<Dispensation> findAll() {
        return jpaRepository.findAll(Sort.by(Sort.Direction.DESC, DEFAULT_SORT_FIELD))
                .stream()
                .map(mapper::toDomain)
                .toList();
    }

    @Override
    public PagedResult<Dispensation> findAll(
            DispensationFilter filter,
            PaginationQuery pagination
    ) {
        String sortField = pagination.sortBy() != null
                && ALLOWED_SORT_FIELDS.contains(pagination.sortBy())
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

        Page<DispensationJpaEntity> page = jpaRepository.findAll(
                DispensationSpecification.withFilter(filter),
                pageable
        );

        List<Dispensation> items = page.getContent().stream()
                .map(mapper::toDomain)
                .toList();

        return new PagedResult<>(
                items,
                page.hasNext(),
                page.getTotalElements()
        );
    }

    @Override
    public List<Dispensation> findByPatientId(Long patientId) {
        return jpaRepository.findByPatientIdOrderByDispensedAtDesc(patientId)
                .stream()
                .map(mapper::toDomain)
                .toList();
    }

    @Override
    public List<Dispensation> findByPrescriptionId(Long prescriptionId) {
        return jpaRepository.findByPrescriptionIdOrderByDispensedAtDesc(prescriptionId)
                .stream()
                .map(mapper::toDomain)
                .toList();
    }

    @Override
    public List<Dispensation> findByDispensedByStaffId(Long staffId) {
        return jpaRepository.findByDispensedByStaffIdOrderByDispensedAtDesc(staffId)
                .stream()
                .map(mapper::toDomain)
                .toList();
    }

    @Override
    public List<Dispensation> findByStatus(DispensationStatus status) {
        return jpaRepository.findByStatusOrderByDispensedAtDesc(status)
                .stream()
                .map(mapper::toDomain)
                .toList();
    }

    @Override
    public List<Dispensation> findByDispensationType(DispensationType dispensationType) {
        return jpaRepository.findByDispensationTypeOrderByDispensedAtDesc(dispensationType)
                .stream()
                .map(mapper::toDomain)
                .toList();
    }

    @Override
    public List<Dispensation> findByDispensedAtBetween(LocalDateTime start, LocalDateTime end) {
        return jpaRepository.findByDispensedAtBetweenOrderByDispensedAtDesc(start, end)
                .stream()
                .map(mapper::toDomain)
                .toList();
    }

    @Override
    public List<Dispensation> findByDispensedDate(LocalDate date) {
        LocalDateTime start = date.atStartOfDay();
        LocalDateTime end = date.atTime(LocalTime.MAX);
        return findByDispensedAtBetween(start, end);
    }

    // ── Aggregate / reporting queries ────────────────────────────────────

    @Override
    public long countByPrescriptionId(Long prescriptionId) {
        return jpaRepository.countByPrescriptionId(prescriptionId);
    }

    @Override
    public long countByPatientId(Long patientId) {
        return jpaRepository.countByPatientId(patientId);
    }

    @Override
    public Optional<BigDecimal> sumTotalAmountBetween(LocalDateTime start, LocalDateTime end) {
        return jpaRepository.sumTotalAmountBetween(start, end);
    }

    @Override
    public Optional<BigDecimal> sumPatientAmountBetween(LocalDateTime start, LocalDateTime end) {
        return jpaRepository.sumPatientAmountBetween(start, end);
    }

    @Override
    public Optional<BigDecimal> sumCoveredAmountBetween(LocalDateTime start, LocalDateTime end) {
        return jpaRepository.sumCoveredAmountBetween(start, end);
    }

    // ── Existence checks ─────────────────────────────────────────────────

    @Override
    public boolean existsById(DispensationId id) {
        return jpaRepository.existsById(id.value());
    }

    @Override
    public boolean existsByPrescriptionId(Long prescriptionId) {
        return jpaRepository.existsByPrescriptionId(prescriptionId);
    }

    @Override
    public boolean existsByPatientId(Long patientId) {
        return jpaRepository.existsByPatientId(patientId);
    }
}
