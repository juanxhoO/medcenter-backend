package com.his.medcenter.pharmacy.infrastructure.persistence.repository;

import com.his.medcenter.common.domain.model.PaginationQuery;
import com.his.medcenter.common.domain.model.PaginationQuery.PagedResult;
import com.his.medcenter.pharmacy.domain.model.StockId;
import com.his.medcenter.pharmacy.domain.model.StockMovement;
import com.his.medcenter.pharmacy.domain.model.StockMovementFilter;
import com.his.medcenter.pharmacy.domain.model.StockMovementId;
import com.his.medcenter.pharmacy.domain.model.StockMovementType;
import com.his.medcenter.pharmacy.domain.repository.StockMovementRepository;
import com.his.medcenter.pharmacy.infrastructure.persistence.entity.StockJpaEntity;
import com.his.medcenter.pharmacy.infrastructure.persistence.entity.StockMovementJpaEntity;
import com.his.medcenter.pharmacy.infrastructure.persistence.mapper.StockMovementPersistenceMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

/**
 * Adapter implementing the domain's {@link StockMovementRepository}
 * port using Spring Data JPA.
 */
@Repository
public class StockMovementRepositoryImpl implements StockMovementRepository {

        private static final Set<String> ALLOWED_SORT_FIELDS = Set.of(
                        "movementType",
                        "quantity",
                        "quantityBefore",
                        "quantityAfter",
                        "reason",
                        "referenceType",
                        "createdAt");

        private static final String DEFAULT_SORT_FIELD = "createdAt";

        private final SpringDataJpaStockMovementRepository jpaRepository;
        private final SpringDataJpaStockRepository stockJpaRepository;
        private final StockMovementPersistenceMapper mapper;

        public StockMovementRepositoryImpl(
                        SpringDataJpaStockMovementRepository jpaRepository,
                        SpringDataJpaStockRepository stockJpaRepository,
                        StockMovementPersistenceMapper mapper) {
                this.jpaRepository = Objects.requireNonNull(
                                jpaRepository,
                                "SpringDataJpaStockMovementRepository cannot be null");
                this.stockJpaRepository = Objects.requireNonNull(
                                stockJpaRepository,
                                "SpringDataJpaStockRepository cannot be null");
                this.mapper = Objects.requireNonNull(
                                mapper,
                                "StockMovementPersistenceMapper cannot be null");
        }

        // ── Commands ─────────────────────────────────────────────────────────

        @Override
        public StockMovement save(StockMovement movement) {
                StockMovementJpaEntity entity;
                if (movement.getId() != null) {
                        entity = jpaRepository.findById(movement.getId().value())
                                        .orElseGet(() -> toNewEntity(movement));
                        // Stock movements are immutable; existing records are not modified.
                } else {
                        entity = toNewEntity(movement);
                }

                StockMovementJpaEntity saved = jpaRepository.save(entity);
                return mapper.toDomain(saved);
        }

        @Override
        public List<StockMovement> saveAll(List<StockMovement> movements) {
                List<StockMovementJpaEntity> entities = movements.stream()
                                .map(this::toNewEntity)
                                .toList();

                return jpaRepository.saveAll(entities).stream()
                                .map(mapper::toDomain)
                                .toList();
        }

        private StockMovementJpaEntity toNewEntity(StockMovement movement) {
                StockJpaEntity stockRef = stockJpaRepository.getReferenceById(
                                movement.getStockId().value());
                return mapper.toJpaEntity(movement, stockRef);
        }

        // ── Single-entity lookups ────────────────────────────────────────────

        @Override
        public Optional<StockMovement> findById(StockMovementId id) {
                return jpaRepository.findById(id.value())
                                .map(mapper::toDomain);
        }

        // ── Collection queries ───────────────────────────────────────────────

        @Override
        public List<StockMovement> findAll() {
                return jpaRepository.findAll(Sort.by(Sort.Direction.DESC, DEFAULT_SORT_FIELD))
                                .stream()
                                .map(mapper::toDomain)
                                .toList();
        }

        @Override
        public PagedResult<StockMovement> findAll(
                        StockMovementFilter filter,
                        PaginationQuery pagination) {
                Pageable pageable = toPageable(pagination);

                Page<StockMovementJpaEntity> page = jpaRepository.findAll(
                                StockMovementSpecification.withFilter(filter),
                                pageable);

                List<StockMovement> items = page.getContent().stream()
                                .map(mapper::toDomain)
                                .toList();

                return new PagedResult<>(
                                items,
                                page.hasNext(),
                                page.getTotalElements());
        }

        @Override
        public List<StockMovement> findByStockId(StockId stockId) {
                return jpaRepository.findByStockIdOrderByCreatedAtDesc(stockId.value())
                                .stream()
                                .map(mapper::toDomain)
                                .toList();
        }

        @Override
        public PagedResult<StockMovement> findByStockId(StockId stockId, PaginationQuery pagination) {
                Pageable pageable = toPageable(pagination);

                Page<StockMovementJpaEntity> page = jpaRepository.findByStockId(stockId.value(), pageable);
                List<StockMovement> items = page.getContent().stream()
                                .map(mapper::toDomain)
                                .toList();

                return new PagedResult<>(
                                items,
                                page.hasNext(),
                                page.getTotalElements());
        }

        @Override
        public List<StockMovement> findByMovementType(StockMovementType movementType) {
                return jpaRepository.findByMovementTypeOrderByCreatedAtDesc(movementType)
                                .stream()
                                .map(mapper::toDomain)
                                .toList();
        }

        @Override
        public List<StockMovement> findByPerformedBy(UUID userId) {
                return jpaRepository.findByPerformedByOrderByCreatedAtDesc(userId.toString())
                                .stream()
                                .map(mapper::toDomain)
                                .toList();
        }

        @Override
        public List<StockMovement> findByDateRange(LocalDateTime startDate, LocalDateTime endDate) {
                return jpaRepository.findByCreatedAtBetweenOrderByCreatedAtDesc(startDate, endDate)
                                .stream()
                                .map(mapper::toDomain)
                                .toList();
        }

        @Override
        public List<StockMovement> findByReference(String referenceType, String referenceId) {
                return jpaRepository
                                .findByReferenceTypeAndReferenceIdOrderByCreatedAtDesc(referenceType, referenceId)
                                .stream()
                                .map(mapper::toDomain)
                                .toList();
        }

        // ── Existence checks ─────────────────────────────────────────────────

        @Override
        public boolean existsById(StockMovementId id) {
                return jpaRepository.existsById(id.value());
        }

        @Override
        public boolean existsByStockId(StockId stockId) {
                return jpaRepository.existsByStockId(stockId.value());
        }

        private Pageable toPageable(PaginationQuery pagination) {
                String sortField = pagination.sortBy() != null
                                && ALLOWED_SORT_FIELDS.contains(pagination.sortBy())
                                                ? pagination.sortBy()
                                                : DEFAULT_SORT_FIELD;

                Sort.Direction direction = pagination.sortDirection().isAscending()
                                ? Sort.Direction.ASC
                                : Sort.Direction.DESC;

                return PageRequest.of(
                                pagination.zeroBasedPage(),
                                pagination.limit(),
                                Sort.by(direction, sortField));
        }

}

        
        
                
                                
                                
                                
        

        
        
                
                                
                                
                                
        

        
        
                
                                
                                
                                
        

        
        
                
                                
                                
                                
                                
        

        

        
        
                
        

        
        
                
        

        
                
                                
                                                
                                                

                
                                
                                

                
                                
                                
                                
        