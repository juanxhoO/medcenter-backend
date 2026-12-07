package com.his.medcenter.pharmacy.infrastructure.persistence.repository;

import com.his.medcenter.common.domain.model.PaginationQuery;
import com.his.medcenter.common.domain.model.PaginationQuery.PagedResult;
import com.his.medcenter.pharmacy.domain.model.MedicationId;
import com.his.medcenter.pharmacy.domain.model.MedicationStockSummary;
import com.his.medcenter.pharmacy.domain.model.Stock;
import com.his.medcenter.pharmacy.domain.model.StockFilter;
import com.his.medcenter.pharmacy.domain.model.StockId;
import com.his.medcenter.pharmacy.domain.repository.StockRepository;
import com.his.medcenter.pharmacy.infrastructure.persistence.entity.MedicationJpaEntity;
import com.his.medcenter.pharmacy.infrastructure.persistence.entity.StockJpaEntity;
import com.his.medcenter.pharmacy.infrastructure.persistence.mapper.StockPersistenceMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Adapter implementing the domain's {@link StockRepository} port using Spring Data JPA.
 */
@Repository
public class StockRepositoryImpl implements StockRepository {

    private static final Set<String> ALLOWED_SORT_FIELDS = Set.of(
            "batchNumber",
            "quantityOnHand",
            "quantityReserved",
            "minStockLevel",
            "expiryDate",
            "receivedDate",
            "storageLocation",
            "createdAt",
            "updatedAt"
    );

    private static final String DEFAULT_SORT_FIELD = "expiryDate";

    private final SpringDataJpaStockRepository jpaRepository;
    private final SpringDataJpaMedicationRepository medicationJpaRepository;
    private final StockPersistenceMapper mapper;

    public StockRepositoryImpl(
            SpringDataJpaStockRepository jpaRepository,
            SpringDataJpaMedicationRepository medicationJpaRepository,
            StockPersistenceMapper mapper
    ) {
        this.jpaRepository = Objects.requireNonNull(
                jpaRepository,
                "SpringDataJpaStockRepository cannot be null"
        );
        this.medicationJpaRepository = Objects.requireNonNull(
                medicationJpaRepository,
                "SpringDataJpaMedicationRepository cannot be null"
        );
        this.mapper = Objects.requireNonNull(
                mapper,
                "StockPersistenceMapper cannot be null"
        );
    }

    // ── Commands ─────────────────────────────────────────────────────────

    @Override
    public Stock save(Stock stock) {
        StockJpaEntity entity;
        if (stock.getId() != null) {
            entity = jpaRepository.findById(stock.getId().value())
                    .orElseGet(() -> toNewEntity(stock));
            mapper.updateJpaEntity(stock, entity);
        } else {
            entity = toNewEntity(stock);
        }

        StockJpaEntity saved = jpaRepository.save(entity);
        return mapper.toDomain(saved);
    }

    @Override
    public void delete(StockId id) {
        jpaRepository.deleteById(id.value());
    }

    private StockJpaEntity toNewEntity(Stock stock) {
        MedicationJpaEntity medicationRef = medicationJpaRepository
                .getReferenceById(stock.getMedicationId().value());
        return mapper.toJpaEntity(stock, medicationRef);
    }

    // ── Single-entity lookups ────────────────────────────────────────────

    @Override
    public Optional<Stock> findById(StockId id) {
        return jpaRepository.findById(id.value())
                .map(mapper::toDomain);
    }

    @Override
    public Optional<Stock> findByMedicationIdAndBatchNumber(
            MedicationId medicationId,
            String batchNumber
    ) {
        return jpaRepository
                .findByMedicationIdAndBatchNumber(medicationId.value(), batchNumber)
                .map(mapper::toDomain);
    }

    @Override
    public Optional<Stock> findByIdForUpdate(StockId id) {
        return jpaRepository.findByIdForUpdate(id.value())
                .map(mapper::toDomain);
    }

    // ── Collection queries ───────────────────────────────────────────────

    @Override
    public List<Stock> findAll() {
        return jpaRepository.findAll().stream()
                .map(mapper::toDomain)
                .toList();
    }

    @Override
    public PagedResult<Stock> findAll(
            StockFilter filter,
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

        Page<StockJpaEntity> page = jpaRepository.findAll(
                StockSpecification.withFilter(filter),
                pageable
        );

        List<Stock> items = page.getContent().stream()
                .map(mapper::toDomain)
                .toList();

        return new PagedResult<>(
                items,
                page.hasNext(),
                page.getTotalElements()
        );
    }

    @Override
    public List<Stock> findByMedicationId(MedicationId medicationId) {
        return jpaRepository.findByMedicationId(medicationId.value()).stream()
                .map(mapper::toDomain)
                .toList();
    }

    @Override
    public List<Stock> findAvailableBatchesForFefo(
            MedicationId medicationId,
            LocalDate today
    ) {
        return jpaRepository.findAvailableBatchesForFefo(medicationId.value(), today).stream()
                .map(mapper::toDomain)
                .toList();
    }

    @Override
    public List<Stock> findExpiringBatches(LocalDate threshold) {
        return jpaRepository.findExpiringBatches(threshold).stream()
                .map(mapper::toDomain)
                .toList();
    }

    @Override
    public List<Stock> findExpiredBatches(LocalDate today) {
        return jpaRepository.findExpiredBatches(today).stream()
                .map(mapper::toDomain)
                .toList();
    }

    @Override
    public List<Stock> findLowStockBatches() {
        return jpaRepository.findLowStockBatches().stream()
                .map(mapper::toDomain)
                .toList();
    }

    @Override
    public List<Stock> findByStorageLocation(String storageLocation) {
        return jpaRepository.findByStorageLocation(storageLocation).stream()
                .map(mapper::toDomain)
                .toList();
    }

    // ── Aggregate / read-model queries ───────────────────────────────────

    @Override
    public Optional<MedicationStockSummary> summarizeByMedication(MedicationId medicationId) {
        List<StockJpaEntity> batches = jpaRepository.findByMedicationId(medicationId.value());
        if (batches.isEmpty()) {
            return Optional.empty();
        }
        return Optional.of(buildSummary(medicationId, batches));
    }

    @Override
    public List<MedicationStockSummary> findLowStockSummaries() {
        Map<Long, List<StockJpaEntity>> byMedication = jpaRepository.findLowStockBatches().stream()
                .collect(Collectors.groupingBy(s -> s.getMedication().getId()));

        return byMedication.entrySet().stream()
                .map(entry -> buildSummary(MedicationId.of(entry.getKey()), entry.getValue()))
                .toList();
    }

    @Override
    public int totalAvailableQuantity(MedicationId medicationId) {
        return jpaRepository.totalAvailableQuantity(medicationId.value());
    }

    @Override
    public int totalOnHandQuantity(MedicationId medicationId) {
        return jpaRepository.totalOnHandQuantity(medicationId.value());
    }

    private MedicationStockSummary buildSummary(MedicationId medicationId, List<StockJpaEntity> batches) {
        int totalOnHand = batches.stream().mapToInt(StockJpaEntity::getQuantityOnHand).sum();
        int totalReserved = batches.stream().mapToInt(StockJpaEntity::getQuantityReserved).sum();
        LocalDate earliestExpiry = batches.stream()
                .map(StockJpaEntity::getExpiryDate)
                .min(LocalDate::compareTo)
                .orElse(null);

        return new MedicationStockSummary(
                medicationId,
                batches.size(),
                totalOnHand,
                totalReserved,
                totalOnHand - totalReserved,
                earliestExpiry
        );
    }

    // ── Existence checks ─────────────────────────────────────────────────

    @Override
    public boolean existsById(StockId id) {
        return jpaRepository.existsById(id.value());
    }

    @Override
    public boolean existsByMedicationIdAndBatchNumber(
            MedicationId medicationId,
            String batchNumber
    ) {
        return jpaRepository.existsByMedicationIdAndBatchNumber(
                medicationId.value(),
                batchNumber
        );
    }

    @Override
    public boolean existsByMedicationId(MedicationId medicationId) {
        return jpaRepository.existsByMedicationId(medicationId.value());
    }
}
